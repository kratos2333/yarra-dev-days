# 部署这个演示（可选）

这门课不讲打包。这份笔记是为了以后还能把公开演示重新搭起来。

镜像分两段构建，基础镜像是 Temurin 27。进程以非 root 用户运行，并设置 `SPRING_PROFILES_ACTIVE=prod`。

宿主需要提供：

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- 如果进程不该听 8080，再给 `PORT`
- 只有 Ask the Desk 需要回答时，才给 `OPENAI_API_KEY`

`prod` 配置会关掉 OpenTelemetry 导出，并在每天凌晨 4:00（Australia/Melbourne）把 JSON 示例数据装回去，因为演示账号是大家共用的。

`railway.json` 只是告诉托管方用 Dockerfile。本地跑应用不需要它。
