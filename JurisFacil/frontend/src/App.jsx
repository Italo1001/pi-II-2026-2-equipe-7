import { useEffect } from 'react';
import { Routes, Route, useLocation } from 'react-router-dom';

import AdminLayout from './components/admin/AdminLayout';
import AdminOverview from './pages/admin/AdminOverview';
import AdminTerms from './pages/admin/AdminTerms';
import AdminTaxonomy from './pages/admin/AdminTaxonomy';
import AdminTermForm from './pages/admin/AdminTermForm';
import AdminAppearance from './pages/admin/AdminAppearance';
import NotFound from './pages/NotFound.jsx';
import AdminLogin from './pages/AdminLogin.jsx';
import AdminChangePassword from './pages/AdminChangePassword.jsx';
import AdminUsers from './pages/admin/AdminUsers';
import AdminPedidos from './pages/admin/AdminPedidos';
import AdminAvisos from './pages/admin/AdminAvisos';
import Home from './pages/Home';
import TermDetail from './pages/TermDetail.jsx';
import ProtectedRoute from './components/ProtectedRoute';

export default function App() {
  const { pathname } = useLocation();
  useEffect(() => { window.scrollTo({ top: 0, behavior: 'instant' }); }, [pathname]);
  return (
    <Routes>
      {/*Rota Privada*/}
      <Route element={<ProtectedRoute />}>
        <Route path="/admin/previa" element={<AdminLayout />}>
          <Route index element={<AdminOverview />} />
          <Route path="termos" element={<AdminTerms />} />
          <Route path="termos/novo" element={<AdminTermForm />} />
          <Route path="termos/:id/editar" element={<AdminTermForm />} />
          <Route path="areas" element={<AdminTaxonomy key="areas" type="areas" />} />
          <Route path="aparencia" element={<AdminAppearance />} />
          <Route path="usuarios" element={<AdminUsers />} />
          <Route path="pedidos" element={<AdminPedidos />} />
          <Route path="avisos" element={<AdminAvisos />} />
        </Route>
      </Route>

      {/*Rotas Públicas*/}
      <Route path="/admin/login" element={<AdminLogin />} />
      <Route path="/admin/trocar-senha" element={<AdminChangePassword />} />
      <Route path="/" element={<Home />} />
      <Route path="/termo/:id" element={<TermDetail />} />
      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}