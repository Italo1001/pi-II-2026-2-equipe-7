import { useEffect, useId, useRef, useState } from 'react';
import { Send } from 'lucide-react';
import { pedirTermo } from '../api/api';
import { mensagemDoPedido } from '../utils/pedidos';

/** Aparece quando a busca não encontra nada: o visitante pede para incluir o termo. */
export default function PedirTermo({ termo }) {
  const id = useId();
  const [aberto, setAberto] = useState(false);
  const [comentario, setComentario] = useState('');
  const [website, setWebsite] = useState(''); // campo escondido: só robôs preenchem
  const [estado, setEstado] = useState({ enviando: false, enviado: null, erro: '' });
  // O botão clicado some ao enviar ou cancelar: o foco vai antes para este bloco, senão a busca
  // entende que o visitante clicou fora e fecha a lista.
  const bloco = useRef(null);
  const campo = useRef(null);
  const nome = termo.trim().replace(/\s+/g, ' ').slice(0, 120);

  // Ao abrir, o foco vai direto para o comentário (teclado e leitor de tela seguem no formulário).
  useEffect(() => {
    if (aberto) campo.current?.focus({ preventScroll: true });
  }, [aberto]);

  if (!nome) return null;

  async function enviar(event) {
    event.preventDefault();
    // O botão fica desabilitado durante o envio, e um botão desabilitado perde o foco.
    bloco.current?.focus({ preventScroll: true });
    setEstado({ enviando: true, enviado: null, erro: '' });
    try {
      await pedirTermo(nome, comentario, website);
      setEstado({ enviando: false, enviado: nome, erro: '' });
      setComentario('');
      setAberto(false);
    } catch (error) {
      setEstado({ enviando: false, enviado: null, erro: mensagemDoPedido(error) });
    }
  }

  return (
    <div ref={bloco} tabIndex={-1} className="border-t border-[#D4D1CC] px-5 py-4 text-left outline-none">
      {estado.enviado === nome ? (
        <p role="status" className="text-sm text-[#1A1C1E]">
          Pedido enviado. Vamos avaliar a inclusão de <b className="font-serif text-base">“{nome}”</b>.
        </p>
      ) : !aberto ? (
        <button
          type="button"
          onClick={() => { bloco.current?.focus({ preventScroll: true }); setAberto(true); }}
          className="text-sm font-semibold text-[#8C7356] underline decoration-[#8C7356]/40 underline-offset-4 transition-colors hover:text-[#1A1C1E]"
        >
          Pedir para adicionar “{nome}”
        </button>
      ) : (
        <form
          onSubmit={enviar}
          // As setas e o Enter da busca não devem agir enquanto o visitante escreve aqui.
          onKeyDown={(event) => { if (event.key !== 'Escape') event.stopPropagation(); }}
          className="space-y-3"
        >
          <p className="text-sm text-[#1A1C1E]">
            Pedir para adicionar <b className="font-serif text-base">“{nome}”</b> ao dicionário.
          </p>
          <label htmlFor={`${id}-comentario`} className="block text-xs text-[#55585B]">
            Comentário (opcional): onde viu o termo ou o que gostaria de entender
          </label>
          <textarea
            ref={campo}
            id={`${id}-comentario`}
            value={comentario}
            maxLength={500}
            rows={2}
            onChange={(event) => setComentario(event.target.value)}
            className="w-full resize-none border border-[#D4D1CC] bg-white/70 px-3 py-2 text-sm outline-none focus:border-[#8C7356]"
          />
          <div aria-hidden="true" className="absolute -left-[9999px] h-0 w-0 overflow-hidden">
            <label htmlFor={`${id}-ref`}>Não preencha este campo</label>
            <input id={`${id}-ref`} name="ref-extra" tabIndex={-1} autoComplete="new-password" value={website}
              onChange={(event) => setWebsite(event.target.value)} />
          </div>
          {estado.erro && <p role="alert" className="text-sm text-[#9B2C2C]">{estado.erro}</p>}
          <div className="flex flex-wrap gap-2">
            <button
              type="submit"
              disabled={estado.enviando}
              className="flex min-h-10 items-center gap-2 bg-[#1A1C1E] px-4 text-sm text-white transition-colors hover:bg-[#8C7356] disabled:opacity-60"
            >
              <Send size={15} aria-hidden="true" />
              {estado.enviando ? 'Enviando…' : 'Enviar pedido'}
            </button>
            <button
              type="button"
              onClick={() => { bloco.current?.focus({ preventScroll: true }); setAberto(false); setEstado({ enviando: false, enviado: null, erro: '' }); }}
              className="min-h-10 px-3 text-sm text-[#55585B] hover:text-[#1A1C1E]"
            >
              Cancelar
            </button>
          </div>
        </form>
      )}
    </div>
  );
}
