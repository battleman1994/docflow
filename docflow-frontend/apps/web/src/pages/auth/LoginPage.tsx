import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '@docflow/core';
import { Phone, MessageCircle, Smartphone } from 'lucide-react';

export function LoginPage() {
  const navigate = useNavigate();
  const { loginByPhone, sendCode, loading } = useAuthStore();
  const [phone, setPhone] = useState('');
  const [code, setCode] = useState('');
  const [countdown, setCountdown] = useState(0);
  const [sentCode, setSentCode] = useState('');

  const handleSendCode = async () => {
    if (!/^1\d{10}$/.test(phone)) return alert('请输入有效的手机号');
    try {
      const returnedCode = await sendCode(phone);
      if (returnedCode) setSentCode(returnedCode);
      setCountdown(60);
      const timer = setInterval(() => {
        setCountdown((c) => { if (c <= 1) { clearInterval(timer); return 0; } return c - 1; });
      }, 1000);
    } catch {
      alert('发送验证码失败');
    }
  };

  const handleLogin = async () => {
    if (!phone || !code) return alert('请输入手机号和验证码');
    try {
      await loginByPhone(phone, code);
      navigate('/');
    } catch {
      alert('登录失败');
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-50 to-blue-100">
      <div className="card p-8 w-full max-w-md">
        <div className="text-center mb-8">
          <h1 className="text-2xl font-bold text-gray-900">DocFlow</h1>
          <p className="text-sm text-gray-500 mt-1">登录文档管理系统</p>
        </div>

        {/* Phone Login */}
        <div className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">手机号</label>
            <div className="relative">
              <Phone size={18} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
              <input
                type="tel"
                className="input-field pl-10"
                placeholder="请输入手机号"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                maxLength={11}
              />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">验证码</label>
            <div className="flex gap-2">
              <input
                type="text"
                className="input-field flex-1"
                placeholder="请输入验证码"
                value={code}
                onChange={(e) => setCode(e.target.value)}
                maxLength={6}
              />
              <button
                className="btn-secondary whitespace-nowrap"
                onClick={handleSendCode}
                disabled={countdown > 0}
              >
                {countdown > 0 ? `${countdown}s` : '获取验证码'}
              </button>
            </div>
            {sentCode && (
              <p className="text-xs text-green-600 mt-1">
                开发模式验证码: <span className="font-mono font-bold">{sentCode}</span>
                （也可使用万能码 000000）
              </p>
            )}
          </div>
          <button
            className="btn-primary w-full"
            onClick={handleLogin}
            disabled={loading}
          >
            {loading ? '登录中...' : '登录 / 注册'}
          </button>
        </div>

        <div className="mt-6">
          <div className="relative">
            <div className="absolute inset-0 flex items-center">
              <div className="w-full border-t border-gray-200" />
            </div>
            <div className="relative flex justify-center text-xs">
              <span className="bg-white px-2 text-gray-500">其他方式登录</span>
            </div>
          </div>

          <div className="flex justify-center gap-4 mt-4">
            <button className="p-3 rounded-lg border border-gray-200 hover:bg-gray-50 text-green-600" title="微信登录">
              <MessageCircle size={24} />
            </button>
            <button className="p-3 rounded-lg border border-gray-200 hover:bg-gray-50 text-blue-600" title="支付宝登录">
              <Smartphone size={24} />
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
