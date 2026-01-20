---
trigger: manual
---

# SK-OMS 项目开发规则

## 项目概述

本项目是基于RuoYi框架的后台管理系统（SK-OMS），采用Spring Boot 2.5.15 + MyBatis + Shiro架构，使用Oracle数据库，主要用于订单管理系统（OMS）的开发。

## 技术栈规范

### 核心技术
- **开发语言**: Java 8
- **框架**: Spring Boot 2.5.15
- **ORM框架**: MyBatis 3.x
- **安全框架**: Apache Shiro 1.13.0
- **数据库**: Oracle (ojdbc8驱动)
- **连接池**: Druid 1.2.27
- **模板引擎**: Thymeleaf
- **API文档**: Swagger 3
- **JSON处理**: Fastjson 1.2.83
- **定时任务**: Quartz
- **构建工具**: Maven

### 依赖管理
- Lombok: 简化实体类代码
- PageHelper: 分页插件
- Ehcache: 缓存框架

## 项目结构规范

### 模块划分

```
SK-OMS/
├── skoms-admin/          # 启动模块，包含主应用类和Web控制器
├── skoms-framework/      # 核心框架模块（Shiro配置、拦截器、切面等）
├── skoms-system/         # 系统模块（用户、角色、权限、菜单等系统级功能）
├── skoms-business/       # 业务模块（OMS业务逻辑）
├── skoms-quartz/         # 定时任务模块
└── skoms-common/         # 通用工具类模块（注解、常量、工具类等）
```

### 包结构规范

每个业务模块应遵循以下包结构：

```
com.skoms.[module]/
├── domain/              # 实体类/DO（数据对象）
├── mapper/              # MyBatis Mapper接口
├── service/             # 服务层接口
│   └── impl/           # 服务层实现类
├── controller/          # 控制器（仅在admin模块）
└── task/               # 定时任务（如需要）
```

### 资源文件规范

```
resources/
├── mapper/              # MyBatis XML映射文件
│   ├── system/         # 系统模块映射文件
│   └── business/       # 业务模块映射文件
├── mybatis/            # MyBatis全局配置
├── static/             # 静态资源
├── templates/          # Thymeleaf模板
├── application.yml     # 主配置文件
├── application-druid.yml  # 数据源配置
└── logback.xml        # 日志配置
```

## 编码规范

### 命名规范

#### 1. 包名
- 全部小写
- 使用点分隔
- 示例: `com.skoms.business.service`

#### 2. 类名
- **实体类**: 使用业务名称，大写开头，驼峰命名
  - 示例: `Omsapitask`, `SysUser`, `SysDept`
- **Mapper接口**: 实体名 + `Mapper`
  - 示例: `OmsapitaskMapper`, `SysUserMapper`
- **Service接口**: `I` + 实体名 + `Service`
  - 示例: `ISysUserService`, `ISysDictTypeService`
- **Service实现类**: 实体名 + `ServiceImpl`
  - 示例: `SysUserServiceImpl`, `SysDictTypeServiceImpl`
- **Controller**: 业务名 + `Controller`
  - 示例: `SysUserController`, `DemoOperateController`
- **工具类**: 功能名 + `Utils`
  - 示例: `StringUtils`, `DateUtils`, `ShiroUtils`

#### 3. 方法名
- 小写开头，驼峰命名
- **查询**: `select`, `get`, `query`, `find`, `list`
  - 单个: `selectById`, `getUserById`
  - 列表: `selectList`, `listUsers`
- **新增**: `insert`, `add`, `save`
- **修改**: `update`, `edit`, `modify`
- **删除**: `delete`, `remove`
- **批量操作**: `batch` + 操作
  - 示例: `batchInsert`, `batchDelete`

#### 4. 变量名
- 小写开头，驼峰命名
- 常量: 全大写，下划线分隔
  - 示例: `CODE_TAG`, `MSG_TAG`, `DEFAULT_RESOURCE_PATTERN`

### 注解使用规范

#### 1. 实体类注解
```java
@Data                    // Lombok：生成getter/setter等
public class Omsapitask {
    private String pid;
    private String entid;
}
```

