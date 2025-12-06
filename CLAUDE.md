# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

SK-OMS (时空OMS系统) is a Java-based Order Management System built on the RuoYi v4.8.1 framework. It's a lightweight, rapid development platform using Spring Boot with a monolithic architecture and server-side rendering via Thymeleaf.

**Technology Stack:**
- Java 1.8
- Spring Boot 2.5.15
- Spring Framework 5.3.39
- MyBatis (with PageHelper for pagination)
- Apache Shiro 1.13.0 (authentication & authorization)
- Thymeleaf (template engine)
- Druid 1.2.27 (database connection pool)
- MySQL (primary database)
- Quartz (scheduled tasks)
- Swagger 3.0.0 (API documentation)

## Build and Run Commands

### Build the project
```bash
mvn clean package
```

### Run the application
```bash
# From the root directory
mvn spring-boot:run -pl skoms-admin

# Or run the JAR directly after building
java -jar skoms-admin/target/skoms-admin.jar
```

### Run with specific profile
```bash
mvn spring-boot:run -pl skoms-admin -Dspring-boot.run.profiles=druid
```

### Database Setup
1. Create MySQL database named `ry`
2. Import SQL scripts from `sql/` directory:
   - `sql/ry_20250416.sql` - Main database schema (MySQL)
   - `sql/quartz.sql` - Quartz scheduler tables (MySQL)
   - Oracle versions also available if needed

3. Update database credentials in `skoms-admin/src/main/resources/application-druid.yml`:
   - Default: `localhost:3306/ry`
   - Username: `root`
   - Password: `password`

### Access the Application
- Application URL: http://localhost:80
- Default credentials: `admin/admin123`
- Druid Monitor: http://localhost:80/druid (credentials: `ruoyi/123456`)
- Swagger API Docs: http://localhost:80/swagger-ui/

## Module Architecture

This is a Maven multi-module project with the following structure:

### skoms-admin
**Entry point module** - Contains the main application class and web controllers.
- Main class: `com.skoms.RuoYiApplication`
- Controllers organized by function:
  - `system/` - System management (users, roles, menus, depts, etc.)
  - `monitor/` - Monitoring (logs, online users, cache, server status)
  - `tool/` - Development tools (code generator, Swagger, form builder)
  - `demo/` - Demo examples
- Static resources and Thymeleaf templates in `src/main/resources/`

### skoms-framework
**Core framework module** - Contains framework-level configurations and components.
- Shiro security configuration (`config/ShiroConfig.java`)
- Shiro filters, realms, and session management (`shiro/`)
- AOP aspects for logging, permissions, data scope (`aspectj/`)
- Dynamic datasource support (`datasource/DynamicDataSource.java`)
- Global exception handler (`web/exception/GlobalExceptionHandler.java`)
- Interceptors for repeat submit prevention

### skoms-system
**Business system module** - Core business entities and services.
- Domain entities: `SysUser`, `SysRole`, `SysMenu`, `SysDept`, `SysDict`, etc.
- Service layer with interfaces (`service/I*.java`) and implementations (`service/impl/*ServiceImpl.java`)
- MyBatis mappers (`mapper/*.java`)
- XML mapper files in `src/main/resources/mapper/`

### skoms-common
**Common utilities module** - Shared utilities, constants, and base classes.
- Annotations: `@Log`, `@DataScope`, `@DataSource`, `@Excel`, `@RepeatSubmit`, `@Sensitive`
- Base classes: `BaseController`, `BaseEntity`, `AjaxResult`, `TableDataInfo`
- Core domain entities in `core/domain/entity/`
- Utility classes in `utils/`: file operations, Excel export, security, HTTP, etc.
- Constants and enums
- Custom exceptions

### skoms-quartz
**Scheduled tasks module** - Quartz job scheduling functionality.
- Job execution and management
- Cron expression support

### skoms-generator
**Code generator module** - Generates CRUD code from database tables.
- Generates Controller, Service, Mapper, Domain, and XML files
- Uses Velocity templates
- Accessible via the web interface under Tools menu

## Key Architectural Patterns

