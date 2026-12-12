import { requestMessages } from '../utils/requestMessages';
import { ArrowUpRight } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { agruparPorLetra } from '../utils/indice';

export default function TermIndex({ terms }) {
  const [cliques, setCliques] = useState({});
  const groups = agruparPorLetra(terms, cliques);
  // Depois de "Ver mais", o foco vai para o primeiro termo que apareceu (teclado e leitor de tela).
  const [focar, setFocar] = useState(null);
  const verMais = (letter, mostrados) => {
    setCliques((atual) => ({ ...atual, [letter]: (atual[letter] ?? 0) + 1 }));
    setFocar({ letter, ordem: mostrados });
  };
  // "Ver menos" volta a letra ao começo (até 3 termos) e traz a letra de volta à tela,
  // já que a lista encolhe; o foco vai para o "Ver mais" dela.
  const verMenos = (letter) => {
    setCliques((atual) => ({ ...atual, [letter]: 0 }));
    setFocar({ letter, recolhida: true });
  };
  useEffect(() => {
    if (!focar) return;
    const bloco = document.getElementById(`letra-${focar.letter}`);
    if (focar.recolhida) {
      if (bloco && bloco.getBoundingClientRect().top < 0) bloco.scrollIntoView({ block: 'start' });
      bloco?.querySelector('[data-ver-mais]')?.focus({ preventScroll: true });
      return;
    }
    bloco?.querySelector(`[data-ordem="${focar.ordem}"]`)?.focus({ preventScroll: true });
  }, [focar]);

  return (
    <section
      id="dicionario"
      className="mx-auto max-w-7xl px-6 py-28 lg:px-10 lg:py-40"
    >
      <div className="mb-20 grid gap-6 lg:grid-cols-12">
        <p className="text-xs font-semibold uppercase tracking-[.25em] text-[#8C7356] lg:col-span-3">
          Índice de termos
        </p>

        <h2 className="font-serif text-4xl leading-tight sm:text-6xl lg:col-span-8">
          Conhecimento organizado.
          <br />
          Clareza em cada verbete.
        </h2>
      </div>

      <div className="space-y-20">
        {terms.length === 0 && <p role="status">{requestMessages.emptyCategory}</p>}
        {groups.map(({ letter, visiveis, escondidos, podeRecolher }) => (
          <div
            id={`letra-${letter}`}
            key={letter}
            className="grid border-t border-[#1A1C1E] pt-6 lg:grid-cols-12"
          >
            <div className="font-serif text-7xl text-[#8C7356] lg:col-span-3">
              {letter}
            </div>

            <div className="lg:col-span-9">
              {visiveis.map((t, ordem) => (
                  <Link
                    key={t.id}
                    data-ordem={ordem}
                    to={`/termo/${t.slug}`}
                    className="group grid min-h-28 items-center gap-3 border-b border-[#D4D1CC] px-3 py-5 transition-colors hover:bg-[#EEEAE4] sm:grid-cols-[1fr_1.6fr_auto]"
                  >
                    <h3 className="font-serif text-2xl font-medium sm:text-3xl">
                      {t.term}
                    </h3>

                    {/* No máximo 2 linhas, com reticências; o texto completo está na página do termo. */}
                    <p className="line-clamp-2 text-sm leading-6 text-[#55585B]">
                      {t.short_definition}
                    </p>

                    <ArrowUpRight className="text-[#8C7356] transition-transform group-hover:-translate-y-1 group-hover:translate-x-1" />
                  </Link>
                ))}

              {escondidos > 0 && (
                <button
                  type="button"
                  data-ver-mais
                  onClick={() => verMais(letter, visiveis.length)}
                  aria-label={`Ver mais termos com a letra ${letter}`}
                  className="mt-4 px-3 py-2 text-xs font-semibold uppercase tracking-[.2em] text-[#8C7356] transition-colors duration-300 hover:text-[#1A1C1E]"
                >
                  Ver mais
                </button>
              )}

              {podeRecolher && (
                <button
                  type="button"
                  onClick={() => verMenos(letter)}
                  aria-label={`Ver menos termos com a letra ${letter}`}
                  className="mt-4 px-3 py-2 text-xs font-semibold uppercase tracking-[.2em] text-[#8C7356] transition-colors duration-300 hover:text-[#1A1C1E]"
                >
                  Ver menos
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}