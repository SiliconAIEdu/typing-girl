# Typing Girl · Luna & Keys

## 项目概览

Luna & Keys 是面向儿童的键盘、中英文输入练习游戏。玩家可以中途保存草稿，下次登录后继续练习；完成课程可获得钻石并收集陪练小猫。浏览器通过同源游戏 API 读取进度和设置，游戏后端通过 Silicon Campus 平台校验玩家身份。

## 目录结构

```text
typing-girl/
├── type-girl-web/                # 浏览器端游戏
│   ├── src/                     # 课程、练习引擎、界面和账号交互
│   ├── public/                  # 图片、音频等静态资源
│   ├── scripts/                 # 课程同步、开发服务器和打包
│   └── tests/                   # 前端自动化测试
└── typing-girl-service/          # Maven 后端
    ├── typing-girl-common/      # 公共组件
    ├── typing-girl-server/      # 业务和数据访问
    ├── typing-girl-web/         # HTTP 入口和 Spring Boot 启动模块
    ├── sql/                     # 按日期归档的建表与迁移脚本
    ├── Dockerfile
    └── pom.xml
```

## 模块与核心包

| 模块 | 主要职责 |
| --- | --- |
| 游戏前端 | `src/engine.js` 处理练习逻辑，`practice-draft.js` 和 `player-settings.js` 分别处理练习草稿与玩家设置。课程、收藏和奖励规则见[前端说明](type-girl-web/README.md)。 |
| typing-girl-common | 封装统一接口响应、全局异常处理、请求过滤和用户上下文。 |
| typing-girl-server | `com.lab.modules.login` 对接平台鉴权，`modules.progress` 处理练习进度和记录，`modules.settings` 读写玩家设置。 |
| typing-girl-web | `com.lab.controller` 提供登录、进度和设置接口，`config` 与 `interceptor` 负责请求配置和登录校验。 |

## 技术栈与运行配置

- 前端使用 JavaScript ES modules、CSS 和 Node.js 22+；后端使用 JDK 21、Maven、Spring Boot 2.7.18 和 MyBatis-Plus。
- 游戏服务名为 `typing-girl`，默认端口为 `9300`，接口前缀为 `/typing-girl/api/`。本机默认使用 `local`，测试容器使用 `test`，各自从同名 Nacos 命名空间读取 `DEFAULT_GROUP / typing-girl.yaml`。
- 平台管理玩家账号和游戏令牌。游戏后端通过 `campus.platform-url` 和 `campus.service-key` 访问平台。游戏数据使用独立 MySQL 库和账号 `typing_girl`，进度、练习记录和设置分别保存在 `typing_player_progress`、`typing_practice_run`、`typing_player_settings`。

## 本地开发

先确认所选环境的 Nacos、数据库和平台服务可达。在仓库根目录打开两个终端，分别启动后端和前端。

后端：

```sh
cd typing-girl-service
./mvnw package
java -jar typing-girl-web/target/typing-girl-web-0.0.1-SNAPSHOT.jar
```

前端：

```sh
cd type-girl-web
npm run dev
```

访问 [本地游戏](http://127.0.0.1:4178/)。开发服务器把游戏 API 请求转发到本机 9300 端口。前端目录下运行 `npm test` 执行测试，`npm run build` 生成 `dist/`。

## 测试环境部署

前后端共用本仓库的 `test` 分支。Jenkins 任务 `typing-girl-web-test` 构建并部署前端静态资源，`typing-girl-test` 构建并部署 Java 服务。测试站点通过同域名下的 `/typing-girl/api/` 转发游戏请求。
