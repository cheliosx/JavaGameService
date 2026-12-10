# 登录服 Flyway 使用说明

本文说明在当前项目中如何执行 Flyway、如何验证迁移结果，以及常见故障如何处理。

## 1. 当前项目的 Flyway 结构

迁移脚本不在 `login-server/src/main/resources` 下，而是统一放在公共模块：

```text
game-common/src/main/resources/db/migration/
├── V1__init_schema.sql
├── V2__seed_data.sql
├── V3__deploy_console.sql
└── V4__client_config.sql
```

登录服通过依赖 `game-common` 把这些脚本打进自己的 jar，因此部署时不需要单独上传 SQL 文件。

登录服启动时由 Spring Boot 自动执行 Flyway。配置位置：

```text
login-server/src/main/resources/application.yml
```

当前配置：

```yaml
spring:
  flyway:
    enabled: true
    baseline-on-migrate: true
    baseline-version: 0
    locations: classpath:db/migration
    table: flyway_schema_history
```

含义：

- `enabled`: 启动时自动执行
- `locations`: 从 classpath 的 `db/migration` 查找脚本
- `table`: 迁移历史表名
- `baseline-on-migrate`: 数据库非空但没有历史表时，以版本 0 建立基线
- `baseline-version: 0`: 基线版本为 0，之后正常执行 V1、V2、V3、V4

历史表：

```text
flyway_schema_history
```

## 2. 推荐执行方式：启动登录服

这是当前项目最简单的执行方式。

### 2.1 准备数据库

Flyway 不会替登录服创建数据库。先由 DBA 或开发人员创建库和账号：

```sql
CREATE DATABASE IF NOT EXISTS chelios
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

CREATE USER IF NOT EXISTS 'chelios'@'%' IDENTIFIED BY 'change-me';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, DROP
  ON chelios.* TO 'chelios'@'%';
FLUSH PRIVILEGES;
```

如果使用初始化向导，向导可以先建库；如果直接启动登录服，数据库必须已经存在。

### 2.2 设置环境变量

PowerShell：

```powershell
$env:MYSQL_HOST="172.20.245.25"
$env:MYSQL_PORT="3306"
$env:MYSQL_DB="d1"
$env:MYSQL_USER="chelios"
$env:MYSQL_PASSWORD="change-me"
```

Linux：

```bash
export MYSQL_HOST=172.20.245.25
export MYSQL_PORT=3306
export MYSQL_DB=d1
export MYSQL_USER=chelios
export MYSQL_PASSWORD=change-me
```

注意：`MYSQL_DB` 必须和实际数据库一致。登录服默认值是 `chelios`，如果实际库叫 `d1`，不设置会出现：

```text
Unknown database 'chelios'
```

### 2.3 启动登录服

先构建：

```bash
mvn clean package -DskipTests
```

再启动：

```bash
java -jar login-server/target/login-server.jar
```

或者从项目根目录运行：

```bash
mvn -pl login-server spring-boot:run
```

Flyway 会在 Spring Boot 初始化数据源后、Web 服务开始处理业务前执行。

### 2.4 查看启动日志

成功时日志类似：

```text
Flyway Community Edition ... by Redgate
Database: jdbc:mysql://172.20.245.25:3306/d1 (MySQL 8.0)
Successfully validated 4 migrations
Current version of schema `d1`: 4
Schema `d1` is up to date. No migration necessary.
```

有迁移执行时会看到：

```text
Migrating schema `d1` to version "4 - client config"
Successfully applied 1 migration
```

### 2.5 验证

```bash
curl http://127.0.0.1:8081/api/meta/health
```

查看历史表：

```sql
SELECT installed_rank, version, description, success, installed_on
FROM flyway_schema_history
ORDER BY installed_rank;
```

`success` 必须全部为 `1`。

## 3. 通过后台初始化向导执行

首次部署时也可以使用 admin-server 的初始化向导：

1. 启动 admin-server
2. 打开 `http://127.0.0.1:8084/#/setup`
3. 填写 MySQL、Redis、管理员和 SMTP
4. 提交

向导内部会：

1. 尝试创建数据库
2. 通过 Flyway 执行 `classpath:db/migration`
3. 创建管理员账号
4. 写入 `config/bootstrap.yml`

对应代码：

```text
admin-server/src/main/java/com/chelios/setup/SetupService.java
```

setup 模式不会启动 Spring Boot 的自动 Flyway，而是直接调用 Flyway API：

```java
Flyway flyway = Flyway.configure()
        .dataSource(jdbcUrl, username, password)
        .locations("classpath:db/migration")
        .load();
flyway.migrate();
```

## 4. 通过 Flyway CLI 执行

项目目前没有配置 Flyway Maven 插件，推荐使用 `flyway` CLI。

### 4.1 执行 migrate

Windows PowerShell 示例：

```powershell
flyway `
  -url="jdbc:mysql://172.20.245.25:3306/d1?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai" `
  -user="chelios" `
  -password="change-me" `
  -locations="filesystem:E:/JavaGameService/game-common/src/main/resources/db/migration" `
  -table="flyway_schema_history" `
  migrate
```

Linux 示例：

```bash
flyway \
  -url="jdbc:mysql://172.20.245.25:3306/d1?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai" \
  -user="chelios" \
  -password="change-me" \
  -locations="filesystem:/opt/JavaGameService/game-common/src/main/resources/db/migration" \
  -table="flyway_schema_history" \
  migrate
```

### 4.2 查看状态

```bash
flyway \
  -url="jdbc:mysql://172.20.245.25:3306/d1" \
  -user="chelios" \
  -password="change-me" \
  -locations="filesystem:/opt/JavaGameService/game-common/src/main/resources/db/migration" \
  info
```

