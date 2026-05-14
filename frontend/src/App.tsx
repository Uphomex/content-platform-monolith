import { FormEvent, useEffect, useMemo, useState } from 'react';
import {
  Bookmark,
  CheckCircle2,
  FilePenLine,
  Heart,
  MessageCircle,
  RefreshCw,
  Search,
  Send,
  ShieldCheck,
  Sparkles,
  Trash2
} from 'lucide-react';
import {
  createComment,
  createContent,
  deleteContent,
  getContent,
  listComments,
  listContents,
  listReviewTasks,
  recommendationFeed,
  reviewCallback,
  submitReview,
  toggleFavorite,
  toggleLike
} from './api';
import type { CommentItem, ContentDetail, ContentItem, ContentStatus, ReviewTask } from './types';

const statusOptions: Array<{ value: ContentStatus | ''; label: string }> = [
  { value: 'APPROVED', label: '已分发' },
  { value: 'DRAFT', label: '草稿' },
  { value: 'PENDING_REVIEW', label: '审核中' },
  { value: 'REJECTED', label: '已驳回' },
  { value: '', label: '全部默认' }
];

const initialEditor = {
  authorId: 10001,
  title: 'AIGC 视频内容分发策略复盘',
  summary: '从审核、标签、召回和互动信号四个角度复盘内容分发链路。',
  coverUrl: '',
  body: '这是一篇示例内容。发布后先进入 AI 审核，审核通过后写入 Elasticsearch，并进入推荐候选池。',
  tagsText: 'AIGC,推荐,审核',
  publishNow: true
};

