import { useState } from 'react';
import { ImageUp } from 'lucide-react';
import { enviarImagemHero, obterSite } from '../../api/api';
import useApiResource from '../../hooks/useApiResource';
import RequestState from '../../components/RequestState';
import { getUploadMessage, requestMessages } from '../../utils/requestMessages';
import { validarImagem } from '../../utils/images';
import { HERO_IMAGEM_PADRAO } from '../../components/SearchHero';

export default function AdminAppearance() {
  const { data, loading, error, retry } = useApiResource(obterSite);
  const [enviando, setEnviando] = useState(false);
  const [feedback, setFeedback] = useState({ texto: '', erro: false });
  const imagemAtual = data?.heroImagemUrl || HERO_IMAGEM_PADRAO;

  async function trocar(arquivo) {
    if (!arquivo) return;
    const problema = validarImagem(arquivo);
    if (problema) { setFeedback({ texto: problema, erro: true }); return; }
    setEnviando(true);
    setFeedback({ texto: '', erro: false });
    try {
      await enviarImagemHero(arquivo);
      setFeedback({ texto: 'Imagem de fundo atualizada. Ela já aparece na página inicial.', erro: false });
      retry();
    } catch (err) {
      setFeedback({ texto: getUploadMessage(err), erro: true });
    } finally {
      setEnviando(false);
    }
  }

  return <>
    <h1 className="font-serif text-4xl sm:text-5xl">Aparência do site</h1>
    <p className="mt-4 max-w-2xl leading-7 text-[#55585B]">
      Imagens exibidas na página inicial. As imagens dos cartões de cada área ficam em “Áreas do Direito”.
    </p>

    <RequestState loading={loading} loadingMessage={requestMessages.loadingData} error={error} onRetry={retry} />

    {!loading && !error && (
      <section className="mt-8 max-w-3xl border border-[#D4D1CC] p-6 sm:p-8">
        <h2 className="font-serif text-3xl">Imagem de fundo da busca</h2>
        <p className="mt-2 text-sm text-[#55585B]">
          Fica atrás do campo de pesquisa, bem clara. Prefira imagens largas (1600 px ou mais), em JPEG, PNG ou WebP, até 5 MB.
        </p>
        <div className="mt-6 aspect-[16/7] overflow-hidden bg-[#EEEAE4]">
          <img src={imagemAtual} alt="Imagem de fundo atual da página inicial" className="h-full w-full object-cover" />
        </div>
        <p className="mt-2 text-xs text-[#696969]">{data?.heroImagemUrl ? 'Imagem enviada pelo painel.' : 'Usando a imagem padrão do site.'}</p>

        <label className={`mt-6 inline-flex min-h-12 cursor-pointer items-center gap-2 bg-[#1A1C1E] px-5 text-white hover:bg-[#333537] focus-within:outline focus-within:outline-2 focus-within:outline-offset-2 focus-within:outline-[#8C7356] ${enviando ? 'pointer-events-none opacity-50' : ''}`}>
          <ImageUp size={18} aria-hidden="true" />
          {enviando ? 'Enviando…' : 'Trocar imagem de fundo'}
          <input type="file" accept="image/jpeg,image/png,image/webp" className="sr-only" disabled={enviando}
            onChange={e => { trocar(e.target.files?.[0]); e.target.value = ''; }} />
        </label>

        {feedback.texto && (
          <p role={feedback.erro ? 'alert' : 'status'} className="mt-6 border-l-2 border-[#8C7356] bg-[#EEEAE4] p-4 text-sm leading-6">
            {feedback.texto}
          </p>
        )}
      </section>
    )}
  </>;
}
