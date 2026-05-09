import { create } from 'zustand';
import type { Conversion } from '@docflow/shared';
import { conversionsApi } from '../api/conversions';

interface ConversionState {
  conversions: Conversion[];
  current: Conversion | null;
  loading: boolean;

  convert: (documentId: number, targetFormat: string) => Promise<Conversion>;
  batchConvert: (documentIds: number[], targetFormat: string) => Promise<void>;
  loadList: () => Promise<void>;
  getConversion: (id: number) => Promise<void>;
  updateFromWebSocket: (data: Conversion) => void;
}

export const useConversionStore = create<ConversionState>((set, get) => ({
  conversions: [],
  current: null,
  loading: false,

  convert: async (documentId, targetFormat) => {
    set({ loading: true });
    try {
      const res = await conversionsApi.convert(documentId, targetFormat);
      set((s) => ({
        conversions: [res.data, ...s.conversions],
        loading: false,
      }));
      return res.data;
    } catch {
      set({ loading: false });
      throw new Error('转换失败');
    }
  },

  batchConvert: async (documentIds, targetFormat) => {
    set({ loading: true });
    try {
      const res = await conversionsApi.batchConvert(documentIds, targetFormat);
      set((s) => ({
        conversions: [...res.data, ...s.conversions],
        loading: false,
      }));
    } catch {
      set({ loading: false });
      throw new Error('批量转换失败');
    }
  },

  loadList: async () => {
    try {
      const res = await conversionsApi.list();
      set({ conversions: res.data });
    } catch { /* ignore */ }
  },

  getConversion: async (id) => {
    try {
      const res = await conversionsApi.get(id);
      set({ current: res.data });
    } catch { /* ignore */ }
  },

  updateFromWebSocket: (data) => {
    set((s) => ({
      conversions: s.conversions.map((c) => (c.id === data.id ? { ...c, ...data } : c)),
      current: s.current?.id === data.id ? { ...s.current, ...data } : s.current,
    }));
  },
}));