对于需要继承通用字段的实体，使用BaseEntity：
```java
public class SysUser extends BaseEntity {
    // createBy, createTime, updateBy, updateTime, remark 已在BaseEntity中定义
}
```

#### 2. Mapper接口注解
```java
@Mapper                  // 标识MyBatis Mapper接口
public interface OmsapitaskMapper {
    int insert(Omsapitask record);
    List<Omsapitask> selectByTaskType(String taskType);
}
```

#### 3. Service实现类注解
```java
@Service                 // Spring服务层组件
public class SysDictTypeServiceImpl implements ISysDictTypeService {
    @Autowired           // 依赖注入
    private SysDictTypeMapper dictTypeMapper;
    
    @Transactional       // 事务控制
    public int deleteDictType(Long dictId) {
        // ...
    }
}
```

#### 4. Controller注解
```java
@Controller              // 传统页面控制器
@RequestMapping("/system/user")
public class SysUserController extends BaseController {
    // ...
}

@RestController          // RESTful API控制器
@RequestMapping("/api/user")
public class ApiUserController extends BaseController {
    // ...
}
```

#### 5. Swagger文档注解（API开发）
```java
@Api("用户信息管理")
@RestController
public class TestController {
    
    @ApiOperation("获取用户列表")
    @GetMapping("/list")
    public R<List<UserEntity>> userList() {
        // ...
    }
    
    @ApiOperation("获取用户详细")
    @ApiImplicitParam(name = "userId", value = "用户ID", required = true, 
                      dataType = "int", paramType = "path", dataTypeClass = Integer.class)
    @GetMapping("/{userId}")
    public R<UserEntity> getUser(@PathVariable Integer userId) {
        // ...
    }
}
```

#### 6. 自定义注解使用
```java
// 操作日志记录
@Log(title = "用户管理", businessType = BusinessType.INSERT)
public AjaxResult add(@Validated @RequestBody SysUser user) {
    // ...
}

// 数据权限
@DataScope(deptAlias = "d", userAlias = "u")
public List<SysUser> selectUserList(SysUser user) {
    // ...
}

// XSS过滤
public class SysUser {
    @Xss(message = "用户名称不能包含脚本字符")
    private String userName;
}

// 防止重复提交
@RepeatSubmit
@PostMapping("/add")
public AjaxResult addSave(@Validated @RequestBody SysUser user) {
    // ...
}
```

### 数据库访问规范

