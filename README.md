# VCT CN 无畏契约国内战队选手资讯平台

基于前后端分离思想设计的 VCT CN 赛事战队与选手资讯系统。项目根目录清晰划分为 `backend/`、`frontend/`、`sql/`，后端提供 Thymeleaf 管理页面与 `/api/**` REST 接口，Vue 3 前端通过 Axios 调用接口展示数据。

## 技术选型
- 后端：Spring Boot 4.1.3（试卷所写 4.1.11 在 Maven 中央仓库尚未发布，采用已发布的最新 4.1.x）、Java 21、Maven 3.9、MyBatis
- 前端：Vue 3 + Vite 6 + Axios（独立工程，位于 `frontend/`）
- 兼容视图：Thymeleaf + Bootstrap 5 + Chart.js + ECharts（用户大厅与管理后台）
- 数据库：MySQL 8.0，脚本位于 `sql/vct_cn.sql`

## 目录结构
```text
vct-cn-manager/
├─ backend/      Spring Boot 后端工程（pom.xml + src）
├─ frontend/     Vue 3 + Vite 独立前端工程
├─ sql/          数据库初始化脚本与数据版本
├─ start-demo.ps1  一键启动脚本
├─ RULES.md      AI 协作规范
├─ prompt-log.md 关键提示词与修正记录
└─ README.md     项目说明
```

## 数据库初始化
```bash
mysql -uroot -p < sql/vct_cn.sql
```

## 启动方式
```bash
# 后端
mvn -f backend/pom.xml clean package -DskipTests
java -jar backend/target/vct-cn-manager-1.0.0.jar

# 前端（需 Node.js 20+）
cd frontend
npm install
npm run dev
```
后端地址 `http://localhost:8080`，Vue 前端地址 `http://localhost:5173`，Vite 已配置 `/api` 代理。

## 默认测试账号
- 管理员：`admin / admin123`
- 普通用户：`user / user123`
- 禁用账号：`banned / 123456`

## REST 接口
- `GET /api/teams`：战队列表
- `GET /api/players`：选手列表
- `GET /api/matches`：赛程列表
- `GET /api/news`：资讯列表
- `GET /api/banners`：首页海报
- `GET /api/statistics`：统计看板数据

## 核心业务亮点
特别关心与收藏隔离、赛程/资讯优先展示、资讯长文与评论自动审核、消息通知、个人主页与注销账号、管理员资讯管理、评论批量审核、ECharts 统计看板与 CSV 导出。