### Controller-Service-Mapper Pattern
Standard three-layer architecture:
1. **Controller** (`skoms-admin/web/controller/`) - Handles HTTP requests, returns views or JSON
2. **Service** (`skoms-system/service/`) - Business logic layer
3. **Mapper** (`skoms-system/mapper/`) - Data access layer (MyBatis)

### Data Permissions with @DataScope
Use `@DataScope` annotation on service methods to automatically filter data by department/role:
```java
@DataScope(deptAlias = "d", userAlias = "u")
public List<SysUser> selectUserList(SysUser user)
```

### Dynamic DataSource Switching
Use `@DataSource` annotation to switch between master/slave databases:
```java
@DataSource(DataSourceType.SLAVE)
public List<SysUser> selectUserList(SysUser user)
```

### Operation Logging
Use `@Log` annotation to automatically record operations:
```java
@Log(title = "用户管理", businessType = BusinessType.INSERT)
public AjaxResult add(@Validated SysUser user)
```

### Excel Import/Export
Use `@Excel` annotation on domain fields for automatic Excel handling:
```java
@Excel(name = "用户名称")
private String userName;
```

### Shiro Security
- Authentication handled by `UserRealm` in `skoms-framework/shiro/realm/`
- Session management via `OnlineSessionDAO`
- Permission checks via `@RequiresPermissions` annotation or `PermissionUtils`
- Password retry limit enforced by `SysPasswordService`

## Configuration Files

### application.yml
Main configuration in `skoms-admin/src/main/resources/application.yml`:
- Server port (default: 80)
- Thymeleaf settings
- File upload limits
- MyBatis configuration
- Shiro settings (session timeout, remember-me, captcha)
- XSS/CSRF protection settings
- Swagger enable/disable

### application-druid.yml
Database configuration:
- Master/slave datasource URLs
- Connection pool settings
- Druid monitoring console credentials

## Common Development Patterns

### Adding a New Business Module
1. Create domain entity in `skoms-system/src/main/java/com/skoms/system/domain/`
2. Create mapper interface in `skoms-system/src/main/java/com/skoms/system/mapper/`
3. Create mapper XML in `skoms-system/src/main/resources/mapper/system/`
4. Create service interface and implementation in `skoms-system/src/main/java/com/skoms/system/service/`
5. Create controller in `skoms-admin/src/main/java/com/skoms/web/controller/`
6. Create Thymeleaf templates in `skoms-admin/src/main/resources/templates/`

Or use the built-in code generator to automate steps 1-6.

### Controller Response Patterns
- Success: `return AjaxResult.success()` or `return AjaxResult.success(data)`
- Error: `return AjaxResult.error("error message")`
- Table data: `return getDataTable(list)` (from `BaseController`)
- Page rendering: `return prefix + "/list"` (Thymeleaf template path)

### Getting Current User
```java
SysUser user = ShiroUtils.getSysUser();
Long userId = ShiroUtils.getUserId();
String loginName = ShiroUtils.getLoginName();
```

### Permission Checks
```java
// In controller
@RequiresPermissions("system:user:add")

// Programmatically
PermissionUtils.hasPermi("system:user:add")
```

## Important Notes

- **Demo Mode**: Set `ruoyi.demoEnabled: false` in `application.yml` for production
- **File Upload Path**: Configure `ruoyi.profile` in `application.yml` (default: `D:/ruoyi/uploadPath`)
- **Session Timeout**: Default 30 minutes, configurable via `shiro.session.expireTime`
- **Password Policy**: Max 5 retry attempts before 10-minute lockout
- **Hot Reload**: DevTools enabled by default for development
- **Package Name**: All code uses `com.skoms` package (customized from original RuoYi's `com.ruoyi`)

## Troubleshooting

### Database Connection Issues
Check `application-druid.yml` for correct database URL, username, and password.

### Shiro Session Issues
Clear browser cookies or check session configuration in `application.yml`.

### Code Generator Not Working
Ensure database tables exist and have proper comments (used for field descriptions).

### Static Resources Not Loading
Check `ruoyi.profile` path exists and has proper permissions.
