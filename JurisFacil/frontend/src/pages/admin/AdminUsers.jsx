import { useEffect, useRef, useState } from 'react';
import { KeyRound, RefreshCw, Trash2 } from 'lucide-react';
import { criarUsuario, listarUsuarios, redefinirSenhaUsuario, removerUsuario } from '../../api/api';
import useApiResource from '../../hooks/useApiResource';
import useSession from '../../auth/useSession';
import RequestState from '../../components/RequestState';
import { getRequestMessage, requestMessages } from '../../utils/requestMessages';
import { gerarSenhaProvisoria, validarNovaSenha } from '../../utils/passwords';

const vazio = () => ({ nome: '', email: '', senha: gerarSenhaProvisoria() });

function mensagemDeErro(err) {
  return [400, 403, 409].includes(err?.status) && err.serverMessage ? err.serverMessage : getRequestMessage(err);
}

export default function AdminUsers() {
  const { session } = useSession();
  const souMaster = session?.administrador.master === true;
  const meuId = session?.administrador.id;
  const { data, loading, error, retry } = useApiResource(listarUsuarios);
  const usuarios = data ?? [];

  const [novo, setNovo] = useState(vazio);
  const [salvando, setSalvando] = useState(false);
  const [feedback, setFeedback] = useState({ texto: '', erro: false });
  // Senha provisória recém-definida, mostrada uma vez para o admin repassar.
  const [credencial, setCredencial] = useState(null);
  const [acao, setAcao] = useState(null); // { tipo: 'senha' | 'remover', usuario }
  // Fora de `acao`: digitar não pode recriar o objeto e reabrir o diálogo (que move o foco).
  const [senhaAcao, setSenhaAcao] = useState('');
  const titulo = useRef(null);
  const [erroAcao, setErroAcao] = useState('');
  const gatilho = useRef(null);
  const cancelar = useRef(null);

  function abrirAcao(tipo, usuario, botao) {
    gatilho.current = botao;
    setErroAcao('');
    setFeedback({ texto: '', erro: false });
    setSenhaAcao(tipo === 'senha' ? gerarSenhaProvisoria() : '');
    setAcao({ tipo, usuario });
  }

  function fecharAcao(focarTitulo = false) {
    setAcao(null);
    // Depois de remover, o botão que abriu o diálogo some da lista: o foco vai para o título da página.
    requestAnimationFrame(() => (focarTitulo || !gatilho.current?.isConnected ? titulo.current : gatilho.current)?.focus());
  }

  const dialogoAberto = Boolean(acao);

  useEffect(() => {
    if (!dialogoAberto) return undefined;
    cancelar.current?.focus();
    function aoTeclar(event) { if (event.key === 'Escape' && !salvando) fecharAcao(); }
    document.addEventListener('keydown', aoTeclar);
    return () => document.removeEventListener('keydown', aoTeclar);
  }, [dialogoAberto, salvando]);

  async function cadastrar(event) {
    event.preventDefault();
    const problema = !novo.nome.trim() ? 'Informe o nome.'
      : !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(novo.email.trim()) ? 'Informe um e-mail válido.'
      : validarNovaSenha(novo.senha);
    if (problema) { setFeedback({ texto: problema, erro: true }); return; }
    setSalvando(true);
    setFeedback({ texto: '', erro: false });
    try {
      const criado = await criarUsuario({ nome: novo.nome, email: novo.email, senhaProvisoria: novo.senha });
      setCredencial({ email: criado.email, senha: novo.senha, motivo: 'cadastrado' });
      setNovo(vazio());
      retry();
    } catch (err) {
      setFeedback({ texto: mensagemDeErro(err), erro: true });
    } finally {
      setSalvando(false);
    }
  }

  async function confirmarAcao() {
    const { tipo, usuario } = acao;
    const senha = senhaAcao;
    setSalvando(true);
    setErroAcao('');
    try {
      if (tipo === 'senha') {
        await redefinirSenhaUsuario(usuario.id, senha);
        setCredencial({ email: usuario.email, senha, motivo: 'redefinida' });
      } else {
        await removerUsuario(usuario.id);
        setFeedback({ texto: `Acesso de ${usuario.nome} removido.`, erro: false });
      }
      fecharAcao(tipo === 'remover');
      retry();
    } catch (err) {
      setErroAcao(mensagemDeErro(err));
    } finally {
      setSalvando(false);
    }
  }

  const campo = 'min-h-12 w-full border border-[#D4D1CC] bg-white px-3';
  return <>
    <h1 ref={titulo} tabIndex={-1} className="font-serif text-4xl outline-none sm:text-5xl">Usuários</h1>
    <p className="mt-4 max-w-2xl leading-7 text-[#55585B]">
      Quem tem acesso ao painel. Cadastre com uma senha provisória: a pessoa cria a própria senha no primeiro acesso.
      {souMaster ? ' Como master, você pode redefinir senhas e remover acessos.' : ' Redefinir senhas e remover acessos é feito pelo administrador master.'}
    </p>

    <form onSubmit={cadastrar} noValidate className="mt-8 grid max-w-3xl gap-4 border border-[#D4D1CC] p-6 sm:grid-cols-2">
      <h2 className="font-serif text-2xl sm:col-span-2">Cadastrar usuário</h2>
      <div>
        <label htmlFor="novo-nome" className="mb-2 block text-sm font-semibold">Nome</label>
        <input id="novo-nome" value={novo.nome} maxLength={100} onChange={e => setNovo(v => ({ ...v, nome: e.target.value }))} disabled={salvando} className={campo} />
      </div>
      <div>
        <label htmlFor="novo-email" className="mb-2 block text-sm font-semibold">E-mail</label>
        <input id="novo-email" type="email" value={novo.email} maxLength={255} autoComplete="off"
          onChange={e => setNovo(v => ({ ...v, email: e.target.value }))} disabled={salvando} className={campo} />
      </div>
      <div className="sm:col-span-2">
        <label htmlFor="novo-senha" className="mb-2 block text-sm font-semibold">Senha provisória</label>
        <div className="flex gap-2">
          <input id="novo-senha" value={novo.senha} autoComplete="off" spellCheck={false}
            onChange={e => setNovo(v => ({ ...v, senha: e.target.value }))} disabled={salvando} className={`${campo} font-mono`} />
          <button type="button" onClick={() => setNovo(v => ({ ...v, senha: gerarSenhaProvisoria() }))} disabled={salvando}
            className="inline-flex min-h-12 shrink-0 items-center gap-2 border border-[#D4D1CC] px-4 text-sm hover:bg-[#EEEAE4]">
            <RefreshCw size={16} aria-hidden="true" />Gerar outra
          </button>
        </div>
        <p className="mt-2 text-xs text-[#696969]">Repasse esta senha à pessoa por um canal seguro. Ela será obrigada a trocá-la.</p>
      </div>
      <div className="sm:col-span-2">
        <button type="submit" disabled={salvando} className="min-h-12 bg-[#1A1C1E] px-5 text-white hover:bg-[#333537] disabled:opacity-50">
          {salvando && !acao ? 'Cadastrando…' : 'Cadastrar'}
        </button>
      </div>
    </form>

    {credencial && (
      <div role="status" className="mt-6 max-w-3xl border-l-2 border-[#8C7356] bg-[#EEEAE4] p-5 text-sm leading-6">
        <p className="font-semibold">{credencial.motivo === 'cadastrado' ? 'Usuário cadastrado.' : 'Senha redefinida.'} Repasse estes dados:</p>
        <p className="mt-2">E-mail: <span className="font-mono">{credencial.email}</span></p>
        <p>Senha provisória: <span className="font-mono">{credencial.senha}</span></p>
        <p className="mt-2 text-[#55585B]">Esta senha não será mostrada de novo.</p>
        <button type="button" onClick={() => setCredencial(null)} className="mt-3 underline">Ocultar</button>
      </div>
    )}

    {feedback.texto && (
      <p role={feedback.erro ? 'alert' : 'status'} className="mt-6 max-w-3xl border-l-2 border-[#8C7356] bg-[#EEEAE4] p-4 text-sm leading-6">{feedback.texto}</p>
    )}

    <RequestState loading={loading} loadingMessage={requestMessages.loadingData} error={error} onRetry={retry} />

    {!loading && !error && usuarios.length > 0 && (
      <div className="mt-8 overflow-x-auto border border-[#D4D1CC]">
        <table className="w-full text-left text-sm">
          <thead className="bg-[#EEEAE4]">
            <tr><th scope="col" className="p-4">Nome</th><th scope="col" className="p-4">E-mail</th><th scope="col" className="p-4">Situação</th>{souMaster && <th scope="col" className="p-4">Ações</th>}</tr>
          </thead>
          <tbody>
            {usuarios.map(u => {
              const podeGerenciar = souMaster && !u.master && u.id !== meuId;
              return <tr key={u.id} className="border-t border-[#D4D1CC]">
                <th scope="row" className="p-4 font-medium">{u.nome}{u.id === meuId && <span className="ml-2 text-xs text-[#696969]">(você)</span>}</th>
                <td className="p-4">{u.email}</td>
                <td className="p-4">
                  <div className="flex flex-wrap gap-2">
                    {u.master && <span className="border border-[#8C7356]/40 bg-[#EEEAE4] px-2 py-1 text-xs font-semibold uppercase tracking-wider text-[#8C7356]">Master</span>}
                    {u.trocarSenha && <span className="border border-[#D4D1CC] bg-white px-2 py-1 text-xs font-semibold uppercase tracking-wider text-[#696969]">Aguardando 1º acesso</span>}
                    {!u.master && !u.trocarSenha && <span className="text-xs text-[#696969]">Ativo</span>}
                  </div>
                </td>
                {souMaster && <td className="p-4">
                  {podeGerenciar ? <div className="flex gap-2">
                    <button type="button" onClick={e => abrirAcao('senha', u, e.currentTarget)}
                      className="inline-flex min-h-10 items-center gap-2 border border-[#D4D1CC] px-3 hover:bg-[#EEEAE4]">
                      <KeyRound size={15} aria-hidden="true" />Redefinir senha<span className="sr-only"> de {u.nome}</span>
                    </button>
                    <button type="button" onClick={e => abrirAcao('remover', u, e.currentTarget)}
                      aria-label={`Remover acesso de ${u.nome}`} title="Remover acesso"
                      className="grid h-10 w-10 place-items-center bg-[#1A1C1E] text-white hover:bg-[#333537]">
                      <Trash2 size={15} aria-hidden="true" />
                    </button>
                  </div> : <span className="text-xs text-[#696969]">—</span>}
                </td>}
              </tr>;
            })}
          </tbody>
        </table>
      </div>
    )}

    {acao && (
      <div role="dialog" aria-modal="true" aria-labelledby="acao-titulo"
        className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4" onClick={() => !salvando && fecharAcao()}>
        <div className="w-full max-w-md border border-[#D4D1CC] bg-[#F9F8F6] p-6 shadow-2xl sm:p-8" onClick={e => e.stopPropagation()}>
          <p className="text-xs font-semibold uppercase tracking-[.2em] text-[#8C7356]">{acao.tipo === 'senha' ? 'Redefinir senha' : 'Remover acesso'}</p>
          <h2 id="acao-titulo" className="mt-2 font-serif text-3xl">{acao.usuario.nome}</h2>
          {acao.tipo === 'senha' ? <>
            <p className="mt-4 text-sm leading-6 text-[#55585B]">A pessoa será desconectada e terá de criar uma nova senha no próximo acesso.</p>
            <label htmlFor="acao-senha" className="mb-2 mt-4 block text-sm font-semibold">Nova senha provisória</label>
            <input id="acao-senha" value={senhaAcao} spellCheck={false} autoComplete="off"
              onChange={e => setSenhaAcao(e.target.value)} className={`${campo} font-mono`} />
          </> : (
            <p className="mt-4 text-sm leading-6 text-[#55585B]">{acao.usuario.email} perderá o acesso ao painel imediatamente. Esta ação não pode ser desfeita.</p>
          )}
          {erroAcao && <p role="alert" className="mt-4 border-l-2 border-red-800 bg-red-50 p-3 text-sm text-red-900">{erroAcao}</p>}
          <div className="mt-6 flex flex-wrap justify-end gap-3">
            <button type="button" ref={cancelar} disabled={salvando} onClick={() => fecharAcao()}
              className="min-h-11 border border-[#D4D1CC] bg-white px-5 text-sm hover:bg-[#EEEAE4] disabled:opacity-50">Cancelar</button>
            <button type="button" disabled={salvando || (acao.tipo === 'senha' && Boolean(validarNovaSenha(senhaAcao)))} onClick={confirmarAcao}
              className="min-h-11 bg-[#1A1C1E] px-5 text-sm text-white hover:bg-[#333537] disabled:opacity-50">
              {salvando ? 'Salvando…' : acao.tipo === 'senha' ? 'Redefinir senha' : 'Remover acesso'}
            </button>
          </div>
        </div>
      </div>
    )}
  </>;
}