#### 1. MyBatis Mapper XML编写

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper
PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
"http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.skoms.system.mapper.SysUserMapper">

    <!-- ResultMap定义 -->
    <resultMap type="SysUser" id="SysUserResult">
        <id     property="userId"     column="user_id"      />
        <result property="userName"   column="user_name"    />
        <result property="email"      column="email"        />
    </resultMap>
    
    <!-- SQL片段复用 -->
    <sql id="selectUserVo">
        select user_id, user_name, email, phonenumber, status
        from sys_user
    </sql>
    
    <!-- 查询语句 -->
    <select id="selectUserList" parameterType="SysUser" resultMap="SysUserResult">
        <include refid="selectUserVo"/>
        <where>
            <if test="userName != null and userName != ''">
                AND user_name like concat('%', #{userName}, '%')
            </if>
            <if test="status != null and status != ''">
                AND status = #{status}
            </if>
        </where>
    </select>
    
    <!-- 插入语句（Oracle使用序列） -->
    <insert id="insertUser" parameterType="SysUser">
        insert into sys_user(
            user_id, user_name, email, create_time
        ) values (
            seq_sys_user.nextval, #{userName}, #{email}, sysdate
        )
    </insert>
    
    <!-- 批量插入 -->
    <insert id="batchInsert" parameterType="java.util.List">
        insert into omsapitask (PID, ENTID, KEYID)
        <foreach collection="list" item="item" separator="union all">
            select #{item.pid}, #{item.entid}, #{item.keyid} from dual
        </foreach>
    </insert>
    
</mapper>
```

#### 2. Oracle特定语法

- **分页**: 使用PageHelper插件，无需手写ROWNUM
- **序列**: 主键使用序列，如 `seq_sys_user.nextval`
- **日期函数**: 使用 `sysdate`
- **字符串拼接**: 使用 `concat()` 或 `||`
- **CLOB字段**: 使用 `TO_CHAR()` 转换
  ```xml
  select TO_CHAR(notice_content) as notice_content from sys_notice
  ```

#### 3. 动态SQL规范

- 使用 `<if>` 进行条件判断
- 使用 `<where>` 自动处理AND/OR
- 使用 `<foreach>` 处理集合
- 字符串判空: `!= null and != ''`

### Controller层规范

#### 1. 继承BaseController

所有Controller必须继承`BaseController`，可使用以下方法：

```java
public class SysUserController extends BaseController {
    
    // 分页查询
    @GetMapping("/list")
    public TableDataInfo list(SysUser user) {
        startPage();  // 开启分页
        List<SysUser> list = userService.selectUserList(user);
        return getDataTable(list);  // 返回分页数据
    }
    
    // 新增/编辑操作
    @PostMapping("/add")
    public AjaxResult add(@RequestBody SysUser user) {
        return toAjax(userService.insertUser(user));
    }
    
    // 直接返回成功/失败
    @DeleteMapping("/{userId}")
    public AjaxResult remove(@PathVariable Long userId) {
        int result = userService.deleteUserById(userId);
        if (result > 0) {
            return success("删除成功");
        }
        return error("删除失败");
    }
}
```

#### 2. 返回结果规范

- **页面请求**: 返回 `AjaxResult`
  ```java
  AjaxResult.success()           // 成功，默认消息
  AjaxResult.success("操作成功")   // 成功，自定义消息
  AjaxResult.success(data)       // 成功，返回数据
  AjaxResult.error()             // 失败，默认消息
  AjaxResult.error("操作失败")     // 失败，自定义消息
  ```

- **分页请求**: 返回 `TableDataInfo`
  ```java
  TableDataInfo rspData = getDataTable(list);
  ```

- **API请求**: 返回 `R<T>`
  ```java
  R.ok()                         // 成功
  R.ok(data)                     // 成功，返回数据
  R.fail("失败原因")              // 失败
  ```

#### 3. 参数校验

```java
@PostMapping("/add")
public AjaxResult add(@Validated @RequestBody SysUser user) {
    // @Validated触发JSR-303校验
    return toAjax(userService.insertUser(user));
}
```

### Service层规范

#### 1. 接口定义

```java
public interface ISysUserService {
    /**
     * 查询用户列表
     * @param user 用户信息
     * @return 用户集合
     */
    List<SysUser> selectUserList(SysUser user);
    
    /**
     * 新增用户
     * @param user 用户信息
     * @return 结果
     */
    int insertUser(SysUser user);
}
```

#### 2. 实现类规范

```java
@Service
public class SysUserServiceImpl implements ISysUserService {
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Override
    public List<SysUser> selectUserList(SysUser user) {
        return userMapper.selectUserList(user);
    }
    
    @Override
    @Transactional  // 涉及多表操作需添加事务
    public int insertUser(SysUser user) {
        // 业务逻辑处理
        return userMapper.insertUser(user);
    }
}
```

#### 3. 事务管理

- 单表查询: 不需要事务
- 单表写操作: 建议添加 `@Transactional`
- 多表写操作: 必须添加 `@Transactional`
- 异常处理: 抛出运行时异常触发回滚，或使用 `ServiceException`

```java
@Transactional
public int deleteUser(Long userId) {
    // 删除用户
    int result = userMapper.deleteUserById(userId);
    if (result == 0) {
        throw new ServiceException("用户不存在");
    }
    // 删除用户角色关联
    userRoleMapper.deleteUserRole(userId);
    return result;
}
```

### 异常处理规范

#### 1. 统一异常处理

项目使用`GlobalExceptionHandler`统一处理异常，无需在Controller中try-catch。

#### 2. 业务异常

```java
// 抛出业务异常
if (user == null) {
    throw new ServiceException("用户不存在");
}
```

异常会被全局异常处理器捕获并返回友好提示。

#### 3. 自定义异常类型

- `ServiceException`: 业务异常
- `DemoModeException`: 演示模式异常
- `user.*`: 用户相关异常（如`UserNotFoundException`）

### 日志规范

#### 1. 日志级别

- **ERROR**: 系统错误、异常信息
- **WARN**: 警告信息
- **INFO**: 重要业务流程
- **DEBUG**: 调试信息

#### 2. 使用方式

```java
public class SysUserServiceImpl implements ISysUserService {
    
    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);
    
    public void processUser(SysUser user) {
        log.info("开始处理用户: {}", user.getUserName());
        try {
            // 业务逻辑
            log.debug("用户处理详情: {}", user);
        } catch (Exception e) {
            log.error("处理用户失败: {}", user.getUserName(), e);
            throw e;
        }
    }
}
```

或在Controller中使用BaseController提供的logger：

```java
public class SysUserController extends BaseController {
    public AjaxResult add(@RequestBody SysUser user) {
        logger.info("新增用户: {}", user.getUserName());
        return toAjax(userService.insertUser(user));
    }
}
```

#### 3. 操作日志

使用`@Log`注解记录重要操作：

```java
@Log(title = "用户管理", businessType = BusinessType.INSERT)
@PostMapping("/add")
public AjaxResult add(@RequestBody SysUser user) {
    return toAjax(userService.insertUser(user));
}
```

### 分页处理规范

使用PageHelper插件进行分页：

```java
// Controller层
@GetMapping("/list")
public TableDataInfo list(SysUser user) {
    startPage();  // 自动从请求参数获取pageNum和pageSize
    List<SysUser> list = userService.selectUserList(user);
    return getDataTable(list);  // 自动封装total和rows
}
```

前端传参：`?pageNum=1&pageSize=10`

### 数据权限规范

使用`@DataScope`注解实现数据权限过滤：

```java
@DataScope(deptAlias = "d", userAlias = "u")
public List<SysUser> selectUserList(SysUser user) {
    return userMapper.selectUserList(user);
}
```

在Mapper XML中添加权限过滤占位符：

```xml
<select id="selectUserList" resultMap="SysUserResult">
    select u.user_id, u.user_name, d.dept_name
    from sys_user u
    left join sys_dept d on u.dept_id = d.dept_id
    <!-- 数据权限过滤 -->
    ${params.dataScope}
