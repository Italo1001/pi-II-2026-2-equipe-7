import { Link } from 'react-router-dom';
import { useEffect, useState } from 'react';
import useApiResource from '../../hooks/useApiResource';
import RequestState from '../../components/RequestState';
import { getRequestMessage, requestMessages } from '../../utils/requestMessages';
import { alterarAtivoTermo, excluirTermo, listarTermosAdmin } from '../../api/api';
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

  const { data, loading, error, retry } = useApiResource(listarTermosAdmin);
  const [toggling, setToggling] = useState(null);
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

  async function handleToggleAtivo(term) {
    if (toggling) return;
    const nomeTermo = term.nome ?? term.termo;
    const ativar = term.ativo === false;
    setToggling(term.id);
    setFeedback('');
    try {
      await alterarAtivoTermo(term.id, ativar);
      setFeedback(`Termo "${nomeTermo}" ${ativar ? 'reativado' : 'desativado'}. ${ativar ? 'Ele voltou a aparecer no site.' : 'Ele não aparece mais no site.'}`);
      retry();
    } catch (err) {
      setFeedback(getRequestMessage(err));
    } finally {
      setToggling(null);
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
                    <th scope="col" className="p-4">Situação</th>
                    <th scope="col" className="p-4">Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {terms.map(term => {
                    const nome = term.nome ?? term.termo;
                    const inativo = term.ativo === false;
                    return (
                      <tr key={term.id} className={`border-t border-[#D4D1CC] ${inativo ? 'bg-[#F3F1ED] text-[#696969]' : ''}`}>
                        <th scope="row" className="p-4 font-medium">{nome}</th>
                        <td className="p-4">
                          {term.area?.nome ?? term.area ?? term.categoria?.nome ?? '—'}
                        </td>
                        <td className="p-4">
                          {inativo ? (
                            <span className="inline-flex items-center border border-[#D4D1CC] bg-white px-2 py-1 text-xs font-semibold uppercase tracking-wider text-[#696969]">Inativo</span>
                          ) : (
                            <span className="inline-flex items-center border border-[#8C7356]/40 bg-[#EEEAE4] px-2 py-1 text-xs font-semibold uppercase tracking-wider text-[#8C7356]">Ativo</span>
                          )}
                        </td>
                        <td className="p-4">
                          <div className="flex items-center gap-4">
                            {!inativo && (
                              <Link
                                className="inline-flex min-h-10 items-center underline"
                                to={`/termo/${term.id}`}
                              >
                                Ver termo
                                <span className="sr-only"> {nome}</span>
                              </Link>
                            )}

                            <Link
                              className="inline-flex min-h-10 items-center underline"
                              to={`/admin/previa/termos/${term.id}/editar`}
                            >
                              Editar
                              <span className="sr-only"> {nome}</span>
                            </Link>

                            <button
                              type="button"
                              disabled={toggling === term.id}
                              onClick={() => handleToggleAtivo(term)}
                              className="inline-flex min-h-10 items-center border border-[#D4D1CC] px-3 text-sm hover:bg-[#EEEAE4] disabled:opacity-50"
                            >
                              {toggling === term.id ? 'Salvando…' : inativo ? 'Reativar' : 'Desativar'}
                              <span className="sr-only"> {nome}</span>
                            </button>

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