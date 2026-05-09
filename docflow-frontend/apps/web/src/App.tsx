import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { useAuthStore } from '@docflow/core';
import { MainLayout } from './components/layout/MainLayout';
import { LoginPage } from './pages/auth/LoginPage';
import { BindPhonePage } from './pages/auth/BindPhonePage';
import { FileListPage } from './pages/files/FileListPage';
import { FileDetailPage } from './pages/files/FileDetailPage';
import { ShareAccessPage } from './pages/share/ShareAccessPage';
import { SettingsPage } from './pages/settings/SettingsPage';
import { TrashPage } from './pages/files/TrashPage';

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, needBindPhone } = useAuthStore();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  if (needBindPhone) return <Navigate to="/bind-phone" replace />;
  return <>{children}</>;
}

export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/bind-phone" element={<BindPhonePage />} />

        <Route path="/" element={
          <ProtectedRoute><MainLayout /></ProtectedRoute>
        }>
          <Route index element={<FileListPage />} />
          <Route path="files/:id" element={<FileDetailPage />} />
          <Route path="trash" element={<TrashPage />} />
          <Route path="settings" element={<SettingsPage />} />
        </Route>

        <Route path="/share/:token" element={<ShareAccessPage />} />
      </Routes>
    </BrowserRouter>
  );
}
