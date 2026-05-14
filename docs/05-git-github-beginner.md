# Git 到 GitHub 手把手说明

这份文档解释如何把项目提交到本地 Git，再推送到 GitHub。初学者重点理解每一步在做什么。

## 1. Git 是什么

Git 是版本控制工具。它记录文件变化，让你能知道：

- 哪些文件改了
- 每次提交改了什么
- 以后如何回到某个版本
- 如何把代码推送到远程仓库

## 2. 初始化仓库

如果当前目录还不是 Git 仓库：

```bash
git init
```

查看状态：

```bash
git status
```

常见输出：

```text
Untracked files
```

意思是文件还没有被 Git 跟踪。

## 3. 暂存文件

把项目文件加入暂存区：

```bash
git add content-platform-monolith
```

暂存区可以理解成“准备进入下一次提交的文件清单”。

## 4. 创建提交

```bash
git commit -m "Create content platform monolith"
```

提交信息要简短说明这次改了什么。

## 5. 创建 GitHub 仓库

方式一：在 GitHub 网页创建。

1. 打开 https://github.com/new
2. Repository name 填 `content-platform-monolith`
3. 选择 Public 或 Private
4. 不要勾选自动生成 README，因为本地已经有 README
5. 创建后复制仓库地址，例如：

```text
https://github.com/your-name/content-platform-monolith.git
```

方式二：使用 GitHub CLI。

```bash
gh auth login
gh repo create content-platform-monolith --private --source=. --remote=origin
```

本机如果没有 `gh`，需要先安装 GitHub CLI。

## 6. 绑定远程仓库

如果用网页创建仓库，需要把本地仓库和 GitHub 地址绑定：

```bash
git remote add origin https://github.com/your-name/content-platform-monolith.git
```

查看远程地址：

```bash
git remote -v
```

## 7. 推送到 GitHub

第一次推送：

```bash
git branch -M main
git push -u origin main
```

以后再推送：

```bash
git push
```

## 8. 常见错误

### 没有登录

```text
Authentication failed
```

解决：使用 GitHub CLI 登录，或配置 GitHub Token。

```bash
gh auth login
```

### 远程仓库已存在内容

```text
rejected because the remote contains work that you do not have locally
```

初学者建议新建空仓库，避免第一次就处理合并冲突。

### 推送分支名不一致

本地叫 `master`，远程默认叫 `main` 时，可以执行：

```bash
git branch -M main
git push -u origin main
```

## 9. 推荐提交节奏

不要等项目全部写完才提交。真实工作中建议这样提交：

```text
提交 1：初始化后端工程
提交 2：实现内容发布和审核
提交 3：实现互动中心
提交 4：实现前端控制台
提交 5：补充文档和启动脚本
```

本次为了交付完整项目，可以先做一个总提交。

