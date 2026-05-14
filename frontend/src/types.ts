export type ContentStatus = 'DRAFT' | 'PENDING_REVIEW' | 'APPROVED' | 'REJECTED' | 'OFFLINE' | 'DELETED';

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface PageResponse<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
  hasMore: boolean;
  nextCursor?: string | null;
}

export interface InteractionStats {
  contentId: number;
  likeCount: number;
  favoriteCount: number;
  commentCount: number;
  likedByMe: boolean;
  favoritedByMe: boolean;
}

export interface ContentItem {
  id: number;
  authorId: number;
  title: string;
  summary: string;
  coverUrl?: string;
  tags: string[];
  status: ContentStatus;
  publishedAt?: string;
  stats?: InteractionStats;
}

export interface ContentDetail extends ContentItem {
  body: string;
  reviewMessage?: string;
  updatedAt?: string;
}

export interface CommentItem {
  id: string;
  contentId: number;
  userId: number;
  parentId?: string;
  rootId?: string;
  body: string;
  likeCount: number;
  createdAt: string;
}

export interface CreateContentPayload {
  authorId: number;
  title: string;
  summary: string;
  coverUrl?: string;
  body: string;
  tags: string[];
  publishNow: boolean;
}

export interface ReviewCallbackPayload {
  requestId: string;
  contentId: number;
  passed: boolean;
  riskScore: number;
  reason: string;
  labels: string[];
}

export interface ReviewTask {
  id: number;
  contentId: number;
  requestId: string;
  status: 'PENDING' | 'PASS' | 'REJECT';
  reason?: string;
  labels?: string;
  riskScore?: number;
  createdAt: string;
  finishedAt?: string;
}
