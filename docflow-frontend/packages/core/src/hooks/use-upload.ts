import { useState } from 'react';
import { useDocumentStore } from '../stores/document-store';

export function useUpload(folderId?: number) {
  const [uploading, setUploading] = useState(false);
  const uploadFiles = useDocumentStore((s) => s.uploadFiles);

  const upload = async (files: File[]) => {
    setUploading(true);
    try {
      await uploadFiles(files, folderId);
    } finally {
      setUploading(false);
    }
  };

  return { upload, uploading };
}
