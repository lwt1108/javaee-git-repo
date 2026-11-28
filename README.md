# JavaEE Git 仓库创建实验

JavaEE 企业级开发课程实验：创建本地 Git 仓库，并将代码提交到 GitHub 远程仓库。

## 项目结构

```
javaee-git-demo/
├── pom.xml                                  # Maven 配置（WAR 项目）
├── src/main/java/com/example/javaee/        # Servlet 源码
├── src/main/webapp/                         # JSP 与 WEB-INF 配置
└── .gitignore                               # 忽略编译产物
```

## Git 操作步骤

```bash
git init
git add .
git commit -m "Initial JavaEE project"
git remote add origin https://github.com/lwt1108/javaee-git-repo.git
git push -u origin main
```

## 本地运行

使用 Maven 打包：

```bash
mvn package
```

将生成的 `target/javaee-git-demo.war` 部署到 Tomcat 9+，访问：

- `http://localhost:8080/javaee-git-demo/` — 首页
- `http://localhost:8080/javaee-git-demo/hello?name=Student` — Servlet 示例