### 4.3 修复历史

`repair` 只修复历史表，不会重做已经失败的 DDL：

```bash
flyway \
  -url="jdbc:mysql://172.20.245.25:3306/d1" \
  -user="chelios" \
  -password="change-me" \
  -locations="filesystem:/opt/JavaGameService/game-common/src/main/resources/db/migration" \
  repair
```

使用场景：

- 已执行迁移的 checksum 变化
- 历史表中存在 failed migration
- 本地删除了已执行的迁移文件

如果 V3 这种 DDL 执行到一半失败，`repair` 不一定能修复已经落库的表结构，需要先人工检查表和索引。

## 5. 可选：使用 Maven 插件

如果希望在 CI 或本地统一用 Maven 执行，可以在 `login-server/pom.xml` 增加 Flyway Maven 插件。项目当前没有这个配置，以下仅作为可选方案：

```xml
<plugin>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-maven-plugin</artifactId>
    <version>10.10.0</version>
    <dependencies>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-mysql</artifactId>
            <version>10.10.0</version>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.3.0</version>
        </dependency>
    </dependencies>
</plugin>
```

执行：

```bash
mvn -f login-server/pom.xml \
  flyway:info \
  -Dflyway.url="jdbc:mysql://172.20.245.25:3306/d1" \
  -Dflyway.user=chelios \
  -Dflyway.password=change-me \
  -Dflyway.locations=filesystem:game-common/src/main/resources/db/migration
```

```bash
mvn -f login-server/pom.xml \
  flyway:migrate \
  -Dflyway.url="jdbc:mysql://172.20.245.25:3306/d1" \
  -Dflyway.user=chelios \
  -Dflyway.password=change-me \
  -Dflyway.locations=filesystem:game-common/src/main/resources/db/migration
```

注意 `-Dflyway.locations` 的相对路径以执行 Maven 的工作目录为准，建议使用绝对路径，避免找不到脚本。

## 6. 迁移文件命名规则

```text
V5__add_xxx.sql
V6__create_xxx_index.sql
```

规则：

- 必须以 `V` 开头
- 版本号递增
- 版本号和描述之间是两个下划线
- 已执行过的迁移不能修改内容
- 不要重复使用版本号
- 版本号一旦发布，后续只能新增，不能重命名或删除

新增迁移后执行：

```bash
mvn clean package -DskipTests
java -jar login-server/target/login-server.jar
```

必须使用 `clean`。如果只执行 `mvn package`，`target/classes` 中可能残留已删除的旧迁移文件，导致 jar 里执行的仍是旧版本。

## 7. 当前迁移版本说明

```text
V1  初始化表结构和种子表
V2  后台角色、权限点、示例区服与公告
V3  发布控制台表、发布服务器、发布版本、发布任务、发布权限
V4  客户端启动配置规则表、默认配置、客户端配置权限
```

历史开发库如果曾经执行过旧版 `V3__unique_role_per_account_server.sql`，当前 V1 已经把唯一索引合并进去，数据库会认为 V3 缺失或 checksum 不一致。

开发环境处理方式：

```sql
DROP DATABASE d1;
CREATE DATABASE d1
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;
```

或者只清理历史表，但必须先确认表结构和索引已经正确：

```sql
DELETE FROM flyway_schema_history;
```

生产环境不要直接删除历史记录，应先备份，并使用 `flyway repair` 或制定专门的数据修复方案。

## 8. 多服务同时启动

当前：

- `login-server` 启动时执行 Flyway
- `admin-server` 正常模式也具备 Flyway 自动配置
- `game-server`、`push-server` 不负责迁移

生产环境建议只让一个服务执行迁移。推荐登录服作为迁移执行者，admin-server 启动时关闭 Flyway：

```bash
SPRING_FLYWAY_ENABLED=false
```

或在 systemd 环境文件中增加：

```text
SPRING_FLYWAY_ENABLED=false
```

多个实例同时执行时 Flyway 会使用历史表锁，但为了避免不必要的竞争，仍建议明确指定一个迁移执行者。

## 9. 常用排错

### Unknown database

```text
Unknown database 'chelios'
```

原因：`MYSQL_DB` 和真实数据库不一致。

检查：

```bash
echo $MYSQL_DB
```

设置正确的库名，或创建对应数据库。

### Access denied

```text
Access denied for user 'chelios'@'x.x.x.x'
```

检查：

- 用户名和密码
- MySQL 用户允许的来源 IP
- 用户是否有建表、改表权限

### checksum mismatch

```text
Validate failed: Migration checksum mismatch
```

原因：已执行迁移文件内容被修改。

开发环境可以清库重建；生产环境不要直接 `clean`，先备份并使用 `repair`，同时确认表结构是否需要人工修复。

### 找不到 V3

```text
Detected applied migration not resolved locally: 3
```

如果旧库执行过旧版 V3，而当前源码已经将 V3 内容合并进 V1，就会触发该错误。开发库建议重建；生产库需要人工核对历史迁移后再修复。

### Failed migration

```text
Detected failed migration to version ...
```

先检查失败步骤是否已经部分落库，再决定：

- 清库重建（仅开发）
- 人工补齐/回滚 DDL
- `flyway repair` 清理失败历史

不要直接反复重启，否则错误历史会持续阻塞启动。

## 10. 开发环境 reset

仅限开发环境：

```sql
DROP DATABASE IF EXISTS d1;
CREATE DATABASE d1
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;
```

然后重新启动登录服，Flyway 会从 V1 开始执行。

不建议使用 `flyway clean` 作为日常操作；生产环境必须禁止 clean。
