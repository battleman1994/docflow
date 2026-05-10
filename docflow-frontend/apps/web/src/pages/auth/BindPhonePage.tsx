import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '@docflow/core';

export function BindPhonePage() {
  const navigate = useNavigate();
  const { bindPhone, sendCode, loading } = useAuthStore();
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

  const handleBind = async () => {
    if (!phone || !code) return alert('请输入手机号和验证码');
    try {
      await bindPhone(phone, code);
      navigate('/');
    } catch {
      alert('绑定失败');
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-50 to-blue-100">
      <div className="card p-8 w-full max-w-md">
        <h1 className="text-xl font-bold text-center mb-2">绑定手机号</h1>
        <p className="text-sm text-gray-500 text-center mb-6">为了账户安全，请绑定手机号</p>

        <div className="space-y-4">
          <input
            type="tel"
            className="input-field"
            placeholder="请输入手机号"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            maxLength={11}
          />
          <div className="flex gap-2">
            <input
              type="text"
              className="input-field flex-1"
              placeholder="验证码"
              value={code}
              onChange={(e) => setCode(e.target.value)}
              maxLength={6}
            />
            <button className="btn-secondary whitespace-nowrap" onClick={handleSendCode} disabled={countdown > 0}>
              {countdown > 0 ? `${countdown}s` : '获取验证码'}
            </button>
          </div>
          {sentCode && (
            <p className="text-xs text-green-600">
              开发模式验证码: <span className="font-mono font-bold">{sentCode}</span>
            </p>
          )}
          <button className="btn-primary w-full" onClick={handleBind} disabled={loading}>
            {loading ? '绑定中...' : '确认绑定'}
          </button>
        </div>
      </div>
    </div>
  );
}
