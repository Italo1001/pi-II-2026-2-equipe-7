import { useState } from 'react';
import { MailCheck, Save } from 'lucide-react';
import { obterNotificacoes, salvarNotificacoes, testarNotificacoes } from '../../api/api';
import useApiResource from '../../hooks/useApiResource';
import useSession from '../../auth/useSession';
import RequestState from '../../components/RequestState';
import { getRequestMessage } from '../../utils/requestMessages';

const mensagem = (err) => ([400, 403, 502, 503].includes(err?.status) && err.serverMessage) || getRequestMessage(err);

/** Para qual e-mail vão os avisos de pedidos. Só o administrador master acessa. */
export default function AdminAvisos() {
  const { session } = useSession();
  if (session?.administrador.master !== true) {
    return <>
      <h1 className="font-serif text-4xl sm:text-5xl">Avisos por e-mail</h1>
      <p role="alert" className="mt-6 max-w-2xl text-[#55585B]">Somente o administrador master pode configurar os avisos.</p>
    </>;
  }
  return <ConfigAvisos />;
}

function ConfigAvisos() {
  const { data, loading, error, retry } = useApiResource(obterNotificacoes);
  return <>
    <h1 className="font-serif text-4xl sm:text-5xl">Avisos por e-mail</h1>
    <p className="mt-4 max-w-2xl leading-7 text-[#55585B]">
      Quando um visitante pede um termo que não existe, um aviso é enviado para este e-mail.
      Só você, como administrador master, vê e altera esta configuração.
    </p>
    <RequestState loading={loading} loadingMessage="Carregando…" error={error} onRetry={retry} />
    {data && <Formulario key={data.email} config={data} aoSalvar={retry} />}
  </>;
}

function Formulario({ config, aoSalvar }) {
  const [email, setEmail] = useState(config.personalizado ? config.email : '');
  const [ocupado, setOcupado] = useState(false);
  const [feedback, setFeedback] = useState({ texto: '', erro: false });

  async function salvar(event) {
    event.preventDefault();
    if (email.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
      setFeedback({ texto: 'Informe um e-mail válido.', erro: true });
      return;
    }
    setOcupado(true);
    setFeedback({ texto: '', erro: false });
    try {
      const salvo = await salvarNotificacoes(email);
      setFeedback({ texto: `Avisos serão enviados para ${salvo.email}.`, erro: false });
      aoSalvar();
    } catch (err) {
      setFeedback({ texto: mensagem(err), erro: true });
    } finally {
      setOcupado(false);
    }
  }

  async function testar() {
    setOcupado(true);
    setFeedback({ texto: '', erro: false });
    try {
      await testarNotificacoes();
      setFeedback({ texto: `E-mail de teste enviado para ${config.email}. Confira a caixa de entrada (e o spam).`, erro: false });
    } catch (err) {
      setFeedback({ texto: mensagem(err), erro: true });
    } finally {
      setOcupado(false);
    }
  }

  return <form onSubmit={salvar} noValidate className="mt-8 max-w-2xl space-y-5 border border-[#D4D1CC] p-6">
    {!config.envioConfigurado && <p className="border-l-2 border-[#8C7356] bg-[#EEEAE4] p-3 text-sm leading-6">
      O envio de e-mails ainda não foi ligado no servidor (falta a chave do Resend). Até lá, os pedidos
      aparecem só em <b>Pedidos</b>.
    </p>}
    <p className="text-sm text-[#55585B]">Enviando para: <b className="text-[#1A1C1E]">{config.email}</b>
      {!config.personalizado && ' (seu e-mail de acesso)'}</p>
    <div>
      <label htmlFor="email-avisos" className="block text-sm font-semibold">E-mail que recebe os pedidos</label>
      <input id="email-avisos" type="email" value={email} maxLength={254} autoComplete="email"
        placeholder={config.personalizado ? '' : config.email}
        onChange={event => setEmail(event.target.value)}
        className="mt-2 min-h-12 w-full border border-[#D4D1CC] bg-white px-3 outline-none focus:border-[#8C7356]" />
      <p className="mt-2 text-xs text-[#696969]">Deixe em branco para usar o seu e-mail de acesso.</p>
    </div>
    {feedback.texto && <p role={feedback.erro ? 'alert' : 'status'} className={`border-l-2 p-3 text-sm ${feedback.erro ? 'border-red-800 bg-red-50 text-red-900' : 'border-[#8C7356] bg-[#EEEAE4]'}`}>{feedback.texto}</p>}
    <div className="flex flex-wrap gap-3">
      <button type="submit" disabled={ocupado} className="flex min-h-12 items-center gap-2 bg-[#1A1C1E] px-5 text-sm text-white hover:bg-[#8C7356] disabled:opacity-60">
        <Save size={16} aria-hidden="true" />Salvar
      </button>
      <button type="button" disabled={ocupado || !config.envioConfigurado} onClick={testar}
        className="flex min-h-12 items-center gap-2 border border-[#8C7356] px-5 text-sm hover:bg-[#EEEAE4] disabled:opacity-50">
        <MailCheck size={16} aria-hidden="true" />Enviar e-mail de teste
      </button>
    </div>
  </form>;
}
