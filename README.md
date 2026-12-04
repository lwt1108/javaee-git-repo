# VCT CN 无畏契约国内战队选手资讯平台

基于 Spring Boot + Thymeleaf + MyBatis + MySQL 8 的赛事战队与选手资讯管理系统，围绕 VCT CN 赛区提供战队、选手、赛程、资讯、收藏、特别关心、评论审核与统计看板等完整业务闭环。

## 技术栈
- 后端：Spring Boot 3.2.5 / Java 21 / Maven 3.9 / MyBatis
- 数据库：MySQL 8.0，初始化脚本 `src/main/resources/db/vct_cn.sql`
- 前端视图：Thymeleaf + Bootstrap 5 + Chart.js + ECharts
- 版本管理：Git + GitHub/Gitee（远程仓库地址请在提交前替换为本人真实地址）

## 目录结构
```text
vct-cn-manager/
├─ src/main/java/com/vctcn/
│  ├─ controller/   控制器：登录、用户端、管理端、扩展功能
│  ├─ service/      业务接口与实现
│  ├─ mapper/       MyBatis 数据访问接口
│  ├─ entity/       实体模型
│  └─ config/       过滤器与全局模型Advice
├─ src/main/resources/
│  ├─ mapper/       MyBatis XML
│  ├─ templates/    Thymeleaf 页面
│  ├─ static/       图片与静态资源
│  └─ db/           数据库初始化脚本与数据版本
├─ start-demo.ps1   演示环境一键启动脚本
└─ pom.xml
```

## 数据库初始化
```bash
mysql -uroot -p < src/main/resources/db/vct_cn.sql
```
默认端口 3306；若本机已占用，可使用 `start-demo.ps1` 启动端口 3307 的私有 MySQL 实例并自动导入。

## 启动方式
```bash
mvn clean package -DskipTests
java -jar target/vct-cn-manager-1.0.0.jar
```
访问 `http://localhost:8080/login`。

## 默认测试账号
- 管理员：`admin / admin123`
- 普通用户：`user / user123`
- 禁用账号：`banned / 123456`

## 核心业务
1. 用户大厅：赛程速览、特别关心置顶、资讯速览、轮播海报、赛程状态筛选。
2. 资讯中心：图文资讯、长篇正文、详情评论、收藏与保存图片。
3. 个人主页：资料修改、特别关心、收藏分类、我的评论、注销账号。
4. 管理后台：用户/战队/选手/赛程/海报/资讯管理、评论审核、ECharts 统计看板与 CSV 导出。

## Git 提交记录
本地仓库按功能节点分阶段提交；推送到 GitHub/Gitee 后，请将远程仓库地址填入实验报告并附提交日志截图。
