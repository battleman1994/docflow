import { apiClient } from './client';
import type { Conversion } from '@docflow/shared';

export const conversionsApi = {
  convert: (documentId: number, targetFormat: string) =>
    apiClient.post<Conversion>('/api/v1/conversions', { documentId, targetFormat }),

  batchConvert: (documentIds: number[], targetFormat: string) =>
    apiClient.post<Conversion[]>('/api/v1/conversions/batch', { documentIds, targetFormat }),

  list: () =>
    apiClient.get<Conversion[]>('/api/v1/conversions'),

  get: (id: number) =>
    apiClient.get<Conversion>(`/api/v1/conversions/${id}`),
};
