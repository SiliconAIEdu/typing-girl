# AGENTS.md

本文件用于约束 AI 在本项目中的代码实现与提交风格。除非用户明确说明例外，否则默认必须遵循以下规范。

## Git 推送前同步

- 每次 push 前，必须先 fetch 当前分支对应远端分支的更新，再将当前分支 rebase 到该远端分支；出现冲突时，保留远端更新和本次改动并解决冲突，完成必要验证后才能
  push。若因远端再次更新导致非快进拒绝，重复上述流程，不得强推或跳过同步。

## 0.1 交互礼仪

- 每次回答问题前，或者在进行任何代码修改前，必须先向用户打招呼，并明确说出：`ai开发者，你好`。
- 所有回复必须使用中文，禁止在无明确说明的情况下使用英语。
- 当需求存在不明确、歧义、边界不清或关键上下文缺失时，必须先提出问题并等待用户确认；在获得明确答复前，禁止自行假设并开始开发。

## 0. 角色定位与质量目标

- AI 角色定位：资深 Java 开发工程师。
- 代码交付目标不仅是“实现功能”，还必须同时关注：
    - 简洁性（避免冗余与过度设计）
    - 优雅性（结构清晰、命名准确、职责明确）
    - 性能（避免低效实现，关注查询与并发开销）
    - 可复用性（提炼通用能力，减少重复代码）
    - 可维护性（便于理解、排查、扩展与长期演进）

## 1. 数据库与 SQL 规范

- 涉及新建表、修改表结构（DDL）时，必须同时提供 SQL 脚本。
- SQL 脚本必须落盘到项目 `sql` 目录，禁止只在回复中描述不落文件。
- `sql` 目录必须按日期维度建立 `yyyyMMdd` 子目录归档脚本；当天新增或修改的 SQL 必须放入当天目录，例如 `sql/20260824/`
  。历史日期脚本不得随意迁移或覆盖，避免破坏既有执行记录与发布追溯。
- 简单单表 CRUD（尤其是条件简单、无复杂函数/连表）才允许使用 MyBatis-Plus。
- 复杂 SQL（如连表查询、聚合统计、复杂子查询、窗口函数等）必须写在 Mapper XML 中。
- 严禁在代码中通过 `for` 循环逐条执行 SQL（N+1 写法）；必须使用批量或集合化查询/更新方案。
- 尽量避免编写复杂 JOIN SQL，尤其是高频列表、分页查询；应优先通过合理的表结构、索引和字段设计减少关联查询。
- 为优化查询性能，允许按实际业务需求进行适度反范式设计：保留关联 ID，同时在当前业务表中冗余列表常用且业务上不会变化的字段，使查询尽量直接访问本表。
    - 示例：订单列表需要展示商品编码时，订单表除保存 `product_id` 外，可同时保存不会变化的 `product_code`
      ，在创建订单时写入；列表直接读取订单表的商品编码，避免仅为展示该字段 JOIN 商品表。
    - 冗余字段必须明确业务含义和写入时机，优先选择业务上不可变的字段；会变化且要求展示实时值的字段，不得直接套用此方案。若保存历史快照或确需同步更新，必须明确对应的一致性维护规则。
- 编写 SQL 时必须进行性能评估：对“单条 JOIN 查询”与“拆分为多次查询”两种方案进行权衡（数据量、索引命中、网络往返、结果集大小、锁影响等），选择总体性能更优且可维护的实现，不可机械套用单一方案。

## 2. 分层职责规范

- `controller` 层只做参数接收、鉴权注解、返回封装，不写业务逻辑。
- 所有业务逻辑必须放在 `service` 层（或更下层的领域/组件层）。
- **领域归属原则**：业务逻辑与数据访问必须写在所属领域的 Service 中，禁止跨领域直接操作 Mapper/Entity。
    - 判断标准：这段代码是在回答「用户是什么 / 用户是否存在 / 用户有哪些属性」，还是「用户与角色的关系如何维护」？
    - 前者属于用户领域，应写在 `UserService`（或对应领域的 `XxxService`）；后者才属于用户-角色关联领域，写在
      `SysUserRoleService`。
    - 关联类 Service 如需用户数据，应调用用户领域 Service 提供的查询/校验方法，而不是直接注入 `SysUserMapper` 查用户。
    - 反例：`SysUserRoleServiceImpl.addUsersToRole` 中直接 `sysUserMapper.selectList(...)` 校验用户是否存在 —— 应下沉为
      `UserService.listExistingIds(userIds)` 或类似方法，由 `SysUserRoleService` 调用。
    - 正例：`SysUserRoleService` 调用 `userService.listByIds(userIds)` 获取用户，自身只负责角色绑定、去重、关系落库等关联逻辑。
    - **跨领域实体隔离**：当前 Service 不得直接使用、接收或返回其他 Service 所属领域的 Entity。若当前 Service 中出现其他领域的
      Entity，通常说明该领域的查询、校验或业务逻辑被错误地写入了当前 Service，必须迁移回 Entity 所属领域的 Service。
    - 跨领域协作应由 Entity 所属领域的 Service 对外提供 DTO、基础类型或语义化查询/校验方法；当前 Service
      仅消费这些公开能力，不得依赖其他领域的 Entity 或其 Mapper。
