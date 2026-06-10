# openclaw_skill_All

Spring Boot Multi-Datasource Project - 支持 MySQL、Oracle、SQL Server 三大数据库

## 项目简介

本项目是一个 Spring Boot 多数据源配置示例，演示如何同时连接和管理三个不同的数据库：
- **MySQL** - 开源关系型数据库
- **Oracle** - 甲骨文商业数据库
- **SQL Server** - 微软商业数据库

## 技术栈

| 技术 | 版本 |
|------|------|
| Java | 8 |
| Spring Boot | 2.7.18 |
| MyBatis | 2.2.2 |
| Druid | 1.2.18 |
| Maven | 3.x |

## 项目结构

```
openclaw_skill_All/
├── pom.xml                           # Maven 配置文件
├── README.md                         # 项目说明文档
├── src/main/java/com/openclaw/
│   ├── OpenclawApplication.java      # 应用启动类
│   ├── config/
│   │   ├── MySQLConfig.java          # MySQL 数据源配置
│   │   ├── OracleConfig.java         # Oracle 数据源配置
│   │   ├── SqlServerConfig.java      # SQL Server 数据源配置
│   │   └── DatabaseInitConfig.java   # 数据库初始化配置
│   ├── controller/
│   │   └── TestController.java       # 测试接口控制器
│   ├── service/
│   │   └── TestService.java          # 测试服务类
│   └── entity/
│       ├── mysql/                    # MySQL 实体类
│       ├── oracle/                  # Oracle 实体类
│       └── sqlserver/                # SQL Server 实体类
└── src/main/resources/
    ├── application.yml               # 应用配置文件
    └── mapper/                        # MyBatis Mapper XML
```

## API 接口

### 测试所有数据源
```
GET /api/test
```
返回示例：
```json
{
  "mysql": {
    "status": "success",
    "data": [
      {"id": 1, "name": "MySQL Record 1", "description": "...", "source": "mysql"}
    ]
  },
  "oracle": {
    "status": "success",
    "data": [...]
  },
  "sqlserver": {
    "status": "success",
    "data": [...]
  }
}
```

### 单独测试各数据源
- `GET /api/test/mysql` - 测试 MySQL
- `GET /api/test/oracle` - 测试 Oracle
- `GET /api/test/sqlserver` - 测试 SQL Server

### 健康检查
```
GET /api/health
```

## 数据库配置

配置文件位置：`src/main/resources/application.yml`

### MySQL 配置
```yaml
spring:
  datasource:
    mysql:
      url: jdbc:mysql://localhost:3306/test_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
      username: admin123
      password: admin123
      driver-class-name: com.mysql.cj.jdbc.Driver
```

### Oracle 配置
```yaml
spring:
  datasource:
    oracle:
      url: jdbc:oracle:thin:@localhost:1521:ORCL
      username: admin123
      password: admin123
      driver-class-name: oracle.jdbc.OracleDriver
```

### SQL Server 配置
```yaml
spring:
  datasource:
    sqlserver:
      url: jdbc:sqlserver://localhost:1433;DatabaseName=test_db;encrypt=false;trustServerCertificate=true
      username: admin123
      password: admin123
      driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
```

## 如何运行

### 1. 前置要求

- JDK 8 或更高版本
- Maven 3.x
- 至少一个数据库服务运行中（MySQL/Oracle/SQL Server）

### 2. 修改数据库配置

编辑 `src/main/resources/application.yml`，修改以下配置：

1. **主机地址**：将 `localhost` 改为你的数据库服务器地址
2. **端口号**：根据实际情况修改端口
3. **数据库名**：确保数据库已创建
4. **账号密码**：修改为你的数据库账号密码

示例（修改为远程服务器）：
```yaml
spring:
  datasource:
    mysql:
      url: jdbc:mysql://192.168.1.100:3306/your_database
      username: your_username
      password: your_password
```

### 3. 创建数据库

确保数据库已创建（应用会自动创建表）：

**MySQL:**
```sql
CREATE DATABASE test_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**Oracle:**
```sql
-- Oracle 通常使用 SYSTEM 或其他管理员账户创建
CREATE TABLESPACE your_tablespace DATAFILE 'your_datafile.dbf' SIZE 100M;
```

**SQL Server:**
```sql
CREATE DATABASE test_db;
```

### 4. 编译和运行

```bash
# 进入项目目录
cd openclaw_skill_All

# 编译项目
mvn clean package -DskipTests

# 运行项目
java -jar target/openclaw_skill_All-1.0.0.jar
```

或者使用 Maven 运行：

```bash
mvn spring-boot:run
```

### 5. 测试接口

项目启动后，访问：

```bash
# 测试所有数据源
curl http://localhost:8080/api/test

# 测试 MySQL
curl http://localhost:8080/api/test/mysql

# 健康检查
curl http://localhost:8080/api/health
```

## 自动初始化

项目启动时会自动执行以下操作：

1. **创建测试表** - 在各数据库中创建 `test_data` 表
2. **插入测试数据** - 插入 3 条测试记录
3. **日志输出** - 控制台显示初始化结果

如果表已存在或数据已插入，会自动跳过，不会重复插入。

## 常见问题

### 1. 连接数据库失败

**检查项：**
- 数据库服务是否启动
- 主机地址和端口是否正确
- 防火墙是否放行数据库端口
- 数据库账号密码是否正确

### 2. Oracle 驱动找不到

Oracle 官方 Maven 仓库需要额外配置。如果下载失败，可以：

1. 手动下载 ojdbc8.jar
2. 安装到本地 Maven 仓库：
```bash
mvn install:install-file -Dfile=ojdbc8.jar -DgroupId=com.oracle.database.jdbc -DartifactId=ojdbc8 -Dversion=21.9.0.0 -Dpackaging=jar
```

### 3. SQL Server 连接被拒绝

确保 SQL Server 已启用 TCP/IP 协议：
1. 打开 SQL Server Configuration Manager
2. 选择 SQL Server Network Configuration
3. 启用 TCP/IP 协议
4. 重启 SQL Server 服务

## Druid 连接池配置

项目使用 Druid 作为连接池，主要参数：

| 参数 | 默认值 | 说明 |
|------|--------|------|
| initial-size | 5 | 初始连接数 |
| min-idle | 5 | 最小空闲连接数 |
| max-active | 20 | 最大活跃连接数 |
| max-wait | 60000 | 最大等待时间(毫秒) |

如需调整，修改 `application.yml` 中对应数据库的 `druid` 配置。

## 扩展建议

1. **Druid 监控页面** - 可启用 Druid 的 Web 监控功能
2. **事务管理** - 可以为每个数据源配置独立的事务管理器
3. **多数据源切换** - 可以使用 AbstractRoutingDataSource 实现动态数据源切换

## License

MIT License
