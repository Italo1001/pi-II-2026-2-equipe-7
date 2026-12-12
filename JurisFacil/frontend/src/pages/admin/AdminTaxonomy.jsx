import { useEffect, useRef, useState } from 'react';
import { ImageUp, Pencil, Trash2 } from 'lucide-react';
import {
  criarArea, enviarImagemArea, excluirArea, listarAreas, renomearArea,
} from '../../api/api';
import useApiResource from '../../hooks/useApiResource';
import RequestState from '../../components/RequestState';
import { getRequestMessage, getUploadMessage, requestMessages } from '../../utils/requestMessages';
import { validarImagem } from '../../utils/images';

const config = {
  areas: {
    titulo: 'Áreas do Direito', singular: 'área',
    descricao: 'Campos do Direito usados para organizar os termos.',
    vazio: requestMessages.emptyAreas,
    listar: listarAreas, criar: criarArea, renomear: renomearArea, excluir: excluirArea,
    // Áreas têm descrição e imagem exibidas nos cartões da página inicial.
    comDetalhes: true,
  },
};

export default function AdminTaxonomy({ type }) {
  // Só as áreas do Direito: a parte de categorias saiu do painel.
  const c = config[type] ?? config.areas;
  const { data, loading, error, retry } = useApiResource(c.listar);
  const items = [...(data ?? [])].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR'));

  const [novoNome, setNovoNome] = useState('');
  const [editId, setEditId] = useState(null);
  const [editNome, setEditNome] = useState('');
  const [editDescricao, setEditDescricao] = useState('');
  const [enviandoImagem, setEnviandoImagem] = useState(null);
  const [paraExcluir, setParaExcluir] = useState(null);
  const [ocupado, setOcupado] = useState(false);
  const [feedback, setFeedback] = useState({ texto: '', erro: false });
  const [erroExclusao, setErroExclusao] = useState('');
  const gatilhoExclusao = useRef(null);
  const cancelarExclusao = useRef(null);

  // Mensagem do erro: o 409 tem significado diferente ao salvar um nome e ao excluir.
  function mensagemDeErro(err, conflito) {
    return err?.status === 409 ? conflito : getRequestMessage(err);
  }

  async function executar(acao, sucesso, conflito) {
    setOcupado(true);
    setFeedback({ texto: '', erro: false });
    try {
      await acao();
      setFeedback({ texto: sucesso, erro: false });
      retry();
      return true;
    } catch (err) {
      setFeedback({ texto: mensagemDeErro(err, conflito), erro: true });
      return false;
    } finally {
      setOcupado(false);
    }
  }

  function abrirExclusao(item, botao) {
    gatilhoExclusao.current = botao;
    setFeedback({ texto: '', erro: false });
    setErroExclusao('');
    setParaExcluir(item);
  }

  function fecharExclusao() {
    setParaExcluir(null);
    setErroExclusao('');
    // Devolve o foco ao botão que abriu o diálogo.
    requestAnimationFrame(() => gatilhoExclusao.current?.focus());
  }

  useEffect(() => {
    if (!paraExcluir) return undefined;
    cancelarExclusao.current?.focus();
    function aoTeclar(event) {
      if (event.key === 'Escape' && !ocupado) fecharExclusao();
    }
    document.addEventListener('keydown', aoTeclar);
    return () => document.removeEventListener('keydown', aoTeclar);
  }, [paraExcluir, ocupado]);

  const conflitoNome = `Já existe uma ${c.singular} com esse nome.`;

  async function adicionar(event) {
    event.preventDefault();
    const nome = novoNome.trim();
    if (!nome) return;
    if (await executar(() => c.criar(nome), `${capitalizar(c.singular)} "${nome}" adicionada.`, conflitoNome)) setNovoNome('');
  }

  async function salvarNome(item) {
    const nome = editNome.trim();
    const descricao = editDescricao.trim();
    const mudouDescricao = c.comDetalhes && descricao !== (item.descricao ?? '');
    if (!nome || (nome === item.nome && !mudouDescricao)) { setEditId(null); return; }
    if (await executar(() => c.renomear(item.id, nome, descricao), `${capitalizar(c.singular)} "${nome}" atualizada.`, conflitoNome)) setEditId(null);
  }

  async function trocarImagem(item, arquivo) {
    if (!arquivo) return;
    const problema = validarImagem(arquivo);
    if (problema) { setFeedback({ texto: problema, erro: true }); return; }
    setEnviandoImagem(item.id);
    setFeedback({ texto: '', erro: false });
    try {
      await enviarImagemArea(item.id, arquivo);
      setFeedback({ texto: `Imagem de "${item.nome}" atualizada.`, erro: false });
      retry();
    } catch (err) {
      setFeedback({ texto: getUploadMessage(err), erro: true });
    } finally {
      setEnviandoImagem(null);
    }
  }

  async function confirmarExclusao() {
    const item = paraExcluir;
    setOcupado(true);
    setErroExclusao('');
    try {
      await c.excluir(item.id);
      setFeedback({ texto: `${capitalizar(c.singular)} "${item.nome}" excluída.`, erro: false });
      fecharExclusao();
      retry();
    } catch (err) {
      // O erro aparece só dentro do diálogo, para não ser anunciado duas vezes.
      setErroExclusao(mensagemDeErro(err, `Esta ${c.singular} possui termos vinculados. Mova ou exclua esses termos antes.`));
    } finally {
      setOcupado(false);
    }
  }

  return <>
    <h1 className="font-serif text-4xl sm:text-5xl">{c.titulo}</h1>
    <p className="mt-4 max-w-2xl leading-7 text-[#55585B]">{c.descricao}</p>

    <form onSubmit={adicionar} className="mt-8 flex max-w-xl flex-wrap gap-3">
      <label htmlFor="novo-nome" className="sr-only">Nome da nova {c.singular}</label>
      <input id="novo-nome" value={novoNome} onChange={e => setNovoNome(e.target.value)} maxLength={100}
        placeholder={`Nova ${c.singular}`} disabled={ocupado}
        className="min-h-12 min-w-0 flex-1 border border-[#D4D1CC] bg-white px-3" />
      <button type="submit" disabled={ocupado || !novoNome.trim()}
        className="min-h-12 bg-[#1A1C1E] px-5 text-white hover:bg-[#333537] disabled:opacity-50">
        Adicionar
      </button>
    </form>

    {feedback.texto && (
      <p role={feedback.erro ? 'alert' : 'status'}
        className="mt-6 max-w-xl border-l-2 border-[#8C7356] bg-[#EEEAE4] p-4 text-sm leading-6">
        {feedback.texto}
      </p>
    )}

    <RequestState loading={loading} loadingMessage={requestMessages.loadingData} error={error} onRetry={retry}
      empty={!loading && !error && items.length === 0} emptyMessage={c.vazio} />

    {!loading && !error && items.length > 0 && <ul className="mt-8 grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
      {items.map(item => <li key={item.id} className="border border-[#D4D1CC] p-5">
        {editId === item.id ? (
          <form onSubmit={e => { e.preventDefault(); salvarNome(item); }} className="space-y-3">
            <label htmlFor={`renomear-${item.id}`} className="sr-only">Novo nome</label>
            <input id={`renomear-${item.id}`} autoFocus value={editNome} maxLength={100}
              onChange={e => setEditNome(e.target.value)}
              onKeyDown={e => { if (e.key === 'Escape') setEditId(null); }}
              className="min-h-11 w-full border border-[#D4D1CC] bg-white px-3" />
            {c.comDetalhes && <>
              <label htmlFor={`descricao-${item.id}`} className="block text-xs font-semibold text-[#55585B]">
                Descrição no cartão (opcional)
              </label>
              <textarea id={`descricao-${item.id}`} value={editDescricao} maxLength={200} rows={2}
                onChange={e => setEditDescricao(e.target.value)}
                placeholder="Ex.: Crimes, penas e garantias."
                className="w-full border border-[#D4D1CC] bg-white p-2 text-sm" />
            </>}
            <div className="flex gap-2">
              <button type="submit" disabled={ocupado} className="min-h-10 bg-[#1A1C1E] px-4 text-sm text-white disabled:opacity-50">Salvar</button>
              <button type="button" onClick={() => setEditId(null)} className="min-h-10 border border-[#D4D1CC] px-4 text-sm">Cancelar</button>
            </div>
          </form>
        ) : (
          <>
          {c.comDetalhes && (
            <div className="mb-4 aspect-[16/9] overflow-hidden bg-[#EEEAE4]">
              {item.imagemUrl
                ? <img src={item.imagemUrl} alt={`Imagem do cartão de ${item.nome}`} className="h-full w-full object-cover" />
                : <p className="grid h-full place-items-center text-xs text-[#696969]">Usando a imagem padrão do site</p>}
            </div>
          )}
          <div className="flex items-start justify-between gap-3">
            <div>
              <h2 className="font-serif text-2xl">{item.nome}</h2>
              {c.comDetalhes && <p className="mt-1 text-sm text-[#55585B]">{item.descricao || 'Sem descrição (usa o texto padrão).'}</p>}
            </div>
            <div className="flex shrink-0 gap-1">
              <button type="button" disabled={ocupado || enviandoImagem === item.id} onClick={() => { setEditId(item.id); setEditNome(item.nome); setEditDescricao(item.descricao ?? ''); }}
                aria-label={`Renomear ${item.nome}`} title="Renomear"
                className="grid h-9 w-9 place-items-center text-[#55585B] hover:bg-[#EEEAE4] disabled:opacity-50">
                <Pencil size={16} aria-hidden="true" />
              </button>
              <button type="button" disabled={ocupado || enviandoImagem === item.id} onClick={event => abrirExclusao(item, event.currentTarget)}
                aria-label={`Excluir ${item.nome}`} title="Excluir"
                className="grid h-9 w-9 place-items-center text-[#55585B] hover:bg-[#EEEAE4] disabled:opacity-50">
                <Trash2 size={16} aria-hidden="true" />
              </button>
            </div>
          </div>
          {c.comDetalhes && (
            <label className={`mt-4 inline-flex min-h-10 cursor-pointer items-center gap-2 border border-[#D4D1CC] px-3 text-sm hover:bg-[#EEEAE4] focus-within:outline focus-within:outline-2 focus-within:outline-offset-2 focus-within:outline-[#8C7356] ${enviandoImagem === item.id ? 'pointer-events-none opacity-50' : ''}`}>
              <ImageUp size={16} aria-hidden="true" />
              {enviandoImagem === item.id ? 'Enviando…' : 'Trocar imagem'}
              <input type="file" accept="image/jpeg,image/png,image/webp" className="sr-only"
                aria-label={`Trocar imagem de ${item.nome}`}
                disabled={enviandoImagem !== null}
                onChange={e => { trocarImagem(item, e.target.files?.[0]); e.target.value = ''; }} />
            </label>
          )}
          </>
        )}
      </li>)}
    </ul>}

    {paraExcluir && (
      <div role="dialog" aria-modal="true" aria-labelledby="excluir-titulo"
        className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4"
        onClick={() => !ocupado && fecharExclusao()}>
        <div className="w-full max-w-md border border-[#D4D1CC] bg-[#F9F8F6] p-6 shadow-2xl sm:p-8" onClick={e => e.stopPropagation()}>
          <p className="text-xs font-semibold uppercase tracking-[.2em] text-[#8C7356]">Confirmar exclusão</p>
          <h2 id="excluir-titulo" className="mt-2 font-serif text-3xl">Excluir {c.singular}?</h2>
          <p className="mt-4 text-sm leading-6 text-[#55585B]">
            Excluir <strong className="font-semibold text-[#1A1C1E]">{paraExcluir.nome}</strong>?
            Se houver termos usando esta {c.singular}, a exclusão será recusada.
          </p>
          {erroExclusao && (
            <p role="alert" className="mt-4 border-l-2 border-red-800 bg-red-50 p-3 text-sm text-red-900">{erroExclusao}</p>
          )}
          <div className="mt-6 flex flex-wrap justify-end gap-3">
            <button type="button" ref={cancelarExclusao} disabled={ocupado} onClick={fecharExclusao}
              className="min-h-11 border border-[#D4D1CC] bg-white px-5 text-sm hover:bg-[#EEEAE4] disabled:opacity-50">Cancelar</button>
            <button type="button" disabled={ocupado} onClick={confirmarExclusao}
              className="min-h-11 bg-[#1A1C1E] px-5 text-sm text-white hover:bg-[#333537] disabled:opacity-50">
              {ocupado ? 'Excluindo...' : 'Confirmar exclusão'}
            </button>
          </div>
        </div>
      </div>
    )}
  </>;
}

function capitalizar(texto) {
  return texto.charAt(0).toUpperCase() + texto.slice(1);
}
