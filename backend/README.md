# 后端启动说明

## 技术栈

Spring Boot 3.3.5、Spring MVC、MyBatis、Bean Validation、MySQL 8、BCrypt。

## 启动前准备

1. 安装 JDK 17。
2. 安装并启动 MySQL 8。
3. 执行 `数据库初始化脚本/init.sql` 初始化数据库和基础数据。

## 配置

默认配置在 `src/main/resources/application.properties`：

```properties
DB_URL=jdbc:mysql://localhost:3306/online_registration_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=root
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

可以通过环境变量覆盖：

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_password"
.\mvnw.cmd spring-boot:run
```

## 启动

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

服务地址：`http://localhost:8080`。

## 关键接口

核心接口统一以 `/api` 开头，详见 `../docs/API文档.md`。
