import { apiClient } from './client';
import type { ShareLink } from '@docflow/shared';

export const sharesApi = {
  create: (data: {
    documentId: number;
    permission?: string;
    password?: string;
    expiresAt?: string;
    maxViews?: number;
  }) => apiClient.post<ShareLink>('/api/v1/shares', data),

  list: () =>
    apiClient.get<ShareLink[]>('/api/v1/shares'),

  revoke: (id: number) =>
    apiClient.delete<void>(`/api/v1/shares/${id}`),

  getByToken: (token: string) =>
    apiClient.get<{ document: import('@docflow/shared').Document; share: ShareLink }>(
      `/api/v1/public/shares/${token}`,
    ),

  accessByToken: (token: string, password?: string) =>
    apiClient.post<{ presignedUrl: string }>(`/api/v1/public/shares/${token}/access`, { password }),
};
