import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { sharesApi } from '@docflow/core';
import type { Document, ShareLink } from '@docflow/shared';
import { Lock } from 'lucide-react';

export function ShareAccessPage() {
  const { token } = useParams<{ token: string }>();
  const [document, setDocument] = useState<Document | null>(null);
  const [share, setShare] = useState<ShareLink | null>(null);
  const [password, setPassword] = useState('');
  const [needPassword, setNeedPassword] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (token) loadShare();
  }, [token]);

  const loadShare = async (pw?: string) => {
    try {
      const res = await sharesApi.accessByToken(token!, pw);
      if (res.success) {
        const info = await sharesApi.getByToken(token!);
        setDocument(info.data.document);
        setShare(info.data.share);
      }
    } catch (e: any) {
      if (e.message?.includes('password')) {
        setNeedPassword(true);
      } else {
        setError('链接无效或已过期');
      }
    }
  };

  const handlePassword = () => loadShare(password);

  if (error) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="card p-8 text-center">
          <p className="text-red-500 text-lg">🔒 {error}</p>
        </div>
      </div>
    );
  }

  if (needPassword && !document) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <div className="card p-8 w-full max-w-sm text-center">
          <Lock size={40} className="mx-auto text-gray-400 mb-4" />
          <h1 className="font-bold mb-2">需要访问密码</h1>
          <input
            type="password"
            className="input-field mb-3"
            placeholder="请输入分享密码"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
          <button className="btn-primary w-full" onClick={handlePassword}>确认</button>
        </div>
      </div>
    );
  }

  if (!document) return null;

  return (
    <div className="min-h-screen bg-gray-50 p-6">
      <div className="max-w-2xl mx-auto card p-6">
        <div className="flex items-center gap-3 mb-4">
          <span className="text-3xl">📄</span>
          <div>
            <h1 className="text-xl font-bold">{document.title}</h1>
            <p className="text-sm text-gray-500">
              分享者已设置权限: {share?.permission === 'VIEW' ? '只读' : share?.permission === 'EDIT' ? '可编辑' : '可评论'}
            </p>
          </div>
        </div>
        <div className="border border-gray-200 rounded-lg h-64 flex items-center justify-center text-gray-400">
          文档预览区域
        </div>
      </div>
    </div>
  );
}
