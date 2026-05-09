import { apiClient } from './client';
import type { Document, Folder, PageResult } from '@docflow/shared';

export const documentsApi = {
  list: (params?: { page?: number; size?: number; folderId?: number; keyword?: string }) =>
    apiClient.get<PageResult<Document>>(
      `/api/v1/documents?${new URLSearchParams(params as Record<string, string>).toString()}`,
    ),

  get: (id: number) =>
    apiClient.get<Document>(`/api/v1/documents/${id}`),

  upload: (files: File[], folderId?: number) => {
    const formData = new FormData();
    files.forEach((f) => formData.append('files', f));
    if (folderId) formData.append('folderId', String(folderId));
    return apiClient.postFormData<Document[]>('/api/v1/documents', formData);
  },

  update: (id: number, data: { title?: string; folderId?: number; tags?: string; description?: string }) =>
    apiClient.patch<Document>(`/api/v1/documents/${id}`, data),

  delete: (id: number) =>
    apiClient.delete<void>(`/api/v1/documents/${id}`),

  restore: (id: number) =>
    apiClient.post<Document>(`/api/v1/documents/${id}/restore`),

  trash: (params?: { page?: number; size?: number }) =>
    apiClient.get<PageResult<Document>>(
      `/api/v1/documents/trash?${new URLSearchParams(params as Record<string, string>).toString()}`,
    ),
};

export const foldersApi = {
  tree: () =>
    apiClient.get<Folder[]>('/api/v1/folders/tree'),

  create: (name: string, parentId?: number) =>
    apiClient.post<Folder>('/api/v1/folders', { name, parentId }),

  update: (id: number, data: { name?: string; parentId?: number }) =>
    apiClient.patch<Folder>(`/api/v1/folders/${id}`, data),

  delete: (id: number) =>
    apiClient.delete<void>(`/api/v1/folders/${id}`),
};
