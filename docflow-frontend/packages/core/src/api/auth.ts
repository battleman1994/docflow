import { apiClient } from './client';
import type { User, LoginMethod } from '@docflow/shared';

export const authApi = {
  sendCode: (phone: string) =>
    apiClient.post<{ success: string; code: string }>('/api/v1/auth/send-code', { phone }),

  loginByPhone: (phone: string, code: string) =>
    apiClient.post<{ accessToken: string; refreshToken: string; user: User }>(
      '/api/v1/auth/login/phone',
      { phone, code },
    ),

  loginByWechat: (code: string) =>
    apiClient.post<{ accessToken: string; refreshToken: string; user: User; needBindPhone: boolean }>(
      '/api/v1/auth/login/wechat',
      { code },
    ),

  loginByAlipay: (code: string) =>
    apiClient.post<{ accessToken: string; refreshToken: string; user: User; needBindPhone: boolean }>(
      '/api/v1/auth/login/alipay',
      { code },
    ),

  bindPhone: (phone: string, code: string) =>
    apiClient.post<{ user: User }>('/api/v1/auth/bind-phone', { phone, code }),

  refreshToken: (refreshToken: string) =>
    apiClient.post<{ accessToken: string; refreshToken: string }>(
      '/api/v1/auth/refresh',
      { refreshToken },
    ),

  logout: (refreshToken: string) =>
    apiClient.post<void>('/api/v1/auth/logout', { refreshToken }),

  getProfile: () =>
    apiClient.get<User>('/api/v1/auth/profile'),

  getWechatQrUrl: () =>
    apiClient.get<{ url: string }>('/api/v1/auth/wechat/qr-url'),

  getAlipayQrUrl: () =>
    apiClient.get<{ url: string }>('/api/v1/auth/alipay/qr-url'),
};