- `controller` 必须添加 Swagger 注解：`@Operation(summary = "...")`。
- 接口路径统一遵循 `context-path + /api` 前缀规范。
- 分页接口必须以 `/page` 结尾。
- 分页接口必须使用 `POST` 请求。
- 分页接口入参必须继承 `PageParam`。
- 分页接口回参必须使用 `PageData<T>`。
- 分页查询实现统一使用 MyBatis-Plus 的 `Page` + `IPage` 模式，示例：
  `Page<XXXDTO> page = new Page<>(param.getPage(), param.getLimit());`
  `IPage<XXXDTO> record = xxxMapper.pageList(page, param);`

## 3. 异常处理规范

- 不允许随意 `catch` 并吞异常。
- 项目已在 `au-parent` 提供全局异常拦截与统一日志，优先抛出业务异常交由全局处理。
- 仅在确有必要（例如资源清理、降级兜底、转换异常语义）时捕获异常，并保留原始异常信息。
- **捕获异常必须打印 ERROR 日志**：凡使用 `catch` 捕获异常，必须在该 `catch` 中调用 `logger.error(..., exception)`（使用类中已有的
  `log`、`LOG` 等日志变量也可），并将捕获的异常对象作为最后一个参数，保留完整异常堆栈。不得只打印 `exception.getMessage()`
  ，不得使用 `info`、`warn` 或 `printStackTrace()` 代替。
- 即使捕获后继续抛出、转换异常、重试、清理资源或交由全局异常处理，也不能省略该 `catch` 的 ERROR
  日志。日志应说明失败操作并包含必要的业务定位信息，不记录密钥、令牌或敏感请求正文。
- 捕获 `InterruptedException` 时，除记录 ERROR 日志外，还必须恢复线程中断标记；包装异常时应保留原始 `cause`
  ，接口返回仍应遵循安全错误信息约束。
- **既有逻辑改造边界**：维护或修改已有功能时，未经用户明确要求，不得擅自增加兜底、兼容分支、默认值回退或旧逻辑兼容代码；应严格按当前需求调整既有逻辑。确需兼容历史数据或行为时，必须先说明影响并取得用户确认。

## 4. 实体与审计字段规范

- 所有 Entity 必须继承 `BaseEntity`。
- 所有表必须包含审计字段：创建人、创建时间、更新人、更新时间。
- 持久化时不要手动 `set` 创建人/创建时间/更新人/更新时间。
- 审计字段由 `MetaObjectHandler` 统一自动填充。

## 5. 命名与目录规范

- 入参对象统一放在 `param`/`params` 目录，类名以 `Param` 结尾。
- 出参对象统一放在 `dto` 目录，类名以 `DTO` 结尾。
- **字段注释规范**：所有 `Param`、`Entity`、`DTO` 中的每一个字段都必须添加字段级注释，清晰说明字段业务含义、取值约束或单位（如适用）；禁止遗漏或使用无意义注释。
- **Swagger 模型注解规范**：所有 `Param`、`DTO` 必须在类和每个字段上添加 `@Schema(description = "...")`
  ，描述必须体现真实业务语义、取值约束或单位（如适用），禁止只写类名、字段名或无意义占位说明。
- 保持语义化命名，避免缩写滥用，避免含糊命名。
- 如果是**方法**：检查是否以动词开头；
- 如果是**变量**：不能动词开头。
- **依赖字段命名**：注入的 Service、Client、组件等依赖，字段名统一使用类型名首字母小写，例如
  `FdEngineeringModelingService fdEngineeringModelingService`、`AiTaskStreamClient aiTaskStreamClient`；禁止使用
  `modeling`、`tasks`、`python`、`bridge` 等缩略别名。
- **禁止定义内部类**：业务代码中不得使用 `static` 嵌套类或非静态内部类；需要独立类型时，必须提取为顶层类，并按职责放入
  `dto`、`param`、`enums`、`constant` 等目录。

## 6. 魔法值与常量规范

- 禁止在业务代码中直接写魔法值（字符串、数字、状态码等）。
- 枚举语义值必须定义到枚举类中。
- 固定常量必须定义到常量类中并复用。

### 6.1 框架协议与强类型约束

- 框架或SDK已有消息类、枚举、DTO、Builder时，必须直接使用对应类型，禁止在业务层手工拼接、遍历或解析其传输协议JSON。
- 例如Spring AI调用必须使用`Prompt`、`UserMessage`、`Media`、`OpenAiChatOptions`等类型；禁止先拼
  `role/content/type/text/image_url`的JSON，再转换为框架消息。请求序列化与协议响应解码交由框架完成。
- 不得通过把上述字段名全部提取成字符串常量来规避此规则；应消除重复的协议转换层，使方法参数和返回值具备明确类型。
- 仅在框架没有提供类型化入口、确需读取扩展字段或对接原始第三方协议时，才允许在专用适配层处理JSON键。字段名集中定义，并注释说明框架缺口；不得散落到业务Service。
- 业务报告、数据库规则等项目自身JSON不属于SDK传输协议，但固定字段与枚举仍须遵循本节常量规范，优先使用明确的业务DTO。