</select>
```

### 缓存使用规范

#### 1. Ehcache缓存

```java
// 使用CacheUtils
CacheUtils.put("dictCache", key, value);
Object value = CacheUtils.get("dictCache", key);
CacheUtils.remove("dictCache", key);
```

#### 2. 字典缓存

```java
// 获取字典
List<SysDictData> dictList = DictUtils.getDictCache("sys_user_sex");

// 刷新字典缓存
DictUtils.clearDictCache();
```

### 工具类使用规范

项目提供了丰富的工具类，位于`skoms-common`模块：

```java
// 字符串工具
StringUtils.isEmpty(str)
StringUtils.isNotEmpty(str)
StringUtils.format("Hello {}", name)

// 日期工具
DateUtils.getNowDate()
DateUtils.parseDate(str)
DateUtils.parseDateToStr("yyyy-MM-dd", date)

// Shiro工具
ShiroUtils.getSysUser()        // 获取当前用户
ShiroUtils.getUserId()          // 获取当前用户ID
ShiroUtils.getLoginName()       // 获取当前登录名
ShiroUtils.getSubject()         // 获取Subject

// Servlet工具
ServletUtils.getRequest()
ServletUtils.getResponse()
ServletUtils.getParameter("key")
ServletUtils.isAjaxRequest(request)

// IP工具
IpUtils.getIpAddr(request)

