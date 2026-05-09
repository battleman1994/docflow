import { useEffect, useState, useRef } from 'react';
import { Link } from 'react-router-dom';
import { useDocumentStore } from '@docflow/core';
import { formatFileSize, formatDate, getFileIcon } from '@docflow/core';
import { Upload, FolderPlus, Search, Grid3X3, List } from 'lucide-react';

export function FileListPage() {
  const {
    documents, folders, loading, totalPages, currentPage,
    loadDocuments, loadFolders, uploadFiles, createFolder,
  } = useDocumentStore();
  const [viewMode, setViewMode] = useState<'grid' | 'list'>('grid');
  const [keyword, setKeyword] = useState('');
  const fileInputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    loadDocuments();
  }, []);

  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (!files || files.length === 0) return;
    try {
      await uploadFiles(Array.from(files));
    } catch {
      alert('上传失败');
    }
  };

  const handleCreateFolder = async () => {
    const name = prompt('请输入文件夹名称');
    if (name) await createFolder(name);
  };

  return (
    <div className="p-6">
      {/* Toolbar */}
      <div className="flex items-center gap-3 mb-6">
        <div className="relative flex-1 max-w-md">
          <Search size={18} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
          <input
            className="input-field pl-10"
            placeholder="搜索文件..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && loadDocuments({ keyword })}
          />
        </div>
        <button className="btn-primary" onClick={() => fileInputRef.current?.click()}>
          <Upload size={16} className="mr-1" /> 上传
        </button>
        <input ref={fileInputRef} type="file" multiple className="hidden" onChange={handleUpload} />
        <button className="btn-secondary" onClick={handleCreateFolder}>
          <FolderPlus size={16} className="mr-1" /> 新建文件夹
        </button>
        <div className="flex border border-gray-200 rounded-lg overflow-hidden">
          <button className={`p-2 ${viewMode === 'grid' ? 'bg-gray-100' : ''}`} onClick={() => setViewMode('grid')}>
            <Grid3X3 size={16} />
          </button>
          <button className={`p-2 ${viewMode === 'list' ? 'bg-gray-100' : ''}`} onClick={() => setViewMode('list')}>
            <List size={16} />
          </button>
        </div>
      </div>

      {/* Folders */}
      {folders.length > 0 && (
        <div className="mb-4">
          <h3 className="text-xs font-medium text-gray-500 uppercase mb-2">文件夹</h3>
          <div className={viewMode === 'grid'
            ? 'grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-3'
            : 'space-y-1'
          }>
            {folders.map((f) => (
              <div key={f.id} className="flex items-center gap-2 p-3 rounded-lg hover:bg-gray-100 cursor-pointer">
                <span className="text-xl">📁</span>
                <span className="text-sm truncate">{f.name}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Files */}
      <h3 className="text-xs font-medium text-gray-500 uppercase mb-2">文件</h3>
      {loading ? (
        <div className="text-center py-12 text-gray-400">加载中...</div>
      ) : documents.length === 0 ? (
        <div className="text-center py-12 text-gray-400">
          <p className="text-lg mb-2">📂</p>
          <p>暂无文件，点击上传按钮开始</p>
        </div>
      ) : viewMode === 'grid' ? (
        <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-3">
          {documents.map((doc) => (
            <Link key={doc.id} to={`/files/${doc.id}`} className="card p-3 hover:shadow-md transition-shadow">
              <div className="text-3xl text-center mb-2">{getFileIcon(doc.fileExtension)}</div>
              <p className="text-sm font-medium truncate" title={doc.title}>{doc.title}</p>
              <p className="text-xs text-gray-400 mt-1">{formatFileSize(doc.fileSize)}</p>
            </Link>
          ))}
        </div>
      ) : (
        <div className="card">
          {documents.map((doc) => (
            <Link key={doc.id} to={`/files/${doc.id}`}
              className="flex items-center gap-3 p-3 border-b border-gray-100 last:border-0 hover:bg-gray-50">
              <span className="text-xl">{getFileIcon(doc.fileExtension)}</span>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium truncate">{doc.title}</p>
                <p className="text-xs text-gray-400">{doc.fileExtension?.toUpperCase()} · {formatFileSize(doc.fileSize)}</p>
              </div>
              <span className="text-xs text-gray-400">{formatDate(doc.createdAt)}</span>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
