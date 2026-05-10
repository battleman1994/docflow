import { create } from 'zustand';
import type { User, LoginMethod } from '@docflow/shared';
import { authApi } from '../api/auth';

interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  needBindPhone: boolean;
  loading: boolean;

  loginByPhone: (phone: string, code: string) => Promise<void>;
  loginByWechat: (code: string) => Promise<boolean>;
  loginByAlipay: (code: string) => Promise<boolean>;
  bindPhone: (phone: string, code: string) => Promise<void>;
  sendCode: (phone: string) => Promise<string>;
  logout: () => Promise<void>;
  restoreSession: () => void;
}

export const useAuthStore = create<AuthState>((set, get) => ({
  user: null,
  accessToken: localStorage.getItem('access_token'),
  refreshToken: localStorage.getItem('refresh_token'),
  isAuthenticated: !!localStorage.getItem('access_token'),
  needBindPhone: false,
  loading: false,

  loginByPhone: async (phone: string, code: string) => {
    set({ loading: true });
    try {
      const res = await authApi.loginByPhone(phone, code);
      localStorage.setItem('access_token', res.data.accessToken);
      localStorage.setItem('refresh_token', res.data.refreshToken);
      set({
        user: res.data.user,
        accessToken: res.data.accessToken,
        refreshToken: res.data.refreshToken,
        isAuthenticated: true,
        needBindPhone: false,
        loading: false,
      });
    } catch {
      set({ loading: false });
      throw new Error('登录失败');
    }
  },

  loginByWechat: async (code: string) => {
    set({ loading: true });
    try {
      const res = await authApi.loginByWechat(code);
      if (res.data.needBindPhone) {
        localStorage.setItem('access_token', res.data.accessToken);
        set({ needBindPhone: true, loading: false });
        return true;
      }
      localStorage.setItem('access_token', res.data.accessToken);
      localStorage.setItem('refresh_token', res.data.refreshToken);
      set({
        user: res.data.user,
        accessToken: res.data.accessToken,
        refreshToken: res.data.refreshToken,
        isAuthenticated: true,
        loading: false,
      });
      return false;
    } catch {
      set({ loading: false });
      throw new Error('微信登录失败');
    }
  },

  loginByAlipay: async (code: string) => {
    set({ loading: true });
    try {
      const res = await authApi.loginByAlipay(code);
      if (res.data.needBindPhone) {
        localStorage.setItem('access_token', res.data.accessToken);
        set({ needBindPhone: true, loading: false });
        return true;
      }
      localStorage.setItem('access_token', res.data.accessToken);
      localStorage.setItem('refresh_token', res.data.refreshToken);
      set({
        user: res.data.user,
        accessToken: res.data.accessToken,
        refreshToken: res.data.refreshToken,
        isAuthenticated: true,
        loading: false,
      });
      return false;
    } catch {
      set({ loading: false });
      throw new Error('支付宝登录失败');
    }
  },

  bindPhone: async (phone: string, code: string) => {
    set({ loading: true });
    try {
      const res = await authApi.bindPhone(phone, code);
      set({
        user: res.data.user,
        needBindPhone: false,
        isAuthenticated: true,
        loading: false,
      });
    } catch {
      set({ loading: false });
      throw new Error('手机号绑定失败');
    }
  },

  sendCode: async (phone: string) => {
    const res = await authApi.sendCode(phone);
    return res.data.code || '';
  },

  logout: async () => {
    const token = get().refreshToken;
    if (token) {
      try { await authApi.logout(token); } catch { /* ignore */ }
    }
    localStorage.removeItem('access_token');
    localStorage.removeItem('refresh_token');
    set({
      user: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,
      needBindPhone: false,
    });
  },

  restoreSession: () => {
    const accessToken = localStorage.getItem('access_token');
    const refreshToken = localStorage.getItem('refresh_token');
    if (accessToken) {
      set({ accessToken, refreshToken, isAuthenticated: true });
    }
  },
}));