// Excel工具
ExcelUtil<SysUser> util = new ExcelUtil<>(SysUser.class);
util.exportExcel(list, "用户数据");
```

## 开发流程规范

### 新增业务功能开发流程

1. **创建数据库表**
   - 在 `sql/` 目录下维护SQL脚本
   - Oracle表名和字段名建议大写

2. **生成实体类**（Domain）
   - 位置: `skoms-business/src/main/java/com/skoms/business/domain/`
   - 使用Lombok的`@Data`注解
   - 如需通用字段（createBy等），继承`BaseEntity`

3. **创建Mapper接口**
   - 位置: `skoms-business/src/main/java/com/skoms/business/mapper/`
   - 添加`@Mapper`注解

4. **编写Mapper XML**
   - 位置: `skoms-business/src/main/resources/mapper/business/`
   - 定义resultMap和SQL语句

5. **创建Service接口和实现类**
   - 接口位置: `skoms-business/src/main/java/com/skoms/business/service/`
   - 实现位置: `skoms-business/src/main/java/com/skoms/business/service/impl/`
   - 实现类添加`@Service`注解

6. **创建Controller**
   - 位置: `skoms-admin/src/main/java/com/skoms/web/controller/`
   - 继承`BaseController`
   - 添加`@Controller`或`@RestController`注解

7. **测试验证**
   - 启动应用进行功能测试
   - 检查日志输出

### 代码生成器使用

项目集成了代码生成器，可快速生成CRUD代码：

1. 登录系统
2. 进入"系统工具" -> "代码生成"
3. 选择数据表
4. 配置生成信息
5. 生成代码并导入项目

## 配置文件规范

### application.yml

```yaml
# 应用名称
spring:
  application:
    name: sk-oms
  
  # 模板引擎
  thymeleaf:
    mode: HTML
    encoding: utf-8
    cache: false
  
  # 文件上传
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 20MB

# MyBatis配置
mybatis:
    # 搜索指定包别名
    typeAliasesPackage: com.skoms.**.domain
    # 配置mapper的扫描，找到所有的mapper.xml映射文件
    mapperLocations: classpath*:mapper/**/*Mapper.xml
    # 加载全局的配置文件
    configLocation: classpath:mybatis/mybatis-config.xml

# PageHelper分页插件
pagehelper: 
  helperDialect: oracle
  reasonable: true
  supportMethodsArguments: true
  params: count=countSql

# Shiro配置
shiro:
  user:
    loginUrl: /login
  cookie:
    domain:
    path: /
    httpOnly: true
    maxAge: 30
  session:
    expireTime: 30
    validationInterval: 10
```

### application-druid.yml

```yaml
spring:
    datasource:
        type: com.alibaba.druid.pool.DruidDataSource
        driverClassName: oracle.jdbc.OracleDriver
        druid:
            # 初始连接数
            initialSize: 5
            # 最小连接池数量
            minIdle: 10
            # 最大连接池数量
            maxActive: 20
            # 配置获取连接等待超时的时间
            maxWait: 60000
            # 配置间隔多久才进行一次检测，检测需要关闭的空闲连接，单位是毫秒
            timeBetweenEvictionRunsMillis: 60000
            # 配置一个连接在池中最小生存的时间，单位是毫秒
            minEvictableIdleTimeMillis: 300000
```

## 安全规范

### 1. XSS防护

- 在实体类字段上使用`@Xss`注解
- 系统已配置`XssFilter`全局过滤

```java
public class SysUser {
    @Xss(message = "用户名称不能包含脚本字符")
    private String userName;
}
```

### 2. SQL注入防护

- 使用MyBatis的`#{}`参数占位符
- 避免使用`${}`拼接SQL（除非必要，如动态表名）
- 排序字段使用`SqlUtil.escapeOrderBySql()`过滤

### 3. 权限控制

```java
// 需要特定权限
@RequiresPermissions("system:user:add")
@PostMapping("/add")
public AjaxResult add(@RequestBody SysUser user) {
    return toAjax(userService.insertUser(user));
}

// 需要特定角色
@RequiresRoles("admin")
public AjaxResult removeAll() {
    // ...
}
```

### 4. 防止重复提交

```java
@RepeatSubmit
@PostMapping("/add")
public AjaxResult add(@RequestBody SysUser user) {
    return toAjax(userService.insertUser(user));
}
```

## 运行与部署规范

### 开发环境运行

```bash
# 方式1: 使用IDE运行
# 直接运行 RuoYiApplication.java 主类

# 方式2: 使用Maven
mvn clean install
mvn spring-boot:run

# 方式3: 使用提供的脚本（Windows）
bin\run.bat
```

### 打包部署

