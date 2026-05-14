# 前端 React 与 TypeScript 入门

前端位于 `frontend` 目录，使用 React + TypeScript + Vite。

## 1. Vite 是什么

Vite 是前端开发服务器和构建工具。开发时运行：

```bash
npm.cmd run dev
```

它会启动 `http://localhost:5173`，并把 `/api` 请求代理到后端 `http://localhost:8080`。

配置在：

```text
frontend/vite.config.ts
```

## 2. React 组件

`App.tsx` 是主组件：

```tsx
function App() {
  return <main>...</main>;
}
```

React 组件本质上是一个函数，返回页面结构。

## 3. useState

状态用 `useState`：

```tsx
const [keyword, setKeyword] = useState('');
```

- `keyword` 是当前值
- `setKeyword` 用来修改值
- 修改状态后，React 会重新渲染页面

## 4. 表单受控组件

输入框绑定状态：

```tsx
<input value={keyword} onChange={(event) => setKeyword(event.target.value)} />
```

这叫受控组件。页面显示什么由 React 状态决定。

## 5. TypeScript 类型

后端返回的内容类型在 `types.ts`：

```ts
export interface ContentItem {
  id: number;
  authorId: number;
  title: string;
  status: ContentStatus;
}
```

类型能帮助你提前发现字段拼错。例如后端叫 `publishedAt`，前端写成 `publishAt`，TypeScript 会报错。

## 6. API 封装

所有请求都放在 `api.ts`：

```ts
export async function listContents(params: {...}) {
  return request<PageResponse<ContentItem>>(`/api/contents?...`);
}
```

页面不要到处写 `fetch`，统一封装后更容易处理错误、鉴权和接口前缀。

## 7. 前端和后端如何联动

创建内容：

```text
App.tsx 表单提交
  -> api.ts createContent
  -> POST /api/contents
  -> ContentController.create
  -> ContentCommandService.create
```

审核回调：

```text
App.tsx 点击发送回调
  -> api.ts reviewCallback
  -> POST /api/reviews/callbacks
  -> ReviewController.callback
  -> ReviewService.handleCallback
```

## 8. 初学者常见问题

- 前端 404：确认 Vite 是否启动
- 后端 500：看 Maven 控制台异常
- 跨域失败：确认 `app.frontend-origin` 是 `http://localhost:5173`
- 接口无响应：确认后端 8080 和 Docker 服务都启动
- TypeScript 报错：优先看字段名和类型是否和 `types.ts` 一致

