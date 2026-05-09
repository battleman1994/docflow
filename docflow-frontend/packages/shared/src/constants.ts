export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const FILE_SIZE_LIMIT = 100 * 1024 * 1024; // 100MB

export const SUPPORTED_FORMATS: Record<string, string[]> = {
  'application/pdf': ['pdf'],
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document': ['docx', 'pdf', 'html', 'md'],
  'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ['xlsx', 'pdf'],
  'application/vnd.openxmlformats-officedocument.presentationml.presentation': ['pptx', 'pdf'],
  'text/html': ['html', 'pdf', 'md'],
  'text/markdown': ['md', 'pdf', 'html'],
  'image/png': ['png', 'pdf'],
  'image/jpeg': ['jpg', 'pdf'],
  'image/webp': ['webp', 'pdf'],
};

export const TARGET_FORMAT_LABELS: Record<string, string> = {
  pdf: 'PDF',
  docx: 'Word (DOCX)',
  html: 'HTML',
  md: 'Markdown',
  png: 'PNG 图片',
  jpg: 'JPEG 图片',
  xlsx: 'Excel (XLSX)',
};

export const PERMISSION_LABELS: Record<string, string> = {
  VIEW: '只读',
  COMMENT: '评论',
  EDIT: '可编辑',
};
