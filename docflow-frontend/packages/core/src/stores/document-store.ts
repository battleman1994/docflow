import { create } from 'zustand';
import type { Document, Folder, PageResult } from '@docflow/shared';
import { documentsApi, foldersApi } from '../api/documents';

interface DocumentState {
  documents: Document[];
  folders: Folder[];
  trashDocuments: Document[];
  currentDocument: Document | null;
  loading: boolean;
  totalPages: number;
  currentPage: number;

  loadDocuments: (params?: { page?: number; size?: number; folderId?: number; keyword?: string }) => Promise<void>;
  loadFolders: () => Promise<void>;
  uploadFiles: (files: File[], folderId?: number) => Promise<void>;
  deleteDocument: (id: number) => Promise<void>;
  restoreDocument: (id: number) => Promise<void>;
  loadTrash: (params?: { page?: number; size?: number }) => Promise<void>;
  createFolder: (name: string, parentId?: number) => Promise<void>;
  deleteFolder: (id: number) => Promise<void>;
  getDocument: (id: number) => Promise<void>;
}

export const useDocumentStore = create<DocumentState>((set, get) => ({
  documents: [],
  folders: [],
  trashDocuments: [],
  currentDocument: null,
  loading: false,
  totalPages: 1,
  currentPage: 1,

  loadDocuments: async (params) => {
    set({ loading: true });
    try {
      const res = await documentsApi.list(params);
      set({
        documents: res.data.content,
        totalPages: res.data.totalPages,
        currentPage: res.data.page,
        loading: false,
      });
    } catch {
      set({ loading: false });
    }
  },

  loadFolders: async () => {
    try {
      const res = await foldersApi.tree();
      set({ folders: res.data });
    } catch { /* ignore */ }
  },

  uploadFiles: async (files, folderId) => {
    set({ loading: true });
    try {
      await documentsApi.upload(files, folderId);
      await get().loadDocuments({ folderId });
    } catch (e) {
      set({ loading: false });
      throw e;
    }
  },

  deleteDocument: async (id) => {
    await documentsApi.delete(id);
    set((s) => ({ documents: s.documents.filter((d) => d.id !== id) }));
  },

  restoreDocument: async (id) => {
    await documentsApi.restore(id);
    set((s) => ({ trashDocuments: s.trashDocuments.filter((d) => d.id !== id) }));
  },

  loadTrash: async (params) => {
    set({ loading: true });
    try {
      const res = await documentsApi.trash(params);
      set({ trashDocuments: res.data.content, loading: false });
    } catch {
      set({ loading: false });
    }
  },

  createFolder: async (name, parentId) => {
    await foldersApi.create(name, parentId);
    await get().loadFolders();
  },

  deleteFolder: async (id) => {
    await foldersApi.delete(id);
    set((s) => ({ folders: s.folders.filter((f) => f.id !== id) }));
  },

  getDocument: async (id) => {
    try {
      const res = await documentsApi.get(id);
      set({ currentDocument: res.data });
    } catch { /* ignore */ }
  },
}));
