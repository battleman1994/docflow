export interface User {
  id: number;
  phone: string;
  nickname?: string;
  avatarUrl?: string;
  wechatUnionId?: string;
  alipayUserId?: string;
  createdAt: string;
  updatedAt: string;
}

export interface Document {
  id: number;
  title: string;
  originalFilename: string;
  filePath: string;
  mimeType: string;
  fileSize: number;
  fileExtension: string;
  thumbnailPath?: string;
  ownerId: number;
  folderId?: number;
  deleted: boolean;
  tags?: string;
  description?: string;
  createdAt: string;
  updatedAt: string;
}

export interface Folder {
  id: number;
  name: string;
  ownerId: number;
  parentId?: number;
  children: Folder[];
  sortOrder: number;
  createdAt: string;
  updatedAt: string;
}

export interface Conversion {
  id: number;
  documentId: number;
  userId: number;
  sourceFormat: string;
  targetFormat: string;
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';
  resultFilePath?: string;
  errorMessage?: string;
  retryCount: number;
  progressPercent: number;
  createdAt: string;
  updatedAt: string;
}

export interface ShareLink {
  id: number;
  token: string;
  documentId: number;
  createdBy: number;
  permission: 'VIEW' | 'COMMENT' | 'EDIT';
  password?: string;
  expiresAt?: string;
  maxViews?: number;
  viewCount: number;
  revoked: boolean;
  createdAt: string;
}

export interface PageResult<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string;
  timestamp: string;
}

export type LoginMethod = 'phone' | 'wechat' | 'alipay';
