import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useDocumentStore, useConversionStore } from '@docflow/core';
import { formatFileSize, formatDate, TARGET_FORMAT_LABELS, SUPPORTED_FORMATS } from '@docflow/shared';
import { Download, Trash2, ArrowLeft, RefreshCw, Share2, FileText } from 'lucide-react';

export function FileDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { currentDocument, getDocument, deleteDocument } = useDocumentStore();
  const { convert, loading: converting } = useConversionStore();
  const [targetFormat, setTargetFormat] = useState('pdf');

  useEffect(() => {
    if (id) getDocument(Number(id));
  }, [id]);

  const handleDelete = async () => {
    if (!currentDocument || !confirm('确认删除？')) return;
    await deleteDocument(currentDocument.id);
    navigate('/');
  };

  const handleConvert = async () => {
    if (!currentDocument) return;
    try {
      await convert(currentDocument.id, targetFormat);
      alert('转换任务已提交');
    } catch {
      alert('转换失败');
    }
  };

  if (!currentDocument) {
    return <div className="p-6 text-gray-400">加载中...</div>;
  }

  const doc = currentDocument;
  const availableFormats = SUPPORTED_FORMATS[doc.mimeType] || ['pdf'];

  return (
    <div className="p-6">
      <button onClick={() => navigate('/')} className="flex items-center gap-1 text-sm text-gray-500 hover:text-gray-900 mb-4">
        <ArrowLeft size={16} /> 返回
      </button>

      <div className="card p-6">
        <div className="flex items-start gap-4">
          <div className="text-5xl">{doc.fileExtension === 'pdf' ? '📄' : '📝'}</div>
          <div className="flex-1">
            <h1 className="text-xl font-bold">{doc.title}</h1>
            <div className="flex gap-4 mt-2 text-sm text-gray-500">
              <span>{doc.fileExtension?.toUpperCase()}</span>
              <span>{formatFileSize(doc.fileSize)}</span>
              <span>{formatDate(doc.createdAt)}</span>
            </div>
            {doc.tags && (
              <div className="flex gap-1 mt-2">
                {doc.tags.split(',').map((tag) => (
                  <span key={tag} className="px-2 py-0.5 bg-gray-100 rounded text-xs text-gray-600">{tag.trim()}</span>
                ))}
              </div>
            )}
          </div>
          <div className="flex gap-2">
            <button className="btn-secondary"><Download size={16} /></button>
            <button className="btn-secondary"><Share2 size={16} /></button>
            <button className="btn-secondary text-red-500" onClick={handleDelete}><Trash2 size={16} /></button>
          </div>
        </div>

        {/* Conversion */}
        <div className="mt-6 pt-6 border-t border-gray-100">
          <h2 className="font-semibold mb-3 flex items-center gap-2"><RefreshCw size={16} /> 格式转换</h2>
          <div className="flex items-center gap-3">
            <span className="text-sm text-gray-500">目标格式:</span>
            <select
              className="input-field w-40"
              value={targetFormat}
              onChange={(e) => setTargetFormat(e.target.value)}
            >
              {availableFormats.map((fmt) => (
                <option key={fmt} value={fmt}>{TARGET_FORMAT_LABELS[fmt] || fmt.toUpperCase()}</option>
              ))}
            </select>
            <button className="btn-primary" onClick={handleConvert} disabled={converting}>
              {converting ? '转换中...' : '开始转换'}
            </button>
          </div>
        </div>

        {/* Preview placeholder */}
        <div className="mt-6 pt-6 border-t border-gray-100">
          <h2 className="font-semibold mb-3 flex items-center gap-2"><FileText size={16} /> 预览</h2>
          <div className="border border-gray-200 rounded-lg h-96 flex items-center justify-center text-gray-400">
            {doc.mimeType === 'application/pdf'
              ? 'PDF 预览组件加载中...'
              : '该格式支持通过转换后预览'}
          </div>
        </div>
      </div>
    </div>
  );
}
