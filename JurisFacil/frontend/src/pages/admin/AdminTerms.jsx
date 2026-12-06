import { Link } from 'react-router-dom';
import { useEffect, useState } from 'react';
import useApiResource from '../../hooks/useApiResource';
import RequestState from '../../components/RequestState';
import { getRequestMessage, requestMessages } from '../../utils/requestMessages';
import { excluirTermo, listarTermos } from '../../api/api';
import { Search, X } from 'lucide-react';

function normalizar(texto) {
  return String(texto ?? '')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLocaleLowerCase('pt-BR')
    .trim();
}

export default function AdminTerms() {
  const [query, setQuery] = useState('');
  const [termToDelete, setTermToDelete] = useState(null);
  const [deleting, setDeleting] = useState(false);
  const [deleteError, setDeleteError] = useState('');
  const [feedback, setFeedback] = useState('');

  const { data, loading, error, retry } = useApiResource(listarTermos);
  const allTerms = data ?? [];

  useEffect(() => {
    if (!termToDelete) return;

    function handleKeyDown(event) {
      if (event.key === 'Escape' && !deleting) {
        setTermToDelete(null);
        setDeleteError('');
      }
    }

    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [termToDelete, deleting]);

  async function handleConfirmDelete() {
    if (!termToDelete || deleting) return;

    const nomeTermo = termToDelete.nome ?? termToDelete.termo;
    setDeleting(true);
    setDeleteError('');
    setFeedback('');

    try {
      await excluirTermo(termToDelete.id);
      setTermToDelete(null);
      setFeedback(`Termo "${nomeTermo}" excluído com sucesso.`);
      retry();
    } catch (err) {
      setDeleteError(getRequestMessage(err));
    } finally {
      setDeleting(false);
    }
  }

  const prefixo = normalizar(query);
  const terms = allTerms
    .filter(term => {
      const nome = normalizar(term.nome ?? term.termo);
      const significado = normalizar(
        term.significado ?? term.definicao
      );

      return (
        !prefixo ||
        nome.startsWith(prefixo) ||
        significado.startsWith(prefixo)
      );
    })
    .sort((a, b) =>
      (a.nome ?? a.termo ?? '').localeCompare(
        b.nome ?? b.termo ?? '',
        'pt-BR',
        { sensitivity: 'base' }
      )
    );

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="font-serif text-4xl sm:text-5xl">Termos</h1>
        </div>
        <Link
          to="/admin/previa/termos/novo"
          className="inline-flex min-h-12 items-center bg-[#1A1C1E] px-5 text-white hover:bg-[#333537]"
        >
          Novo termo
        </Link>
      </div>

      <label htmlFor="admin-term-search" className="mb-2 mt-8 block text-sm font-semibold">
        Pesquisar na lista
      </label>

      <form
        role="search"
        onSubmit={event => {
          event.preventDefault();
          setQuery(query.trim());
        }}
        className="flex min-h-12 w-full max-w-lg border border-[#D4D1CC] bg-white focus-within:border-[#8C7356]"
      >
        <label htmlFor="admin-term-search" className="sr-only">
          Pesquisar termos
        </label>

        <input
          id="admin-term-search"
          type="text"
          value={query}
          onChange={event => setQuery(event.target.value)}
          placeholder="Nome ou explicação do termo"
          className="min-w-0 flex-1 bg-transparent px-4 outline-none"
        />

        <button
          type="submit"
          aria-label="Pesquisar termos"
          className="grid min-w-12 place-items-center border-l border-[#D4D1CC] hover:bg-[#EEEAE4]"
        >
          <Search size={18} aria-hidden="true" />
        </button>
      </form>

      {feedback && (
        <p
          role="status"
          className="mt-6 border-l-2 border-[#8C7356] bg-[#EEEAE4] p-4 text-sm leading-6"
        >
          {feedback}
        </p>
      )}

      {loading || error ? (
        <RequestState
          loading={loading}
          loadingMessage={requestMessages.loadingTerms}
          error={error}
          onRetry={retry}
        />
      ) : (
        <>
          <p role="status" className="my-4 text-sm text-[#696969]">
            {terms.length} termo(s) encontrado(s)
          </p>

          {terms.length ? (
            <div className="overflow-x-auto border border-[#D4D1CC]">
              <table className="w-full text-left text-sm">
                <thead className="bg-[#EEEAE4]">
                  <tr>
                    <th scope="col" className="p-4">Termo</th>
                    <th scope="col" className="p-4">Área</th>
                    <th scope="col" className="p-4">Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {terms.map(term => {
                    const nome = term.nome ?? term.termo;
                    return (
                      <tr key={term.id} className="border-t border-[#D4D1CC]">
                        <th scope="row" className="p-4 font-medium">{nome}</th>
                        <td className="p-4">
                          {term.area?.nome ?? term.area ?? term.categoria?.nome ?? '—'}
                        </td>
                        <td className="p-4">
                          <div className="flex items-center gap-4">
                            <Link
                              className="inline-flex min-h-10 items-center underline"
                              to={`/termo/${term.id}`}
                            >
                              Ver termo
                              <span className="sr-only"> {nome}</span>
                            </Link>

                            <button
                              type="button"
                              aria-label={`Excluir termo ${nome}`}
                              title={`Excluir ${nome}`}
                              onClick={() => {
                                setDeleteError('');
                                setTermToDelete(term);
                              }}
                              className="grid h-9 w-9 place-items-center bg-[#1A1C1E] text-white transition-colors hover:bg-[#333537]"
                            >
                              <X size={16} aria-hidden="true" />
                            </button>
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          ) : (
            <p role="status" className="border border-dashed border-[#D4D1CC] p-8">
              {allTerms.length === 0 ? requestMessages.emptyTerms : requestMessages.emptySearch}
            </p>
          )}
        </>
      )}

      {termToDelete && (
        <div
          role="dialog"
          aria-modal="true"
          aria-labelledby="delete-modal-title"
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4"
          onClick={() => {
            if (!deleting) {
              setTermToDelete(null);
              setDeleteError('');
            }
          }}
        >
          <div
            className="w-full max-w-md border border-[#D4D1CC] bg-[#F9F8F6] p-6 shadow-2xl sm:p-8"
            onClick={event => event.stopPropagation()}
          >
            <p className="text-xs font-semibold uppercase tracking-[.2em] text-[#8C7356]">
              Confirmar exclusão
            </p>
            <h2 id="delete-modal-title" className="mt-2 font-serif text-3xl">
              Excluir termo?
            </h2>
            <p className="mt-4 text-sm leading-6 text-[#55585B]">
              Tem certeza que deseja excluir o termo{' '}
              <strong className="font-semibold text-[#1A1C1E]">
                {termToDelete.nome ?? termToDelete.termo}
              </strong>
              ? Esta ação não poderá ser desfeita.
            </p>

            {deleteError && (
              <p
                role="alert"
                className="mt-4 border-l-2 border-red-800 bg-red-50 p-3 text-sm text-red-900"
              >
                {deleteError}
              </p>
            )}

            <div className="mt-6 flex flex-wrap justify-end gap-3">
              <button
                type="button"
                disabled={deleting}
                onClick={() => {
                  setTermToDelete(null);
                  setDeleteError('');
                }}
                className="min-h-11 border border-[#D4D1CC] bg-white px-5 text-sm hover:bg-[#EEEAE4] disabled:opacity-50"
              >
                Cancelar
              </button>

              <button
                type="button"
                disabled={deleting}
                onClick={handleConfirmDelete}
                className="min-h-11 bg-[#1A1C1E] px-5 text-sm text-white hover:bg-[#333537] disabled:opacity-50"
              >
                {deleting ? 'Excluindo...' : 'Confirmar exclusão'}
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}