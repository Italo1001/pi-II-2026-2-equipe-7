import useApiResource from '../../hooks/useApiResource';
import RequestState from '../../components/RequestState';
import { requestMessages } from '../../utils/requestMessages';
import { Link, useLocation } from 'react-router-dom';
import { ArrowUpRight, BookOpen, Layers } from 'lucide-react';
import { listarTermosAdmin, listarAreas } from '../../api/api';

async function loadOverview(options) {
  const [termos, areas] = await Promise.all([listarTermosAdmin(options), listarAreas(options)]);
  return { termos, areas };
}

export default function AdminOverview() {
  const { data, loading, error, retry } = useApiResource(loadOverview);
  const aviso = useLocation().state?.aviso;
  // Conta todos os termos, inclusive os desativados, e informa quantos estão fora do site.
  const inativos = data?.termos.filter(termo => termo.ativo === false).length ?? 0;
  const stats = [
    ['Termos', data?.termos.length ?? 0, BookOpen, inativos ? `${inativos} inativo${inativos > 1 ? 's' : ''} (fora do site)` : null],
    ['Áreas', data?.areas.length ?? 0, Layers],
  ];

  return (
    <>
      <p className="text-xs uppercase tracking-[.2em] text-[#8C7356]">
        Organização do conteúdo
      </p>
      <h1 className="mt-3 font-serif text-4xl sm:text-5xl">
        Visão geral
      </h1>
      {aviso && <p role="status" className="mt-6 border-l-2 border-[#8C7356] bg-[#EEEAE4] p-4 text-sm">{aviso}</p>}
      <p className="mt-4 max-w-2xl leading-7 text-[#55585B]">
        Um ponto de partida para cuidar dos termos, das explicações e dos exemplos do JurisFácil.
      </p>

      {loading || error ? (
        <RequestState loading={loading} loadingMessage={requestMessages.loadingData} error={error} onRetry={retry} />
      ) : (
        <div className="mt-8 grid gap-4 md:grid-cols-2">
          {stats.map(([label, count, Icon, detalhe]) => (
            <section key={label} className="border border-[#D4D1CC] bg-white/50 p-6">
              <Icon className="text-[#8C7356]" size={21} aria-hidden="true" />
              <p className="mt-5 font-serif text-5xl">{count}</p>
              <h2 className="mt-2 text-sm text-[#55585B]">{label}</h2>
              {detalhe && <p className="mt-1 text-xs text-[#696969]">{detalhe}</p>}
            </section>
          ))}
        </div>
      )}

      <section className="mt-10 border border-[#D4D1CC] p-6 sm:p-8">
        <h2 className="font-serif text-3xl">Por onde começar?</h2>
        <p className="mt-3 leading-7 text-[#55585B]">
          Consulte as áreas do Direito e organize os termos do dicionário.
        </p>
        <div className="mt-6 flex flex-wrap gap-3">
          <Link
            to="/admin/previa/termos/novo"
            className="inline-flex min-h-12 items-center gap-3 bg-[#1A1C1E] px-5 text-white"
          >
            Cadastrar termo <ArrowUpRight size={18} />
          </Link>
          <Link
            to="/admin/previa/termos"
            className="inline-flex min-h-12 items-center border border-[#D4D1CC] px-5"
          >
            Consultar termos
          </Link>
        </div>
      </section>
    </>
  );
}