import { useAuthStore } from '@docflow/core';

export function SettingsPage() {
  const { user, logout } = useAuthStore();

  return (
    <div className="p-6 max-w-2xl">
      <h1 className="text-lg font-bold mb-6">账户设置</h1>

      <div className="card p-6 space-y-4">
        <div className="flex items-center gap-4">
          <div className="w-14 h-14 rounded-full bg-primary-100 flex items-center justify-center text-xl font-bold text-primary-700">
            {user?.nickname?.[0] || user?.phone?.[0] || 'U'}
          </div>
          <div>
            <h2 className="font-semibold">{user?.nickname || '未设置昵称'}</h2>
            <p className="text-sm text-gray-500">手机号: {user?.phone || '未绑定'}</p>
          </div>
        </div>

        <div className="pt-4 border-t border-gray-100 space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-sm">微信</span>
            <span className="text-sm text-gray-400">{user?.wechatUnionId ? '已绑定' : '未绑定'}</span>
          </div>
          <div className="flex items-center justify-between">
            <span className="text-sm">支付宝</span>
            <span className="text-sm text-gray-400">{user?.alipayUserId ? '已绑定' : '未绑定'}</span>
          </div>
        </div>
      </div>

      <div className="mt-6">
        <button className="btn-secondary text-red-500" onClick={logout}>
          退出登录
        </button>
      </div>
    </div>
  );
}
