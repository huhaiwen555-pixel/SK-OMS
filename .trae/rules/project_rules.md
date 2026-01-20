# 项目规则 (SK-OMS)

## 1. 技术栈概述
- **核心框架**: Spring Boot 2.5.15
- **基础框架**: 若依 (RuoYi) v4.8.1 (单体版)
- **JDK版本**: Java 8 (1.8)
- **构建工具**: Maven
- **数据库**: Oracle (主要)
- **ORM框架**: MyBatis
- **安全框架**: Apache Shiro
- **模板引擎**: Thymeleaf
- **前端技术**: jQuery, Bootstrap, Layer
- **API文档**: Swagger 3

## 2. 架构规范
- **模块结构**:
  - `skoms-admin`: Web服务入口，Controller层
  - `skoms-framework`: 核心配置，拦截器，基类
  - `skoms-system`: 系统业务服务
  - `skoms-quartz`: 定时任务
  - `skoms-common`: 通用工具类
  - `skoms-business`: OMS业务模块
  - `skoms-generator`: 代码生成
- **分层架构**:
  - `Controller`: 处理Web请求，继承 `BaseController`
  - `Service`: 业务逻辑接口与实现
  - `Mapper`: 数据访问接口
  - `Domain`: 实体类
  - `resources/mapper`: MyBatis XML 映射文件

## 3. 代码规范
- **命名约定**:
  - 类名: PascalCase (e.g., `SysUserController`)
  - 方法/变量: camelCase (e.g., `selectUserList`)
  - 包名: `com.skoms.*`
- **Controller规范**:
  - 必须继承 `BaseController`。
  - 页面跳转方法返回 `String` (模板路径)。
  - 数据接口方法返回 `AjaxResult` 或 `TableDataInfo`，并添加 `@ResponseBody`。
  - 使用 `@RequiresPermissions` 进行权限控制。
  - 使用 `@Log` 注解记录业务操作日志。
- **Service规范**:
  - 接口定义在 `service` 包，实现在 `service.impl` 包。
  - 事务控制使用 `@Transactional`。
- **依赖注入**: 使用 `@Autowired`。

## 4. 数据库规范
- **数据库类型**: Oracle (配置 `pagehelper.helperDialect=oracle`)
- **主键策略**: 通常使用序列或UUID（需根据具体表确认）。
- **字段命名**: snake_case (e.g., `user_id`) 映射到 Java 属性 camelCase。
- **MyBatis配置**:
  - Mapper XML文件位于 `resources/mapper` 目录下。
  - 使用 `resultMap` 进行字段映射。
  - 主数据库为 `skoms`，从数据库为 `wms`。 主数据库为oms数据库,从数据库为wms数据库。

## 5. 前端规范
- **页面位置**: `resources/templates`
- **静态资源**: `resources/static`
- **JS库**: 优先使用项目已集成的 jQuery 插件（如 bootstrap-table, layer, validate）。
- **通用方法**: 使用 `ry-ui.js` 中封装的通用方法（如 `$.table`, `$.operate`）。

## 6. 开发环境配置
- **端口**: 9222
- **启动类**: `skoms-admin/src/main/java/com/skoms/RuoYiApplication.java`
- **配置文件**: `skoms-admin/src/main/resources/application.yml` (主配置), `skoms-admin/src/main/resources/application-druid.yml` (数据源)
- **日志级别**: `com.skoms` 包为 `debug`

## 7. 常用命令（PowerShell）
- **编译打包（全量）**: `mvn clean package`
- **编译打包（仅启动模块）**: `mvn -pl skoms-admin -am clean package`
- **运行（本地开发）**: `mvn -pl skoms-admin spring-boot:run`
- **运行（指定配置）**: `mvn -pl skoms-admin spring-boot:run -Dspring-boot.run.profiles=druid`
- **执行测试**: `mvn test`

## 8. 配置与安全
- **敏感信息**: 禁止提交真实账号、口令、密钥到仓库；本地通过环境变量或私有配置覆盖。
- **日志打印**: 禁止在日志中输出口令、Token、密钥、证件号等敏感字段。
