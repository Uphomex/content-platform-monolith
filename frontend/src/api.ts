import type {
  ApiResponse,
  CommentItem,
  ContentDetail,
  ContentItem,
  ContentStatus,
  CreateContentPayload,
  PageResponse,
  ReviewCallbackPayload,
  ReviewTask
} from './types';

const API_BASE = import.meta.env.VITE_API_BASE ?? '';

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options?.headers ?? {})
    },
    ...options
  });
  const body = (await response.json()) as ApiResponse<T>;
  if (!response.ok || !body.success) {
    throw new Error(body.message || `HTTP ${response.status}`);
  }
  return body.data;
}

export async function createContent(payload: CreateContentPayload) {
  return request<ContentDetail>('/api/contents', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export async function updateContent(contentId: number, payload: CreateContentPayload & { editorId: number; submitReview: boolean }) {
  return request<ContentDetail>(`/api/contents/${contentId}`, {
    method: 'PUT',
    body: JSON.stringify(payload)
  });
}

export async function listContents(params: {
  keyword?: string;
  status?: ContentStatus | '';
  authorId?: string;
  page?: number;
  size?: number;
}) {
  const search = new URLSearchParams();
  if (params.keyword) search.set('keyword', params.keyword);
  if (params.status) search.set('status', params.status);
  if (params.authorId) search.set('authorId', params.authorId);
  search.set('page', String(params.page ?? 0));
  search.set('size', String(params.size ?? 20));
  return request<PageResponse<ContentItem>>(`/api/contents?${search.toString()}`);
}

export async function getContent(contentId: number) {
  return request<ContentDetail>(`/api/contents/${contentId}`);
}

export async function submitReview(contentId: number, authorId: number) {
  return request<ContentDetail>(`/api/contents/${contentId}/submit-review?authorId=${authorId}`, {
    method: 'POST'
  });
}

export async function deleteContent(contentId: number, operatorId: number) {
  return request<void>(`/api/contents/${contentId}?operatorId=${operatorId}`, {
    method: 'DELETE'
  });
}

export async function reviewCallback(payload: ReviewCallbackPayload) {
  return request<ContentDetail>('/api/reviews/callbacks', {
    method: 'POST',
    headers: {
      'X-Callback-Secret': 'dev-callback-secret'
    },
    body: JSON.stringify(payload)
  });
}

export async function listReviewTasks(contentId: number) {
  return request<ReviewTask[]>(`/api/reviews/tasks?contentId=${contentId}`);
}

export async function toggleLike(contentId: number, userId: number) {
  return request(`/api/contents/${contentId}/likes?userId=${userId}`, { method: 'POST' });
}

export async function toggleFavorite(contentId: number, userId: number) {
  return request(`/api/contents/${contentId}/favorites?userId=${userId}`, { method: 'POST' });
}

export async function createComment(contentId: number, userId: number, body: string) {
  return request<CommentItem>(`/api/contents/${contentId}/comments`, {
    method: 'POST',
    body: JSON.stringify({ userId, body })
  });
}

export async function listComments(contentId: number, cursor?: string) {
  const search = new URLSearchParams();
  search.set('size', '10');
  if (cursor) search.set('cursor', cursor);
  return request<PageResponse<CommentItem>>(`/api/contents/${contentId}/comments?${search.toString()}`);
}

export async function recommendationFeed(size = 12) {
  return request<ContentItem[]>(`/api/recommendations/feed?size=${size}`);
}