function App() {
  const [editor, setEditor] = useState(initialEditor);
  const [keyword, setKeyword] = useState('');
  const [status, setStatus] = useState<ContentStatus | ''>('APPROVED');
  const [contents, setContents] = useState<ContentItem[]>([]);
  const [feed, setFeed] = useState<ContentItem[]>([]);
  const [selected, setSelected] = useState<ContentDetail | null>(null);
  const [comments, setComments] = useState<CommentItem[]>([]);
  const [commentText, setCommentText] = useState('');
  const [reviewTasks, setReviewTasks] = useState<ReviewTask[]>([]);
  const [reviewResult, setReviewResult] = useState({ passed: true, reason: '内容安全，允许分发', riskScore: 0.03 });
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');

  const selectedTask = useMemo(() => reviewTasks.find((task) => task.status === 'PENDING'), [reviewTasks]);

  async function refreshList() {
    const page = await listContents({ keyword, status, page: 0, size: 20 });
    setContents(page.items);
  }

  async function refreshFeed() {
    setFeed(await recommendationFeed(12));
  }

  async function selectContent(contentId: number) {
    const detail = await getContent(contentId);
    setSelected(detail);
    const commentPage = await listComments(contentId);
    setComments(commentPage.items);
    setReviewTasks(await listReviewTasks(contentId));
  }

  async function run(action: () => Promise<void>, successMessage: string) {
    setBusy(true);
    setNotice('');
    try {
      await action();
      setNotice(successMessage);
    } catch (error) {
      setNotice(error instanceof Error ? error.message : '请求失败');
    } finally {
      setBusy(false);
    }
  }

  async function handleCreate(event: FormEvent) {
    event.preventDefault();
    await run(async () => {
      const created = await createContent({
        authorId: editor.authorId,
        title: editor.title,
        summary: editor.summary,
        coverUrl: editor.coverUrl,
        body: editor.body,
        tags: editor.tagsText.split(',').map((tag) => tag.trim()).filter(Boolean),
        publishNow: editor.publishNow
      });
      setSelected(created);
      setReviewTasks(await listReviewTasks(created.id));
      await refreshList();
    }, '内容已保存');
  }

  async function handleReviewCallback() {
    if (!selected || !selectedTask) {
      setNotice('没有待处理审核任务');
      return;
    }
    await run(async () => {
      const updated = await reviewCallback({
        requestId: selectedTask.requestId,
        contentId: selected.id,
        passed: reviewResult.passed,
        riskScore: reviewResult.riskScore,
        reason: reviewResult.reason,
        labels: reviewResult.passed ? ['normal'] : ['risk']
      });
      setSelected(updated);
      setReviewTasks(await listReviewTasks(selected.id));
      await refreshList();
      await refreshFeed();
    }, '审核回调已处理');
  }

  async function handleComment() {
    if (!selected || !commentText.trim()) return;
    await run(async () => {
      await createComment(selected.id, editor.authorId, commentText);
      setCommentText('');
      const page = await listComments(selected.id);
      setComments(page.items);
      setSelected(await getContent(selected.id));
      await refreshFeed();
    }, '评论已发布');
  }

  useEffect(() => {
    refreshList();
    refreshFeed();
  }, []);

  return (
    <main className="shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">C</div>
          <div>
            <strong>内容中台</strong>
            <span>发布 · 审核 · 分发</span>
          </div>
        </div>
        <nav>
          <a href="#publish"><FilePenLine size={18} />发布台</a>
          <a href="#audit"><ShieldCheck size={18} />审核台</a>
          <a href="#feed"><Sparkles size={18} />推荐流</a>
        </nav>
      </aside>

      <section className="workspace">
        <header className="topbar">
          <div>
            <h1>内容运营控制台</h1>
            <p>面向资讯、短视频、社区图文等内容业务的单体学习项目</p>
          </div>
          <button className="ghost" onClick={() => run(async () => {
            await refreshList();
            await refreshFeed();
          }, '数据已刷新')} disabled={busy}>
            <RefreshCw size={16} />刷新
          </button>
        </header>

        {notice && <div className="notice">{notice}</div>}

        <section id="publish" className="panel editor-grid">
          <form onSubmit={handleCreate} className="editor-form">
            <div className="section-title">
              <FilePenLine size={18} />
              <h2>内容发布平台</h2>
            </div>
            <label>
              作者 ID
              <input type="number" value={editor.authorId} onChange={(event) => setEditor({ ...editor, authorId: Number(event.target.value) })} />
            </label>
            <label>
              标题
              <input value={editor.title} onChange={(event) => setEditor({ ...editor, title: event.target.value })} />
            </label>
            <label>
              摘要
              <textarea rows={2} value={editor.summary} onChange={(event) => setEditor({ ...editor, summary: event.target.value })} />
            </label>
            <label>
              封面 URL
              <input value={editor.coverUrl} onChange={(event) => setEditor({ ...editor, coverUrl: event.target.value })} />
            </label>
            <label>
              正文
              <textarea rows={8} value={editor.body} onChange={(event) => setEditor({ ...editor, body: event.target.value })} />
            </label>
            <label>
              标签
              <input value={editor.tagsText} onChange={(event) => setEditor({ ...editor, tagsText: event.target.value })} />
            </label>
            <div className="row-actions">
              <label className="checkline">
                <input type="checkbox" checked={editor.publishNow} onChange={(event) => setEditor({ ...editor, publishNow: event.target.checked })} />
                立即提交审核
              </label>
              <button type="submit" disabled={busy}><Send size={16} />保存内容</button>
            </div>
          </form>

          <div className="list-pane">
            <div className="section-title">
              <Search size={18} />
              <h2>内容列表</h2>
            </div>
            <div className="filters">
              <input placeholder="标题 / 正文关键词" value={keyword} onChange={(event) => setKeyword(event.target.value)} />
              <select value={status} onChange={(event) => setStatus(event.target.value as ContentStatus | '')}>
                {statusOptions.map((option) => <option key={option.label} value={option.value}>{option.label}</option>)}
              </select>
              <button className="ghost" onClick={() => run(refreshList, '列表已更新')} disabled={busy}><Search size={15} />查询</button>
            </div>
            <div className="content-list">
              {contents.map((item) => (
                <button className={`content-row ${selected?.id === item.id ? 'active' : ''}`} key={item.id} onClick={() => run(() => selectContent(item.id), '详情已加载')}>
                  <span className={`badge ${item.status.toLowerCase()}`}>{item.status}</span>
                  <strong>{item.title}</strong>
                  <small>{item.summary}</small>
                  <span className="metrics">
                    <Heart size={14} />{item.stats?.likeCount ?? 0}
                    <Bookmark size={14} />{item.stats?.favoriteCount ?? 0}
                    <MessageCircle size={14} />{item.stats?.commentCount ?? 0}
                  </span>
                </button>
              ))}
            </div>
          </div>
        </section>

        <section id="audit" className="panel detail-grid">
          <div>
            <div className="section-title">
              <ShieldCheck size={18} />
              <h2>审核系统</h2>
            </div>
            {selected ? (
              <article className="detail">
                <div className="detail-head">
                  <span className={`badge ${selected.status.toLowerCase()}`}>{selected.status}</span>
                  <h3>{selected.title}</h3>
                </div>
                <p>{selected.summary}</p>
                <div className="tag-row">
                  {selected.tags?.map((tag) => <span key={tag}>{tag}</span>)}
                </div>
                <pre>{selected.body}</pre>
                <div className="row-actions">
                  <button className="ghost" disabled={busy} onClick={() => run(async () => {
                    const updated = await submitReview(selected.id, selected.authorId);
                    setSelected(updated);
                    setReviewTasks(await listReviewTasks(selected.id));
                  }, '内容已提交审核')}><ShieldCheck size={15} />提交审核</button>
                  <button className="danger" disabled={busy} onClick={() => run(async () => {
                    await deleteContent(selected.id, selected.authorId);
                    setSelected(null);
                    await refreshList();
                  }, '内容已删除')}><Trash2 size={15} />删除</button>
                </div>
              </article>
            ) : <div className="empty">选择一条内容</div>}
          </div>

          <div className="audit-card">
            <h3>AI 回调</h3>
            <div className="task-box">
              <span>待处理 RequestId</span>
              <strong>{selectedTask?.requestId ?? '无'}</strong>
            </div>
            <label className="checkline">
              <input type="checkbox" checked={reviewResult.passed} onChange={(event) => setReviewResult({ ...reviewResult, passed: event.target.checked })} />
              审核通过
            </label>
            <label>
              风险分
              <input type="number" step="0.01" value={reviewResult.riskScore} onChange={(event) => setReviewResult({ ...reviewResult, riskScore: Number(event.target.value) })} />
            </label>
            <label>
              结果说明
              <textarea rows={3} value={reviewResult.reason} onChange={(event) => setReviewResult({ ...reviewResult, reason: event.target.value })} />
            </label>
            <button onClick={handleReviewCallback} disabled={busy || !selectedTask}><CheckCircle2 size={16} />发送回调</button>
            <div className="task-list">
              {reviewTasks.map((task) => (
                <div key={task.id}>
                  <span className={`badge ${task.status.toLowerCase()}`}>{task.status}</span>
                  <small>{task.requestId}</small>
                </div>
              ))}
            </div>
          </div>
        </section>

        <section className="panel detail-grid">
          <div>
            <div className="section-title">
              <MessageCircle size={18} />
              <h2>互动中心</h2>
            </div>
            {selected ? (
              <div className="interactions">
                <div className="row-actions">
                  <button className="ghost" disabled={busy} onClick={() => run(async () => {
                    await toggleLike(selected.id, editor.authorId);
                    setSelected(await getContent(selected.id));
                    await refreshList();
                  }, '点赞状态已更新')}><Heart size={16} />点赞 {selected.stats?.likeCount ?? 0}</button>
                  <button className="ghost" disabled={busy} onClick={() => run(async () => {
                    await toggleFavorite(selected.id, editor.authorId);
                    setSelected(await getContent(selected.id));
                    await refreshList();
                  }, '收藏状态已更新')}><Bookmark size={16} />收藏 {selected.stats?.favoriteCount ?? 0}</button>
                </div>
                <div className="comment-box">
                  <textarea rows={3} value={commentText} onChange={(event) => setCommentText(event.target.value)} />
                  <button onClick={handleComment} disabled={busy}><Send size={16} />评论</button>
                </div>
                <div className="comments">
                  {comments.map((comment) => (
                    <div key={comment.id} className="comment">
                      <strong>用户 {comment.userId}</strong>
                      <p>{comment.body}</p>
                      <small>{new Date(comment.createdAt).toLocaleString()}</small>
                    </div>
                  ))}
                </div>
              </div>
            ) : <div className="empty">选择一条内容</div>}
          </div>

          <div id="feed">
            <div className="section-title">
              <Sparkles size={18} />
              <h2>推荐分发</h2>
            </div>
            <div className="feed-list">
              {feed.map((item, index) => (
                <button key={item.id} className="feed-item" onClick={() => run(() => selectContent(item.id), '详情已加载')}>
                  <span>#{index + 1}</span>
                  <strong>{item.title}</strong>
                  <small>{item.stats?.likeCount ?? 0} 赞 · {item.stats?.favoriteCount ?? 0} 藏 · {item.stats?.commentCount ?? 0} 评</small>
                </button>
              ))}
            </div>
          </div>
        </section>
      </section>
    </main>
  );
}

export default App;

