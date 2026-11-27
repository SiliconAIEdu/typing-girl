# Typing Girl

前端在 `type-girl-web`，后端在 `typing-girl-service`。与 Kick & Keys 共用 MySQL 的 `kick_key.player_account`
，两款游戏分别管理登录令牌。Typing Girl 将成绩和奖励写入 kick_key 中独立的 typing_player_progress 和 typing_practice_run
表。首次部署需执行 typing-girl-service/sql/20261126/typing_player_progress.sql。玩家练习设置使用独立表，部署前执行
typing-girl-service/sql/20261127/typing_player_settings.sql。练习草稿随账号同步，设备语音偏好和旧存档保存在浏览器。

## 本地启动

后端按激活的 profile 从对应的 Nacos 命名空间加载 `DEFAULT_GROUP/typing-girl.yaml`。本机默认使用 `local`，Docker 镜像默认使用
`test`。

使用 JDK 21 启动后端：

```sh
cd typing-girl-service
./mvnw package
java -jar typing-girl-web/target/typing-girl-web-*.jar
```

另开终端启动前端：

```sh
cd type-girl-web
npm run dev
```

打开 http://127.0.0.1:4178/ 。开发服务器将 `/typing-girl/api/` 转发至本机 9300。生产环境需在前端域名配置同路径反向代理。local
和 test 从对应 Nacos 命名空间的 `DEFAULT_GROUP/typing-girl.yaml` 加载共享的 MySQL 和 Redis 配置。

## 测试环境玩家身份与数据

平台服务负责玩家账号、登录和令牌验证。Typing Girl 以 MySQL 用户 `typing_girl` 访问同名库，保存练习记录、进度和玩家设置。
