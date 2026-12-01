import { useEffect, useRef, useState } from 'react';
import { requestMessages } from '../utils/requestMessages';
import { searchTerms } from '../utils/search';
import { Search, ArrowRight } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';

const HERO_IMAGE =
  'https://media.base44.com/images/public/6a9dbf9701f9692e2db31f20/25debe244_generated_05d020d6.jpg';

export default function SearchHero({ terms, query, setQuery }) {
  const [activeIndex, setActiveIndex] = useState(-1);
  const [open, setOpen] = useState(false);

  const containerRef = useRef(null);
  const inputRef = useRef(null);
  const itemRefs = useRef([]);
  const navigate = useNavigate();

  const results = searchTerms(terms, query);
  const visible = open && Boolean(query.trim());

  // Reseta o índice destacado sempre que o texto da busca mudar
  useEffect(() => {
    setActiveIndex(-1);
  }, [query]);

  // Faz o scroll acompanhar o item selecionado pelas setas
  useEffect(() => {
    if (activeIndex >= 0 && itemRefs.current[activeIndex]) {
      itemRefs.current[activeIndex].scrollIntoView({
        block: 'nearest',
        behavior: 'smooth',
      });
    }
  }, [activeIndex]);

  // Fecha o dropdown ao clicar fora
  useEffect(() => {
    function closeOutside(event) {
      if (!containerRef.current?.contains(event.target)) {
        setOpen(false);
        setActiveIndex(-1);
      }
    }

    document.addEventListener('pointerdown', closeOutside);
    return () => document.removeEventListener('pointerdown', closeOutside);
  }, []);

  function handleSelectTerm(term) {
    setOpen(false);
    setActiveIndex(-1);
    navigate(`/termo/${term.slug}`);
  }

  function handleKeyDown(event) {
    if (event.key === 'Escape') {
      setOpen(false);
      setActiveIndex(-1);
      return;
    }

    if (!visible || results.length === 0) return;

    if (event.key === 'ArrowDown') {
      event.preventDefault();
      setActiveIndex((prev) => (prev < results.length - 1 ? prev + 1 : 0));
    } else if (event.key === 'ArrowUp') {
      event.preventDefault();
      setActiveIndex((prev) => (prev > 0 ? prev - 1 : results.length - 1));
    } else if (event.key === 'Enter' && activeIndex >= 0 && activeIndex < results.length) {
      event.preventDefault();
      handleSelectTerm(results[activeIndex]);
    }
  }

  function handleSuggestionClick(suggestion) {
    setQuery(suggestion);
    setOpen(true);
    inputRef.current?.focus({ preventScroll: true });
  }

  return (
    <section
      id="buscar"
      className="relative flex min-h-screen items-center overflow-hidden border-b border-[#D4D1CC] pt-20"
    >
      <img
        src={HERO_IMAGE}
        alt="Textura de papel marfim sob luz natural"
        className="absolute inset-0 h-full w-full object-cover opacity-25"
      />

      <div className="absolute inset-y-0 left-[8.33%] border-l border-[#D4D1CC]/60" />

      <div className="absolute inset-y-0 right-[8.33%] border-r border-[#D4D1CC]/60" />

      <div className="relative mx-auto w-full max-w-5xl px-6 text-center">
        <p className="mb-7 text-xs font-semibold uppercase tracking-[.28em] text-[#8C7356]">
          Conhecimento jurídico, sem complicação
        </p>

        <h1 className="font-serif text-5xl leading-[.98] tracking-tight sm:text-7xl lg:text-[5.5rem]">
          O Direito começa
          <br />
          pela compreensão.
        </h1>

        <p className="mx-auto mt-7 max-w-2xl text-base leading-7 text-[#55585B] sm:text-lg">
          Definições claras, contexto legal e exemplos práticos para aproximar
          você da linguagem jurídica.
        </p>

        <div
          ref={containerRef}
          onKeyDown={handleKeyDown}
          onBlur={(event) => {
            if (!event.currentTarget.contains(event.relatedTarget)) {
              setOpen(false);
              setActiveIndex(-1);
            }
          }}
          className="relative mx-auto mt-12 max-w-3xl text-left"
        >
          <label htmlFor="term-search" className="sr-only">
            Qual termo vamos esclarecer hoje?
          </label>

          <div className="flex items-center border-b-2 border-[#1A1C1E] bg-[#F9F8F6]/90 px-1 focus-within:border-[#8C7356] focus-within:ring-2 focus-within:ring-[#8C7356]/20">
            <Search className="mx-4 text-[#8C7356]" />

            <input
              ref={inputRef}
              id="term-search"
              type="text"
              autoComplete="off"
              value={query}
              onFocus={() => setOpen(true)}
              onChange={(e) => {
                setQuery(e.target.value);
                setOpen(true);
              }}
              aria-activedescendant={
                activeIndex >= 0 && results[activeIndex]
                  ? `hero-option-${results[activeIndex].id}`
                  : undefined
              }
              placeholder="Qual termo vamos esclarecer hoje?"
              className="h-20 w-full bg-transparent text-lg outline-none placeholder:text-[#696969] sm:text-xl"
            />
          </div>

          {visible && (
            <div
              role="listbox"
              className="absolute z-20 mt-2 max-h-80 w-full overflow-y-auto border border-[#D4D1CC] bg-[#F9F8F6] p-2 shadow-2xl"
            >
              {results.length ? (
                results.map((t, index) => {
                  const isHighlighted = index === activeIndex;

                  return (
                    <Link
                      key={t.id}
                      id={`hero-option-${t.id}`}
                      role="option"
                      aria-selected={isHighlighted}
                      ref={(el) => (itemRefs.current[index] = el)}
                      to={`/termo/${t.slug}`}
                      onMouseEnter={() => setActiveIndex(index)}
                      onClick={() => {
                        setOpen(false);
                        setActiveIndex(-1);
                      }}
                      className={`group flex min-h-16 items-center justify-between border-b border-[#D4D1CC] px-5 transition-colors last:border-0 ${
                        isHighlighted
                          ? 'border-l-4 border-l-[#8C7356] bg-[#EEEAE4]'
                          : 'hover:bg-[#EEEAE4]'
                      }`}
                    >
                      <span>
                        <b className="font-serif text-xl">{t.term}</b>
                        <small className="ml-3 text-[#696969]">
                          {t.category}
                        </small>
                      </span>

                      <ArrowRight
                        size={18}
                        className={`text-[#8C7356] transition-transform ${
                          isHighlighted ? 'translate-x-1' : 'group-hover:translate-x-1'
                        }`}
                      />
                    </Link>
                  );
                })
              ) : (
                <p role="status" className="p-5 text-[#696969]">
                  {requestMessages.emptySearch}
                </p>
              )}
            </div>
          )}
        </div>

        <p className="mt-5 text-sm text-[#696969]">
          Experimente:{' '}

          <button
            type="button"
            onClick={() => handleSuggestionClick('Habeas corpus')}
            className="underline decoration-[#8C7356] underline-offset-4"
          >
            Habeas corpus
          </button>
          ,{' '}

          <button
            type="button"
            onClick={() => handleSuggestionClick('Liminar')}
            className="underline decoration-[#8C7356] underline-offset-4"
          >
            Liminar
          </button>{' '}
          ou{' '}

          <button
            type="button"
            onClick={() => handleSuggestionClick('Jurisprudência')}
            className="underline decoration-[#8C7356] underline-offset-4"
          >
            Jurisprudência
          </button>
        </p>
      </div>
    </section>
  );
}