import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, ChevronDown, Quote, Sparkles } from 'lucide-react';

import RequestState from '../components/RequestState';
import { requestMessages } from '../utils/requestMessages';
import { buscarTermo, listarExemplos } from '../api/api';
import Header from '../components/Header';
import Footer from '../components/Footer';

export default function TermDetail() {
  const { id } = useParams();
  const [response, setResponse] = useState(null);
  const [attempt, setAttempt] = useState(0);
  // Guarda para qual termo a explicação está aberta: ao trocar de termo, ela começa fechada.
  const [simpleFor, setSimpleFor] = useState(null);
  const showSimple = simpleFor === id;

  const validId = /^[1-9]\d*$/.test(id);

  useEffect(() => {
    if (!validId) return;

    const controller = new AbortController();

    // Os exemplos vêm junto; se falharem, a página mostra o termo sem eles.
    Promise.all([
      buscarTermo(id, { signal: controller.signal }),
      listarExemplos(id, { signal: controller.signal }).catch((error) => {
        if (error.name === 'AbortError') throw error;
        return [];
      }),
    ])
      .then(([data, exemplos]) => {
        if (!data || data.id == null || typeof data.nome !== 'string') {
          throw new Error('Resposta inválida do servidor.');
        }

        if (!controller.signal.aborted) {
          setResponse({
            id,
            attempt,
            term: data,
            exemplos,
            error: null,
          });
        }
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setResponse({
            id,
            attempt,
            term: null,
            error,
          });
        }
      });

    return () => {
      controller.abort();
    };
  }, [id, attempt, validId]);

  const current =
    response?.id === id &&
    response?.attempt === attempt;

  const loading = validId && !current;
  const error = current ? response.error : null;
  const term = current ? response.term : null;
  const exemplos = current ? response.exemplos ?? [] : [];
  const notFound = !validId || error?.status === 404;

  return (
    <main className="min-h-screen bg-[#F9F8F6] text-[#1A1C1E]">
      <Header />

      <article className="mx-auto max-w-5xl px-6 pb-32 pt-32 lg:pt-40">
        <Link
          to="/"
          className="inline-flex min-h-12 items-center gap-2 text-[#55585B] underline"
        >
          <ArrowLeft size={17} />
          Voltar ao dicionário
        </Link>

        {notFound ? (
          <h1 className="mt-12 font-serif text-4xl">{requestMessages.notFound}</h1>
        ) : (
          <div className="mt-10" aria-busy={loading}>
            <RequestState loading={loading} loadingMessage={requestMessages.loadingTerm}
              error={error} onRetry={() => setAttempt(value => value + 1)} />
          </div>
        )}

        {!notFound && term && (
          <>
            <div className="mt-12 border-b border-[#D4D1CC] pb-10">
              <p className="text-xs font-semibold uppercase tracking-widest text-[#8C7356]">
                {term.area || 'Área não informada'}
              </p>

              <h1 className="mt-5 break-words font-serif text-5xl sm:text-7xl">
                {term.nome}
              </h1>
            </div>

            <section className="mt-12" aria-labelledby="definicao-juridica">
              {/* Título à esquerda e botão à direita, na mesma linha. */}
              <div className="flex flex-wrap items-center justify-between gap-4">
                <h2 id="definicao-juridica" className="font-serif text-3xl">
                  Definição jurídica
                </h2>

                {term.explicacaoClara && (
                  <button
                    type="button"
                    onClick={() => setSimpleFor(showSimple ? null : id)}
                    aria-expanded={showSimple}
                    aria-controls="termo-simplificado"
                    className={`inline-flex min-h-11 items-center gap-2 rounded-full border px-5 text-sm font-medium transition-colors duration-300 ease-out focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#8C7356]/40 motion-reduce:transition-none ${
                      showSimple
                        ? 'border-[#8C7356] bg-[#8C7356] text-[#F9F8F6] hover:bg-[#7A6349]'
                        : 'border-[#D4D1CC] bg-[#F9F8F6] text-[#8C7356] hover:border-[#8C7356]/60 hover:bg-[#EEEAE4]'
                    }`}
                  >
                    <Sparkles size={16} aria-hidden="true" />
                    {showSimple ? 'Ocultar termo simplificado' : 'Termo simplificado'}
                    <ChevronDown
                      size={16}
                      aria-hidden="true"
                      className={`transition-transform duration-300 motion-reduce:transition-none ${showSimple ? 'rotate-180' : ''}`}
                    />
                  </button>
                )}
              </div>

              <p className="mt-6 whitespace-pre-line text-lg leading-8 text-[#55585B]">
                {term.significado || 'Definição não informada.'}
              </p>

              {term.explicacaoClara && (
                // Abre e fecha suavemente: a linha da grade vai de 0fr a 1fr.
                <div
                  id="termo-simplificado"
                  role="region"
                  aria-label="Termo simplificado"
                  className={`grid transition-all duration-500 ease-out motion-reduce:transition-none ${
                    showSimple ? 'mt-8 grid-rows-[1fr] opacity-100' : 'mt-0 grid-rows-[0fr] opacity-0'
                  }`}
                >
                  <div className="overflow-hidden" inert={!showSimple}>
                    <div className="rounded-sm border-l-2 border-[#8C7356] bg-[#EEEAE4] p-7">
                      <p className="text-xs font-semibold uppercase tracking-[.2em] text-[#8C7356]">
                        Em palavras simples
                      </p>
                      <p className="mt-4 whitespace-pre-line text-lg leading-8 text-[#333537]">
                        {term.explicacaoClara}
                      </p>
                    </div>
                  </div>
                </div>
              )}
            </section>

            {exemplos.length > 0 && (
              <section className="mt-14" aria-labelledby="exemplos-de-uso">
                <h2 id="exemplos-de-uso" className="font-serif text-3xl">
                  {exemplos.length === 1 ? 'Exemplo de uso' : 'Exemplos de uso'}
                </h2>
                <ul className="mt-6 space-y-4">
                  {exemplos.map((exemplo) => (
                    <li
                      key={exemplo.id}
                      className="flex gap-4 border-l-2 border-[#8C7356] bg-[#F3F0EB] px-6 py-5 transition-colors duration-300 hover:bg-[#EEEAE4]"
                    >
                      <Quote size={18} aria-hidden="true" className="mt-1.5 shrink-0 text-[#8C7356]" />
                      <p className="font-serif text-xl italic leading-8 text-[#333537]">
                        {exemplo.texto}
                      </p>
                    </li>
                  ))}
                </ul>
              </section>
            )}

            {term.fonte && (
              <p className="mt-10 text-sm text-[#55585B]">Fonte: {term.fonte}</p>
            )}
          </>
        )}
      </article>

      <Footer />
    </main>
  );
}
