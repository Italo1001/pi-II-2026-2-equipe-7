import { useCallback, useEffect, useRef } from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';
import { proximaPosicao } from '../utils/carrossel';

const INTERVALO_MS = 5000;


const illustrations = [
  [
    'Direito Civil',
    'Relações, contratos e responsabilidades.',
    'https://media.base44.com/images/public/6a9dbf9701f9692e2db31f20/449398090_generated_f2e65bf3.jpg',
  ],
  [
    'Direito Penal',
    'Crimes, penas e garantias.',
    'https://media.base44.com/images/public/6a9dbf9701f9692e2db31f20/d0f60e0b8_generated_1209573d.jpg',
  ],
  [
    'Direito Trabalhista',
    'Trabalho, vínculos e proteção.',
    'https://media.base44.com/images/public/6a9dbf9701f9692e2db31f20/e48fb3c48_generated_da4688c6.jpg',
  ],
  [
    'Direito do Consumidor',
    'Consumo, equilíbrio e reparação.',
    'https://media.base44.com/images/public/6a9dbf9701f9692e2db31f20/4a356fe46_generated_813925c1.jpg',
  ],
];

// Textos e imagens padrão, usados quando a área não tem descrição ou imagem cadastrada no painel.
export default function CategoryLibrary({ terms, areas = [], onSelect }) {
  const faixa = useRef(null);
  const pausado = useRef(false);
  const pularProxima = useRef(false);

  // Anda um cartão por vez, com rolagem suave, e dá a volta no fim.
  const mover = useCallback((direcao) => {
    const el = faixa.current;
    if (!el) return;
    const cartao = el.firstElementChild;
    const passo = cartao ? cartao.getBoundingClientRect().width + 20 : el.clientWidth;
    const maximo = el.scrollWidth - el.clientWidth;
    el.scrollTo({ left: proximaPosicao(el.scrollLeft, passo, maximo, direcao), behavior: 'smooth' });
  }, []);

  // Depois de um clique nas setas, a próxima troca automática é pulada.
  const anterior = useCallback(() => {
    pularProxima.current = true;
    mover(-1);
  }, [mover]);
  const proxima = useCallback(() => {
    pularProxima.current = true;
    mover(1);
  }, [mover]);

  // Troca sozinho a cada 5 s. Pausa com o mouse ou o foco do teclado em cima, com a aba escondida,
  // logo depois de um clique nas setas, e não anda para quem pediu "reduzir movimento".
  useEffect(() => {
    if (window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) return undefined;
    const id = setInterval(() => {
      if (pularProxima.current) {
        pularProxima.current = false;
        return;
      }
      if (pausado.current || document.hidden) return;
      mover(1);
    }, INTERVALO_MS);
    return () => clearInterval(id);
  }, [mover]);

  const categories = [
    ...new Set(terms.map(term => term.category).filter(Boolean)),
  ]
    .sort()
    .map(name => {
      const illustration = illustrations.find(item => item[0] === name);
      const area = areas.find(item => item.nome === name);

      return [
        name,
        area?.descricao || illustration?.[1] || 'Consulte os termos desta área.',
        area?.imagemUrl || illustration?.[2] || illustrations[0][2],
      ];
    });

  return (
    <section
      id="areas"
      className="bg-[#1A1C1E] py-28 text-[#F9F8F6] lg:py-40"
    >
      <div className="mx-auto max-w-7xl px-6 lg:px-10">
        <div className="mb-16 flex flex-col justify-between gap-6 sm:flex-row sm:items-end">
          <div>
            <p className="mb-5 text-xs uppercase tracking-[.25em] text-[#B99A76]">
              Juris-Biblioteca
            </p>

            <h2 className="font-serif text-5xl sm:text-6xl">
              Explore por área
            </h2>
          </div>

          <p className="max-w-sm text-sm leading-6 text-[#B9B8B5]">
            Navegue pelos principais campos do Direito e descubra os termos
            que estruturam cada matéria.
          </p>
        </div>

        <div
          className="group/carrossel relative"
          aria-roledescription="carrossel"
          aria-label="Áreas do Direito"
          onMouseEnter={() => { pausado.current = true; }}
          onMouseLeave={() => { pausado.current = false; }}
          onFocus={() => { pausado.current = true; }}
          onBlur={(event) => { if (!event.currentTarget.contains(event.relatedTarget)) pausado.current = false; }}
        >
        <div ref={faixa} className="faixa-areas flex snap-x snap-mandatory gap-5 overflow-x-auto">
          {categories.map(([name, desc, image], i) => (
            <a
              key={name}
              href="#dicionario"
              onClick={() => onSelect(name)}
              className="group relative min-w-[82%] snap-start overflow-hidden outline-none focus-visible:ring-2 focus-visible:ring-[#B99A76] sm:min-w-[45%] lg:min-w-[31%]"
            >
              <img
                src={image}
                alt={`Imagem ilustrativa de ${name}`}
                className="h-[430px] w-full object-cover opacity-70 transition duration-700 group-hover:scale-105 group-hover:opacity-90"
              />

              <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-transparent to-transparent" />

              <span className="absolute left-6 top-6 text-xs tracking-[.2em] text-white/70">
                {String(i + 1).padStart(2, '0')}
              </span>

              <div className="absolute bottom-0 p-7">
                <h3 className="font-serif text-3xl">{name}</h3>

                <p className="mt-2 text-sm text-white/70">{desc}</p>
              </div>
            </a>
          ))}
        </div>

        {categories.length > 1 && (
          <>
            <button type="button" aria-label="Área anterior" onClick={anterior} className="left-3 absolute top-1/2 grid h-10 w-10 -translate-y-1/2 place-items-center rounded-full border border-white/20 bg-black/30 text-white/80 opacity-60 backdrop-blur-sm transition duration-300 hover:bg-black/50 hover:text-white hover:opacity-100 focus-visible:opacity-100 group-hover/carrossel:opacity-90">
              <ChevronLeft size={20} aria-hidden="true" />
            </button>
            <button type="button" aria-label="Próxima área" onClick={proxima} className="right-3 absolute top-1/2 grid h-10 w-10 -translate-y-1/2 place-items-center rounded-full border border-white/20 bg-black/30 text-white/80 opacity-60 backdrop-blur-sm transition duration-300 hover:bg-black/50 hover:text-white hover:opacity-100 focus-visible:opacity-100 group-hover/carrossel:opacity-90">
              <ChevronRight size={20} aria-hidden="true" />
            </button>
          </>
        )}
        </div>
      </div>
    </section>
  );
}