```bash
# 清理并打包
bin\clean.bat
bin\package.bat

# 或使用Maven
mvn clean package -DskipTests

# 生成的jar包位置
skoms-admin/target/skoms-admin.jar
```

### 生产环境运行

```bash
# Linux
java -jar skoms-admin.jar

# Windows
ry.bat

# 指定配置文件
java -jar skoms-admin.jar --spring.profiles.active=prod
```

## 代码注释规范

### 1. 类注释

```java
/**
 * 用户信息管理
 * 
 * @author ruoyi
 */
public class SysUserController extends BaseController {
    // ...
}
```

### 2. 方法注释

```java
/**
 * 查询用户列表
 * 
 * @param user 用户信息
 * @return 用户集合
 */
public List<SysUser> selectUserList(SysUser user) {
    return userMapper.selectUserList(user);
}
```

### 3. 字段注释

```java
/** 用户ID */
private Long userId;

/** 登录名称 */
private String loginName;
```

### 4. 重要逻辑注释

```java
// 清除缓存，防止多次使用
request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
```

## 版本控制规范

### Git提交规范

提交消息格式：

```
<type>(<scope>): <subject>

<body>
```

类型（type）：
- **feat**: 新功能
- **fix**: 修复bug
- **docs**: 文档更新
- **style**: 代码格式调整（不影响功能）
- **refactor**: 重构
- **test**: 测试相关
- **chore**: 构建过程或辅助工具变动

示例：
```
feat(user): 添加用户导出功能

fix(login): 修复验证码校验失败问题

refactor(system): 优化角色权限查询逻辑
```

## 性能优化规范

### 1. 数据库优化

- 合理使用索引
- 避免SELECT *，只查询需要的字段
- 分页查询大数据量时使用PageHelper
- 批量操作使用批量插入/更新

### 2. 缓存优化

- 字典数据使用缓存
- 频繁查询的配置数据使用缓存
- 合理设置缓存过期时间

### 3. 代码优化

- 避免在循环中查询数据库
- 使用异步处理耗时操作
- 大文件上传使用流式处理

## 常见问题处理

### 1. Oracle数据库相关

- **字段名大小写**: Oracle默认大写，Mapper XML中使用大写或双引号
- **CLOB字段**: 使用TO_CHAR()转换
- **日期格式**: 统一使用`yyyy-MM-dd HH:mm:ss`格式
- **序列使用**: 主键使用序列自增

### 2. MyBatis相关

- **返回null**: 检查resultMap映射是否正确
- **参数传递**: 多参数使用`@Param`注解或Map
- **动态SQL**: 注意`<where>`和`<if>`的正确使用

### 3. Shiro相关

- **Session失效**: 检查session超时配置
- **权限不生效**: 清除权限缓存后重试
- **Remember Me**: 配置Cookie域和路径

## 附录

### 常用依赖版本

```xml
<properties>
    <spring-boot.version>2.5.15</spring-boot.version>
    <shiro.version>1.13.0</shiro.version>
    <druid.version>1.2.27</druid.version>
    <fastjson.version>1.2.83</fastjson.version>
    <pagehelper.version>1.4.2</pagehelper.version>
    <swagger.version>3.0.0</swagger.version>
</properties>
```

### 常用权限标识

- 查询: `system:user:query`
- 新增: `system:user:add`
- 修改: `system:user:edit`
- 删除: `system:user:remove`
- 导出: `system:user:export`
- 导入: `system:user:import`

### 项目启动端口

- 默认端口: 在`application.yml`中配置（通常8080）
- 数据库端口: Oracle默认1521

---

**注意事项**:

1. 本规范基于RuoYi框架，开发前应熟悉RuoYi官方文档
2. 所有新增功能必须经过测试验证
3. 生产环境部署前需进行完整的功能测试和性能测试
4. 敏感配置（数据库密码等）应使用配置文件管理，不提交到版本库
5. 定期关注框架和依赖的安全更新

**参考文档**:
- RuoYi官方文档: http://doc.ruoyi.vip
- Spring Boot文档: https://spring.io/projects/spring-boot
- MyBatis文档: https://mybatis.org/mybatis-3/zh/index.html
- Apache Shiro文档: https://shiro.apache.org
