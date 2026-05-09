import { useEffect } from 'react';
import { Outlet, Link, useNavigate } from 'react-router-dom';
import { useAuthStore, useDocumentStore, useConversionStore } from '@docflow/core';
import {
  Files, Trash2, Settings, LogOut, Upload,
} from 'lucide-react';

export function MainLayout() {
  const navigate = useNavigate();
  const { user, logout } = useAuthStore();
  const { loadFolders } = useDocumentStore();
  const { loadList: loadConversions } = useConversionStore();

  useEffect(() => {
    loadFolders();
    loadConversions();
  }, []);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <div className="flex h-screen">
      <aside className="w-60 border-r border-gray-200 bg-white flex flex-col">
        <div className="p-4 border-b border-gray-100">
          <h1 className="text-lg font-bold text-primary-700">DocFlow</h1>
          <p className="text-xs text-gray-500 mt-0.5">文档管理系统</p>
        </div>

        <nav className="flex-1 p-3 space-y-1">
          <Link to="/" className="flex items-center gap-2 px-3 py-2 rounded-lg text-sm text-gray-700 hover:bg-gray-100">
            <Files size={18} /> 所有文件
          </Link>
          <Link to="/trash" className="flex items-center gap-2 px-3 py-2 rounded-lg text-sm text-gray-700 hover:bg-gray-100">
            <Trash2 size={18} /> 回收站
          </Link>
          <Link to="/settings" className="flex items-center gap-2 px-3 py-2 rounded-lg text-sm text-gray-700 hover:bg-gray-100">
            <Settings size={18} /> 设置
          </Link>
        </nav>

        <div className="p-3 border-t border-gray-100">
          <div className="flex items-center gap-2 px-3 py-2">
            <div className="w-7 h-7 rounded-full bg-primary-100 flex items-center justify-center text-xs font-medium text-primary-700">
              {user?.nickname?.[0] || user?.phone?.[0] || 'U'}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium truncate">{user?.nickname || user?.phone}</p>
            </div>
            <button onClick={handleLogout} className="text-gray-400 hover:text-red-500">
              <LogOut size={16} />
            </button>
          </div>
        </div>
      </aside>

      <main className="flex-1 overflow-auto">
        <Outlet />
      </main>
    </div>
  );
}
