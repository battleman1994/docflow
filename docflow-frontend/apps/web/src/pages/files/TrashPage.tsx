import { useEffect } from 'react';
import { useDocumentStore } from '@docflow/core';
import { formatFileSize, formatDate } from '@docflow/core';
import { RotateCcw } from 'lucide-react';

export function TrashPage() {
  const { trashDocuments, loadTrash, restoreDocument, loading } = useDocumentStore();

  useEffect(() => { loadTrash(); }, []);

  return (
    <div className="p-6">
      <h1 className="text-lg font-bold mb-4">回收站</h1>
      {loading ? (
        <div className="text-center py-12 text-gray-400">加载中...</div>
      ) : trashDocuments.length === 0 ? (
        <div className="text-center py-12 text-gray-400">回收站为空</div>
      ) : (
        <div className="card">
          {trashDocuments.map((doc) => (
            <div key={doc.id} className="flex items-center gap-3 p-3 border-b border-gray-100 last:border-0">
              <span className="text-xl">📄</span>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium truncate">{doc.title}</p>
                <p className="text-xs text-gray-400">
                  {formatFileSize(doc.fileSize)} · 删除于 {formatDate(doc.deletedAt || doc.updatedAt)}
                </p>
              </div>
              <button className="btn-secondary text-sm" onClick={() => restoreDocument(doc.id)}>
                <RotateCcw size={14} className="mr-1" /> 恢复
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
