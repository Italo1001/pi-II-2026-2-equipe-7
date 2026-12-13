import { useEffect, useId, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Search, X } from 'lucide-react';
import PedirTermo from './PedirTermo';
import RequestState from './RequestState';
import { requestMessages } from '../utils/requestMessages';
import { pesquisarTermo } from '../api/api';

function normalizar(texto) {
  return String(texto ?? '')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLocaleLowerCase('pt-BR')
    .trim();
}

export default function HeaderSearch() {
  const [query, setQuery] = useState('');
  const [open, setOpen] = useState(false);
  const [response, setResponse] = useState(null);
  const [attempt, setAttempt] = useState(0);
  const [activeIndex, setActiveIndex] = useState(-1);

  const container = useRef(null);
  const input = useRef(null);
  const itemRefs = useRef([]);
  const id = useId();
  const navigate = useNavigate();

  const search = query.trim();
  const visible = open && Boolean(search);

  const current =
    response?.search === search &&
    response?.attempt === attempt;

  const loading = Boolean(search) && !current;
  const results = current ? response.results : [];
  const error = current ? response.error : '';

  useEffect(() => {
    if (activeIndex >= 0 && itemRefs.current[activeIndex]) {
      itemRefs.current[activeIndex].scrollIntoView({
        block: 'nearest',
        behavior: 'smooth',
      });
    }
  }, [activeIndex]);

  useEffect(() => {
    if (!search) return;

    const controller = new AbortController();

    const timer = setTimeout(async () => {
      try {
        const data = await pesquisarTermo(search, { signal: controller.signal });

        if (!Array.isArray(data) || data.some(term => !term || term.id == null || typeof term.nome !== 'string')) {
          throw new Error('Resposta inválida da API.');
        }

        if (!controller.signal.aborted) {
          const prefixo = normalizar(search);
          const resultados = data
            .filter(term => normalizar(term.nome).startsWith(prefixo))
            .sort((a, b) =>
              a.nome.localeCompare(b.nome, 'pt-BR', {
                sensitivity: 'base',
              })
            );

          if (!controller.signal.aborted) {
            setResponse({
              search,
              attempt,
              results: resultados,
              error: '',
            });
          }
        }
      } catch (error) {
        if (!controller.signal.aborted) {
          setResponse({
            search,
            attempt,
            results: [],
            error,
          });
        }
      }
    }, 300);

    return () => {
      controller.abort();
      clearTimeout(timer);
    };
  }, [search, attempt]);

  useEffect(() => {
    function closeOutside(event) {
      if (!container.current?.contains(event.target)) {
        setOpen(false);
        setActiveIndex(-1);
      }
    }

    document.addEventListener('pointerdown', closeOutside);

    return () => {
      document.removeEventListener('pointerdown', closeOutside);
    };
  }, []);

  function closeResults() {
    input.current?.focus({ preventScroll: true });
    setOpen(false);
    setActiveIndex(-1);
  }

  function handleSelectTerm(term) {
    setOpen(false);
    setQuery('');
    setActiveIndex(-1);
    navigate(`/termo/${term.id}`);
  }

  function handleKeyDown(event) {
    if (event.key === 'Escape') {
      closeResults();
      return;
    }

    if (!visible || loading || error || results.length === 0) return;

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

  function submit(event) {
    event.preventDefault();

    if (visible && activeIndex >= 0 && activeIndex < results.length) {
      handleSelectTerm(results[activeIndex]);
      return;
    }

    setOpen(true);
    input.current?.focus({ preventScroll: true });

    if (search) {
      setAttempt((value) => value + 1);
    }
  }

  return (
    <div
      ref={container}
      className="relative min-w-0 flex-1 sm:max-w-xs"
      onBlur={(event) => {
        if (!event.currentTarget.contains(event.relatedTarget)) {
          setOpen(false);
          setActiveIndex(-1);
        }
      }}
      onKeyDown={handleKeyDown}
    >
      <form
        role="search"
        aria-label="Busca no cabeçalho"
        onSubmit={submit}
        // Uma só caixa, com a mesma borda dos quatro lados, envolvendo o campo e a lupa.
        className="caixa-busca flex h-12 border border-[#D4D1CC] bg-white/60 transition-[border-color,box-shadow] duration-300 focus-within:border-[#8C7356] focus-within:shadow-[0_0_0_1px_#8C7356]"
      >
        <label htmlFor={id} className="sr-only">
          Pesquisar termo no cabeçalho
        </label>

        <input
          ref={input}
          id={id}
          type="text"
          value={query}
          autoComplete="off"
          placeholder="Pesquisar termo…"
          aria-controls={visible ? `${id}-results` : undefined}
          aria-activedescendant={
            activeIndex >= 0 && results[activeIndex]
              ? `${id}-option-${results[activeIndex].id}`
              : undefined
          }
          onFocus={() => setOpen(true)}
          onChange={(event) => {
            setQuery(event.target.value);
            setActiveIndex(-1);
            setOpen(true);
          }}
          className="min-w-0 w-full bg-transparent px-3 text-sm outline-none"
        />

        <button
          type="submit"
          aria-label="Pesquisar no cabeçalho"
          className="grid min-w-12 place-items-center text-[#55585B] transition-colors hover:bg-[#EEEAE4] hover:text-[#1A1C1E] focus-visible:bg-[#EEEAE4]"
        >
          <Search size={18} aria-hidden="true" />
        </button>
      </form>

      {visible && (
        <section
          id={`${id}-results`}
          aria-label="Resultados da busca no cabeçalho"
          aria-busy={loading}
          className="fixed left-3 right-3 top-20 max-h-[65vh] overflow-y-auto border border-[#D4D1CC] bg-[#F9F8F6] shadow-xl sm:absolute sm:left-auto sm:right-0 sm:top-full sm:mt-2 sm:w-96"
        >
          <div className="flex items-center justify-between border-b border-[#D4D1CC] px-4">
            <p role="status" className="text-xs text-[#55585B]">
              {loading
                ? requestMessages.searching
                : error
                  ? 'Busca indisponível'
                  : `${results.length} termo(s) encontrado(s)`}
            </p>

            <button
              type="button"
              aria-label="Fechar resultados"
              onClick={closeResults}
              className="grid min-h-12 min-w-12 place-items-center"
            >
              <X size={16} />
            </button>
          </div>

          {!loading && error && (
            <div className="px-5 text-sm">
              <RequestState error={error} onRetry={() => setAttempt(value => value + 1)} />
            </div>
          )}

          {!loading && !error && (
            results.length > 0 ? (
              <ul role="listbox">
                {results.map((term, index) => {
                  const isHighlighted = index === activeIndex;

                  return (
                    <li
                      key={term.id}
                      id={`${id}-option-${term.id}`}
                      role="option"
                      aria-selected={isHighlighted}
                      ref={(el) => (itemRefs.current[index] = el)}
                      onMouseEnter={() => setActiveIndex(index)}
                    >
                      <Link
                        to={`/termo/${term.id}`}
                        onClick={() => {
                          setOpen(false);
                          setQuery('');
                          setActiveIndex(-1);
                        }}
                        className={`block border-b border-[#D4D1CC] px-4 py-4 transition-colors ${
                          isHighlighted
                            ? 'border-l-4 border-l-[#8C7356] bg-[#EEEAE4]'
                            : 'hover:bg-[#EEEAE4]'
                        }`}
                      >
                        <span className="block font-serif text-xl">
                          {term.nome}
                        </span>
                        <span className="mt-1 block text-xs text-[#696969]">
                          {term.area || 'Área não informada'}
                        </span>
                      </Link>
                    </li>
                  );
                })}
              </ul>
            ) : (
              <>
                <p role="status" className="p-5 text-sm text-[#55585B]">
                  {requestMessages.emptySearch}
                </p>
                <PedirTermo termo={query} />
              </>
            )
          )}
        </section>
      )}
    </div>
  );
}