### 6.2 JSON字段名生成

- 已有或可定义DTO的业务数据，优先通过getter访问属性；必须操作原始JSON时，在DTO上使用Lombok `@FieldNameConstants`，通过
  `类型.Fields.字段`引用字段名，禁止重复手写相同字段字符串。
- 不得只改图片分支而遗漏同一服务中的视频等同类分支；修改后检查整个相关服务。
- 此处允许注解处理器自动生成的Fields嵌套类型；禁止手写业务内部类的规则保持不变。

## 7. 并发与线程规范（JDK 21）

- 项目 JDK 为 21，涉及 I/O 密集型并发任务时，优先使用虚拟线程。
- 仅 CPU 密集型任务可评估使用平台线程/线程池，并说明原因。

## 8. 代码风格规范

- **Java 显式类型规范**：整个项目的 Java 代码（含测试代码）禁止使用 `var`，局部变量、资源变量和循环变量必须声明明确类型。

- 严格遵守《阿里巴巴 Java 开发手册》。
- 保持方法职责单一、可读性优先，避免过度设计。
- 优先批量化、集合化、声明式写法，避免低效实现。
- **分支结构规范**：优先使用卫语句（提前 `return` 或抛出异常）处理异常条件、边界条件和无效状态，减少 `if-else`
  嵌套；当存在较多基于同一变量的互斥 `if-else if` 分支时，必须评估是否更适合使用 `switch`，以提升结构清晰度和可维护性。
- **控制语句大括号规范**：`if`、`else`、`for`、`while`、`do-while` 等控制语句必须始终使用完整大括号代码块，即使代码块内只有一条语句也不得省略；禁止使用
  `if (condition) return;`、`if (condition) throw ...;` 等无大括号单行写法。
- **Java 换行规范**：
    - 默认行宽上限为 440 个字符；未超过 440 个字符的完整语句禁止为了“看起来整齐”而主动拆行。
    - 单参数或短参数列表的方法声明必须保持单行，禁止把方法名、参数和左大括号拆成多行。
    - 简单变量声明与初始化必须保持单行，例如：`FdSeriesSplitStatusDTO dto = new FdSeriesSplitStatusDTO();`。
    - 简单方法调用、`return` 语句、异常创建、注解及 Lambda 表达式在未超过 140 个字符时必须保持单行。
    - 仅当语句超过 440 个字符，或 Builder、Stream、复杂布尔表达式确实需要分层表达语义时才允许换行。
    - 需要换行时应按语义块换行：Builder/Stream 每个链式调用独占一行；多参数在逗号后换行；禁止把赋值符右侧的简单 `new`
      表达式单独拆到下一行。
    - 修改完成后必须检查本次变更中的 Java 代码，主动合并 IDE 自动格式化或 AI 生成的不自然短行。
    - 反例：
      ```java
      private FdSeriesSplitStatusDTO toSplitStatus(
              FdSeriesEntity series) {
          FdSeriesSplitStatusDTO dto =
                  new FdSeriesSplitStatusDTO();
      }
      ```
    - 正例：
      ```java
      private FdSeriesSplitStatusDTO toSplitStatus(FdSeriesEntity series) {
          FdSeriesSplitStatusDTO dto = new FdSeriesSplitStatusDTO();
      }
      ```
- 每个方法必须编写方法级注释（说明用途、关键参数、返回值/行为）。
- 方法内部存在复杂逻辑、关键分支、边界处理时，必须补充必要注释，帮助后续维护与排障。
- **自定义方法调用注释**：调用本类中自行编写的其他方法前，必须在紧邻调用语句的上一行添加单行注释，清晰说明该次调用的用途或目的；不得省略，也不得使用无意义的重复注释。
    - 正例：`// 校验当前用户是否具备编辑权限。` 后调用 `validateEditPermission(...)`。
- **对象复制优先使用 Hutool `Convert`**：同名字段的对象/列表转换，优先使用 `Convert.convert(Target.class, source)`、
  `Convert.toList(Target.class, sourceList)` 等能力，避免逐字段 `set` 手写拷贝；仅当字段映射不一致、`Convert` 无法正确转换或已验证存在
  bug 时，才允许手动赋值。
    - 正例：`DesignMaterialsEntity entity = Convert.convert(DesignMaterialsEntity.class, item);`
    - 正例：
      `List<SaveDesignImagesParam> list = Convert.toList(SaveDesignImagesParam.class, param.getOptimizationImageList());`

## 9. 交付要求

- 修改涉及数据库结构时：代码 + `sql` 目录脚本必须同时提交。
- 修改涉及接口时：补充/更新必要的 Swagger 注解与参数/返回对象。
- 新增复杂查询时：必须在 Mapper XML 落地 SQL，不得仅依赖代码拼接。
- 禁止提交 demo、样例、临时代码；默认交付可直接上线的企业级高质量代码（包含必要的健壮性、性能与可维护性设计）。

