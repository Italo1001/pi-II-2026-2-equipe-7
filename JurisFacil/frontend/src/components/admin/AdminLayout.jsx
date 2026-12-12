import { endSession } from '../../auth/session';
import useSession from '../../auth/useSession';
import { NavLink, Link, Outlet, useNavigate } from 'react-router-dom';
import { LayoutDashboard, BookOpen, Layers, ArrowLeft, Plus, Palette, Users, KeyRound, Inbox, Mail } from 'lucide-react';

const navigation = [
  { to: '/admin/previa', label: 'Visão geral', icon: LayoutDashboard, end: true },
  { to: '/admin/previa/termos', label: 'Termos', icon: BookOpen },
  { to: '/admin/previa/areas', label: 'Áreas do Direito', icon: Layers },
  { to: '/admin/previa/aparencia', label: 'Aparência do site', icon: Palette },
  { to: '/admin/previa/pedidos', label: 'Pedidos de termos', icon: Inbox },
  { to: '/admin/previa/usuarios', label: 'Usuários', icon: Users },
];
// Só aparece para o administrador master.
const navegacaoMaster = [
  { to: '/admin/previa/avisos', label: 'Avisos por e-mail', icon: Mail },
];
export default function AdminLayout() {
  const { session } = useSession();
  const navigate = useNavigate();
  function logout() {
    endSession('signedOut');
    navigate('/admin/login', { replace: true });
  }
  return <div className="min-h-screen bg-[#F9F8F6] text-[#1A1C1E] lg:grid lg:grid-cols-[250px_1fr]">
    <aside className="flex flex-col border-b border-[#D4D1CC] bg-[#EEEAE4] p-6 lg:sticky lg:top-0 lg:h-screen lg:overflow-y-auto lg:border-b-0 lg:border-r">
      <Link to="/" className="font-serif text-3xl">Juris<span className="text-[#8C7356]">Fácil</span></Link>
      <p className="mt-2 text-xs uppercase tracking-[.2em] text-[#696969]">Administração</p>
      <nav aria-label="Menu administrativo" className="mt-8 flex flex-wrap gap-2 lg:flex-col">
        {[...navigation, ...(session?.administrador.master === true ? navegacaoMaster : [])].map(({ to, label, icon: Icon, end }) => <NavLink key={to} to={to} end={end}
          className={({ isActive }) => `flex min-h-12 items-center gap-3 px-4 text-sm ${isActive ? 'bg-[#1A1C1E] text-white' : 'hover:bg-[#E2DCD3]'}`}>
          <Icon size={18} aria-hidden="true" />{label}
        </NavLink>)}
      </nav>
      <Link to="/admin/previa/termos/novo" className="mt-6 flex min-h-12 items-center justify-center gap-2 border border-[#8C7356] px-4 text-sm"><Plus size={17} />Novo termo</Link>
      <Link to="/admin/trocar-senha" className="mt-8 flex min-h-12 items-center gap-2 text-sm text-[#55585B]"><KeyRound size={16} aria-hidden="true" />Minha senha</Link>
      {/* "Sair da conta" fica no fim do menu, separado das outras opções. */}
      <button type="button" onClick={logout} className="mt-auto flex min-h-12 items-center gap-2 border-t border-[#D4D1CC] pt-4 text-sm text-[#55585B] transition-colors hover:text-[#1A1C1E] lg:pt-6"><ArrowLeft size={16} />Sair da conta</button>
    </aside>
    <div className="min-w-0">
      <header className="flex flex-wrap items-center justify-between gap-3 border-b border-[#D4D1CC] px-6 py-5 lg:px-10">
        <span className="text-sm font-semibold">Painel de conteúdo</span>
        <span className="text-sm text-[#55585B]">{session?.administrador.nome}</span>
      </header>
      <main id="admin-content" className="mx-auto max-w-7xl px-6 py-10 lg:px-10"><Outlet /></main>
    </div>
  </div>;
}
