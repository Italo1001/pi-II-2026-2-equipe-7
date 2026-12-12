import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { KeyRound } from 'lucide-react';
import Header from '../components/Header';
import Footer from '../components/Footer';
import { trocarSenha } from '../api/api';
import { endSession, startSession } from '../auth/session';
import useSession from '../auth/useSession';
import { getRequestMessage } from '../utils/requestMessages';
import { SENHA_MINIMA, validarNovaSenha } from '../utils/passwords';

// Troca da própria senha. Obrigatória no primeiro acesso (senha provisória); depois, opcional pelo painel.
export default function AdminChangePassword() {
  const { session } = useSession();
  const navigate = useNavigate();
  const [atual, setAtual] = useState('');
  const [nova, setNova] = useState('');
  const [confirmacao, setConfirmacao] = useState('');
  const [mensagem, setMensagem] = useState('');
  const [salvando, setSalvando] = useState(false);

  if (!session) return <Navigate to="/admin/login" replace state={{ from: '/admin/previa' }} />;
  const provisoria = session.senhaProvisoria;

  async function salvar(event) {
    event.preventDefault();
    const problema = !atual ? 'Informe a senha atual.' : validarNovaSenha(nova, confirmacao);
    if (problema) { setMensagem(problema); return; }
    setSalvando(true);
    setMensagem('');
    try {
      const dados = await trocarSenha(atual, nova);
      startSession(dados);
      navigate('/admin/previa', { replace: true, state: { aviso: 'Senha alterada com sucesso.' } });
    } catch (err) {
      setMensagem(err.status === 400 && err.serverMessage ? err.serverMessage : getRequestMessage(err));
    } finally {
      setSalvando(false);
    }
  }

  const campo = 'min-h-12 w-full border border-[#D4D1CC] bg-white px-4';
  return <>
    <Header />
    <main className="mx-auto grid min-h-screen max-w-lg items-center px-6 pb-20 pt-32">
      <section aria-labelledby="titulo-senha" className="border border-[#D4D1CC] bg-white/50 p-6 sm:p-10">
        <KeyRound className="text-[#8C7356]" size={26} aria-hidden="true" />
        <h1 id="titulo-senha" className="mt-5 font-serif text-4xl">{provisoria ? 'Crie sua senha' : 'Minha senha'}</h1>
        <p className="mt-3 text-sm leading-6 text-[#55585B]">
          {provisoria
            ? 'Este é o seu primeiro acesso. Troque a senha provisória que você recebeu para continuar.'
            : 'Ao trocar a senha, as suas outras sessões abertas são encerradas.'}
        </p>
        <form noValidate onSubmit={salvar} className="mt-8 space-y-5">
          <div>
            <label htmlFor="senha-atual" className="mb-2 block text-sm font-semibold">{provisoria ? 'Senha provisória' : 'Senha atual'}</label>
            <input id="senha-atual" type="password" autoComplete="current-password" value={atual}
              onChange={e => setAtual(e.target.value)} disabled={salvando} className={campo} />
          </div>
          <div>
            <label htmlFor="senha-nova" className="mb-2 block text-sm font-semibold">Nova senha</label>
            <input id="senha-nova" type="password" autoComplete="new-password" value={nova} aria-describedby="senha-regra"
              onChange={e => setNova(e.target.value)} disabled={salvando} className={campo} />
            <p id="senha-regra" className="mt-2 text-xs text-[#696969]">No mínimo {SENHA_MINIMA} caracteres.</p>
          </div>
          <div>
            <label htmlFor="senha-confirmacao" className="mb-2 block text-sm font-semibold">Confirme a nova senha</label>
            <input id="senha-confirmacao" type="password" autoComplete="new-password" value={confirmacao}
              onChange={e => setConfirmacao(e.target.value)} disabled={salvando} className={campo} />
          </div>
          {mensagem && <p role="alert" className="border-l-2 border-[#8C7356] bg-[#EEEAE4] p-4 text-sm leading-6">{mensagem}</p>}
          <button type="submit" disabled={salvando}
            className="min-h-12 w-full bg-[#1A1C1E] px-6 text-white hover:bg-[#333537] disabled:opacity-50">
            {salvando ? 'Salvando…' : 'Salvar nova senha'}
          </button>
          {provisoria
            ? <button type="button" onClick={() => { endSession('signedOut'); navigate('/admin/login', { replace: true }); }}
                className="min-h-12 w-full text-sm text-[#55585B] underline">Sair</button>
            : <Link to="/admin/previa" className="block text-center text-sm text-[#55585B] underline">Voltar ao painel</Link>}
        </form>
      </section>
    </main>
    <Footer />
  </>;
}
