import { useState } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import {
  buscarTermoAdmin,
  cadastrarTermo,
  editarTermo,
  listarAreas,
} from '../../api/api';

import useApiResource from '../../hooks/useApiResource';
import RequestState from '../../components/RequestState';
import { getRequestMessage, requestMessages } from '../../utils/requestMessages';

// Carrega as opções dos selects e, no modo edição, o termo (mesmo inativo).
async function loadFormData(options, id) {
  const [areas, termo] = await Promise.all([
    listarAreas(options),
    id ? buscarTermoAdmin(id, options) : Promise.resolve(null),
  ]);
  return { areas, termo };
}

// O termo é organizado só pela área do Direito (a categoria saiu do painel).
const vazio = { nome: '', tecnica: '', simples: '', fonte: '', area: '', ativo: true };

function valoresDoTermo(termo) {
  return {
    nome: termo.nome ?? '',
    tecnica: termo.significado ?? '',
    simples: termo.explicacaoClara ?? '',
    fonte: termo.fonte ?? '',
    area: termo.areaId != null ? String(termo.areaId) : '',
    ativo: termo.ativo !== false,
  };
}

export default function AdminTermForm() {
  const { id } = useParams();
  const editando = Boolean(id);
  const { data, loading: loadingData, error, retry } = useApiResource(loadFormData, id ?? '');
  // Remonta o formulário quando os dados chegam, para preencher os campos do termo editado.
  return (
    <>
      <Link to="/admin/previa/termos" className="inline-flex min-h-10 items-center text-sm underline">
        Voltar aos termos
      </Link>
      <h1 className="mt-4 font-serif text-4xl sm:text-5xl">{editando ? 'Editar termo' : 'Novo termo'}</h1>
      <RequestState loading={loadingData} loadingMessage={requestMessages.loadingData} error={error} onRetry={retry} />
      {!loadingData && !error && data && (
        <TermForm key={id ?? 'novo'} id={id} data={data} />
      )}
    </>
  );
}

function TermForm({ id, data }) {
  const editando = Boolean(id);
  const navigate = useNavigate();
  const areas = data.areas ?? [];
  // Vindo de um pedido de visitante (Pedidos → Cadastrar termo), o nome já chega preenchido.
  const [params] = useSearchParams();
  const [valores, setValores] = useState(() => (data.termo
    ? valoresDoTermo(data.termo)
    : { ...vazio, nome: (params.get('nome') ?? '').slice(0, 120) }));
  const [message, setMessage] = useState('');
  const [saving, setSaving] = useState(false);
  const missingOptions = !areas.length;

  const campo = nome => event => {
    const valor = event.target.type === 'checkbox' ? event.target.checked : event.target.value;
    setValores(atual => ({ ...atual, [nome]: valor }));
  };

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage('');

    const valido = areas.some(item => String(item.id) === valores.area)
      && valores.nome.trim() && valores.tecnica.trim();
    if (!valido) {
      setMessage(requestMessages.invalidForm);
      return;
    }

    const dados = {
      termo: valores.nome.trim(),
      significado: valores.tecnica.trim(),
      explicacaoClara: valores.simples.trim() || null,
      fonte: valores.fonte.trim() || null,
      areaId: Number(valores.area),
      ativo: valores.ativo,
    };

    setSaving(true);
    try {
      if (editando) {
        await editarTermo(id, dados);
        navigate('/admin/previa/termos', { replace: true });
        return;
      }
      await cadastrarTermo(dados);
      setMessage(requestMessages.saved);
      setValores(vazio);
    } catch (err) {
      setMessage(getRequestMessage(err));
    } finally {
      setSaving(false);
    }
  }

  const inputClass = 'min-h-12 w-full border border-[#D4D1CC] bg-white px-3';
  const areaClass = 'w-full border border-[#D4D1CC] bg-white p-3';

  return (
    <form className="mt-8 max-w-3xl space-y-6" onSubmit={handleSubmit}>
      {missingOptions && (
        <p role="status" className="border-l-2 border-[#8C7356] bg-[#EEEAE4] p-4 text-sm">{requestMessages.missingOptions}</p>
      )}
      <fieldset disabled={saving || missingOptions} className="space-y-6">
        <div>
          <label htmlFor="term-nome" className="mb-2 block text-sm font-semibold">Nome do termo</label>
          <input id="term-nome" value={valores.nome} onChange={campo('nome')} maxLength={150} required
            placeholder="Ex.: Dano moral" className={inputClass} />
        </div>

        <div>
          <label htmlFor="term-tecnica" className="mb-2 block text-sm font-semibold">Definição jurídica</label>
          <textarea id="term-tecnica" value={valores.tecnica} onChange={campo('tecnica')} required maxLength={10000}
            rows={4} placeholder="Descreva o significado jurídico." className={areaClass} />
        </div>

        <div>
          <label htmlFor="term-simples" className="mb-2 block text-sm font-semibold">
            Explicação simples <span className="font-normal text-[#696969]">(opcional)</span>
          </label>
          <textarea id="term-simples" value={valores.simples} onChange={campo('simples')} maxLength={10000}
            rows={3} aria-describedby="term-simples-help" placeholder="Explique com palavras do dia a dia."
            className={areaClass} />
          <p id="term-simples-help" className="mt-2 text-sm text-[#696969]">
            Aparece no site quando o visitante clica em “Termo simplificado”.
          </p>
        </div>

        <div>
          <label htmlFor="term-fonte" className="mb-2 block text-sm font-semibold">
            Fonte ou referência <span className="font-normal text-[#696969]">(opcional)</span>
          </label>
          <input id="term-fonte" value={valores.fonte} onChange={campo('fonte')} maxLength={255}
            placeholder="Ex.: Código Civil" className={inputClass} />
        </div>

        <div className="grid gap-6 sm:grid-cols-2">
          <div className="sm:col-span-2">
            <label htmlFor="term-area" className="mb-2 block text-sm font-semibold">Área do Direito</label>
            <select id="term-area" value={valores.area} onChange={campo('area')} required className={inputClass}>
              <option value="">Selecione uma área</option>
              {areas.map(item => <option key={item.id} value={item.id}>{item.nome}</option>)}
            </select>
          </div>
        </div>

        <label className="flex min-h-12 cursor-pointer items-center gap-3 border border-[#D4D1CC] bg-white px-4">
          <input type="checkbox" checked={valores.ativo} onChange={campo('ativo')} className="h-4 w-4 accent-[#8C7356]" />
          <span className="text-sm">
            <span className="font-semibold">Termo ativo</span>
            <span className="text-[#696969]"> — desmarque para esconder do site sem excluir</span>
          </span>
        </label>
      </fieldset>

      {message && (
        <p role={message === requestMessages.saved ? 'status' : 'alert'}
          className="border-l-2 border-[#8C7356] bg-[#EEEAE4] p-4 text-sm leading-6">
          {message}
        </p>
      )}

      <div className="flex flex-wrap gap-3">
        <button type="submit" disabled={saving || missingOptions}
          className="min-h-12 bg-[#1A1C1E] px-5 text-white hover:bg-[#333537] disabled:cursor-not-allowed disabled:opacity-50">
          {saving ? 'Salvando...' : editando ? 'Salvar alterações' : 'Salvar termo'}
        </button>
        <Link to="/admin/previa/termos" className="inline-flex min-h-12 items-center border border-[#D4D1CC] px-5">
          Cancelar
        </Link>
      </div>
    </form>
  );
}
