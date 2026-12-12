import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Check, Plus, RotateCcw, Trash2, X } from 'lucide-react';
import { alterarStatusPedido, apagarPedido, listarPedidos } from '../../api/api';
import useApiResource from '../../hooks/useApiResource';
import RequestState from '../../components/RequestState';
import { getRequestMessage } from '../../utils/requestMessages';

const ROTULOS = {
  PENDENTE: { texto: 'Pendente', classe: 'border-[#8C7356]/40 bg-[#EEEAE4] text-[#8C7356]' },
  ADICIONADO: { texto: 'Adicionado', classe: 'border-[#2F6B4F]/30 bg-[#EAF2EE] text-[#2F6B4F]' },
  DESCARTADO: { texto: 'Descartado', classe: 'border-[#D4D1CC] bg-white text-[#696969]' },
};

const dataCurta = (iso) => new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });

export default function AdminPedidos() {
  const { data, loading, error, retry } = useApiResource(listarPedidos);
  const [salvando, setSalvando] = useState(null);
  const [confirmando, setConfirmando] = useState(null); // id do pedido que aguarda confirmação para apagar
  const [feedback, setFeedback] = useState({ texto: '', erro: false });
  const pedidos = data ?? [];
  const pendentes = pedidos.filter(p => p.status === 'PENDENTE').length;

  async function alterar(pedido, status) {
    setSalvando(pedido.id);
    setFeedback({ texto: '', erro: false });
    try {
      await alterarStatusPedido(pedido.id, status);
      setFeedback({ texto: `“${pedido.termo}” marcado como ${ROTULOS[status].texto.toLowerCase()}.`, erro: false });
      retry();
    } catch (err) {
      setFeedback({ texto: getRequestMessage(err), erro: true });
    } finally {
      setSalvando(null);
    }
  }

  async function apagar(pedido) {
    setSalvando(pedido.id);
    setFeedback({ texto: '', erro: false });
    try {
      await apagarPedido(pedido.id);
      setConfirmando(null);
      setFeedback({ texto: `Pedido de “${pedido.termo}” apagado.`, erro: false });
      retry();
    } catch (err) {
      setFeedback({ texto: (err?.status === 409 && err.serverMessage) || getRequestMessage(err), erro: true });
    } finally {
      setSalvando(null);
    }
  }

  const botao = 'flex min-h-10 items-center gap-2 border px-3 text-sm transition-colors disabled:opacity-50';
  return <>
    <h1 className="font-serif text-4xl sm:text-5xl">Pedidos de termos</h1>
    <p className="mt-4 max-w-2xl leading-7 text-[#55585B]">
      Termos que visitantes procuraram e não encontraram. Pedidos repetidos do mesmo termo somam na contagem. Pedidos adicionados ou descartados podem ser apagados.
      {!loading && !error && ` ${pendentes} pendente${pendentes === 1 ? '' : 's'}.`}
    </p>

    {feedback.texto && <p role={feedback.erro ? 'alert' : 'status'} className={`mt-6 max-w-3xl border-l-2 p-3 text-sm ${feedback.erro ? 'border-red-800 bg-red-50 text-red-900' : 'border-[#8C7356] bg-[#EEEAE4]'}`}>{feedback.texto}</p>}

    <RequestState loading={loading} loadingMessage="Carregando pedidos…" error={error} onRetry={retry}
      empty={!loading && !error && pedidos.length === 0} emptyMessage="Nenhum pedido até agora." />

    {pedidos.length > 0 && <ul className="mt-8 divide-y divide-[#D4D1CC] border-y border-[#D4D1CC]">
      {pedidos.map(p => {
        const rotulo = ROTULOS[p.status];
        const ocupado = salvando === p.id;
        return <li key={p.id} className="grid gap-4 py-5 lg:grid-cols-[1fr_auto] lg:items-center">
          <div className={`min-w-0 ${p.status === 'PENDENTE' ? '' : 'opacity-70'}`}>
            <div className="flex flex-wrap items-center gap-3">
              <h2 className="font-serif text-2xl">{p.termo}</h2>
              <span className={`border px-2 py-1 text-xs font-semibold uppercase tracking-wider ${rotulo.classe}`}>{rotulo.texto}</span>
              {p.quantidade > 1 && <span className="text-xs text-[#55585B]">pedido {p.quantidade} vezes</span>}
            </div>
            {p.comentario && <p className="mt-2 max-w-3xl break-words text-sm leading-6 text-[#55585B]">“{p.comentario}”</p>}
            <p className="mt-2 text-xs text-[#696969]">Recebido em {dataCurta(p.criadoEm)}</p>
          </div>
          <div className="flex flex-wrap gap-2">
            {p.status === 'PENDENTE' ? <>
              <Link to={`/admin/previa/termos/novo?${new URLSearchParams({ nome: p.termo })}`}
                className={`${botao} border-[#1A1C1E] bg-[#1A1C1E] text-white hover:bg-[#8C7356]`}>
                <Plus size={15} aria-hidden="true" />Cadastrar termo
              </Link>
              <button type="button" disabled={ocupado} onClick={() => alterar(p, 'ADICIONADO')}
                className={`${botao} border-[#D4D1CC] hover:bg-[#EEEAE4]`}>
                <Check size={15} aria-hidden="true" />Marcar como adicionado
              </button>
              <button type="button" disabled={ocupado} onClick={() => alterar(p, 'DESCARTADO')}
                className={`${botao} border-[#D4D1CC] text-[#55585B] hover:bg-[#EEEAE4]`}>
                <X size={15} aria-hidden="true" />Descartar
              </button>
            </> : confirmando === p.id ? <>
              <span className="flex min-h-10 items-center text-sm text-[#55585B]">Apagar de vez este pedido?</span>
              <button type="button" disabled={ocupado} onClick={() => apagar(p)}
                ref={el => el?.focus({ preventScroll: true })}
                className={`${botao} border-red-800 bg-red-800 text-white hover:bg-red-900`}>
                <Trash2 size={15} aria-hidden="true" />{ocupado ? 'Apagando…' : 'Confirmar'}
              </button>
              <button type="button" disabled={ocupado} onClick={() => setConfirmando(null)}
                className={`${botao} border-[#D4D1CC] text-[#55585B] hover:bg-[#EEEAE4]`}>
                Cancelar
              </button>
            </> : <>
              <button type="button" disabled={ocupado} onClick={() => alterar(p, 'PENDENTE')}
                className={`${botao} border-[#D4D1CC] text-[#55585B] hover:bg-[#EEEAE4]`}>
                <RotateCcw size={15} aria-hidden="true" />Reabrir
              </button>
              <button type="button" disabled={ocupado} onClick={() => { setFeedback({ texto: '', erro: false }); setConfirmando(p.id); }}
                aria-label={`Apagar pedido de ${p.termo}`}
                className={`${botao} border-[#D4D1CC] text-red-800 hover:border-red-800/40 hover:bg-red-50`}>
                <Trash2 size={15} aria-hidden="true" />Apagar
              </button>
            </>}
          </div>
        </li>;
      })}
    </ul>}
  </>;
}
