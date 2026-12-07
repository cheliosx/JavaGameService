package com.chelios.setup;

import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Properties;

/**
 * 初始化向导核心服务：连接测试、建库/迁移、创建管理员、写入引导配置。
 */
@Slf4j
@Service
public class SetupService {

    private static final String URL_PARAMS = "?useUnicode=true&characterEncoding=utf8"
            + "&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
            + "&rewriteBatchedStatements=true&connectTimeout=5000&socketTimeout=8000";

    private final BootstrapConfigStore configStore;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    public SetupService(BootstrapConfigStore configStore) {
        this.configStore = configStore;
    }

    public SetupResult complete(SetupRequest request) {
        validate(request);
        if (configStore.isInitialized()) {
            throw new SetupException("后台已完成初始化，请直接登录");
        }
        testMysql(request.mysql());
        testRedis(request.redis());

        migrate(request.mysql());
        boolean adminCreated = createAdminIfAbsent(request.mysql(), request.admin());
        try {
            configStore.write(request);
        } catch (Exception e) {
            log.error("写入初始化配置失败", e);
            throw new SetupException("写入 bootstrap.yml 失败: " + e.getMessage());
        }
        return new SetupResult(true, adminCreated,
                adminCreated ? "初始化完成，请重启 admin-server 后登录" : "配置已保存，检测到已有管理员，请使用原账号登录");
    }

    public void testMysql(SetupRequest.MysqlConfig mysql) {
        String url = jdbcUrl(mysql, true);
        try (Connection ignored = DriverManager.getConnection(url, mysql.username(), mysql.password())) {
            log.info("初始化向导 MySQL 连接成功: {}:{}/{}", mysql.host(), mysql.port(), mysql.database());
        } catch (SQLException e) {
            if (e.getErrorCode() == 1049) {
                ensureDatabase(mysql);
                try (Connection ignored = DriverManager.getConnection(url, mysql.username(), mysql.password())) {
                    log.info("初始化向导 MySQL 建库并连接成功: {}:{}/{}",
                            mysql.host(), mysql.port(), mysql.database());
                } catch (SQLException retry) {
                    throw new SetupException("MySQL 连接失败: " + retry.getMessage());
                }
                return;
            }
            throw new SetupException("MySQL 连接失败: " + e.getMessage());
        }
    }

    public void testRedis(SetupRequest.RedisConfig redis) {
        String host = java.util.Objects.requireNonNull(redis.host());
        RedisStandaloneConfiguration standalone = new RedisStandaloneConfiguration(
                host, redis.port() == null ? 6379 : redis.port());
        if (redis.password() != null && !redis.password().isBlank()) {
            standalone.setPassword(RedisPassword.of(redis.password()));
        }
        standalone.setDatabase(redis.database() == null ? 0 : redis.database());
        LettuceConnectionFactory factory = new LettuceConnectionFactory(standalone);
        try {
            factory.afterPropertiesSet();
            try (RedisConnection connection = factory.getConnection()) {
                connection.ping();
            }
            log.info("初始化向导 Redis 连接成功: {}:{}", redis.host(), redis.port());
        } catch (Exception e) {
            throw new SetupException("Redis 连接失败: " + e.getMessage());
        } finally {
            factory.destroy();
        }
    }

    public void testEmail(SetupRequest.EmailConfig email) {
        if (email == null || !email.enabled()) {
            throw new SetupException("请先启用邮件告警");
        }
        List<String> recipients = email.to();
        if (recipients == null || recipients.isEmpty()) {
            throw new SetupException("请至少填写一个告警收件人");
        }
        try {
            JavaMailSenderImpl sender = mailSender(email);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(email.from());
            message.setTo(java.util.Objects.requireNonNull(recipients.toArray(String[]::new)));
            message.setSubject("[Chelios Game] 邮件告警配置测试");
            message.setText("这是一封测试邮件。收到此邮件说明后台告警邮件配置可用。");
            sender.send(message);
        } catch (Exception e) {
            throw new SetupException("测试邮件发送失败: " + e.getMessage());
        }
    }

    private void migrate(SetupRequest.MysqlConfig mysql) {
        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(jdbcUrl(mysql, true), mysql.username(), mysql.password())
                    .locations("classpath:db/migration")
                    .load();
            flyway.migrate();
        } catch (Exception e) {
            throw new SetupException("数据库初始化失败: " + e.getMessage());
        }
    }

    private boolean createAdminIfAbsent(SetupRequest.MysqlConfig mysql, SetupRequest.AdminAccount admin) {
        try (Connection connection = DriverManager.getConnection(
                jdbcUrl(mysql, true), mysql.username(), mysql.password())) {
            return insertAdmin(connection, admin);
        } catch (SQLException e) {
            throw new SetupException("创建管理员失败: " + e.getMessage());
        }
    }

    private boolean insertAdmin(Connection connection, SetupRequest.AdminAccount admin) throws SQLException {
        try (PreparedStatement count = connection.prepareStatement("select count(*) from t_admin_user");
             ResultSet rs = count.executeQuery()) {
            rs.next();
            if (rs.getLong(1) > 0) {
                return false;
            }
        }

        connection.setAutoCommit(false);
        try {
            long roleId = superAdminRoleId(connection);
            long userId;
            try (PreparedStatement insert = connection.prepareStatement(
                    "insert into t_admin_user(username, password_hash, real_name, status) values(?, ?, ?, 1)",
                    Statement.RETURN_GENERATED_KEYS)) {
                insert.setString(1, admin.username());
                insert.setString(2, passwordEncoder.encode(admin.password()));
                insert.setString(3, admin.realName() == null || admin.realName().isBlank()
                        ? "超级管理员" : admin.realName().trim());
                insert.executeUpdate();
                try (ResultSet keys = insert.getGeneratedKeys()) {
                    keys.next();
                    userId = keys.getLong(1);
                }
            }
            try (PreparedStatement mapping = connection.prepareStatement(
                    "insert into t_admin_user_role(admin_user_id, role_id) values(?, ?)")) {
                mapping.setLong(1, userId);
                mapping.setLong(2, roleId);
                mapping.executeUpdate();
            }
            connection.commit();
            return true;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private long superAdminRoleId(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "select id from t_admin_role where code = 'SUPER_ADMIN' limit 1");
             ResultSet rs = statement.executeQuery()) {
            if (!rs.next()) {
                throw new SQLException("缺少 SUPER_ADMIN 角色，请检查数据库种子数据");
            }
            return rs.getLong(1);
        }
    }

    private void ensureDatabase(SetupRequest.MysqlConfig mysql) {
        String database = mysql.database();
        if (database == null || !database.matches("[A-Za-z0-9_]{1,64}")) {
            throw new SetupException("数据库名只能包含字母、数字和下划线");
        }
        String serverUrl = "jdbc:mysql://" + mysql.host() + ":" + port(mysql.port()) + "/" + URL_PARAMS;
        try (Connection connection = DriverManager.getConnection(serverUrl, mysql.username(), mysql.password());
             Statement statement = connection.createStatement()) {
            statement.execute("create database if not exists `" + database
                    + "` default character set utf8mb4 collate utf8mb4_general_ci");
        } catch (SQLException e) {
            throw new SetupException("MySQL 建库失败: " + e.getMessage());
        }
    }

    private String jdbcUrl(SetupRequest.MysqlConfig mysql, boolean includeDatabase) {
        return "jdbc:mysql://" + mysql.host() + ":" + port(mysql.port()) + "/"
                + (includeDatabase ? mysql.database() : "") + URL_PARAMS;
    }

    private int port(Integer port) {
        return port == null ? 3306 : port;
    }

    private JavaMailSenderImpl mailSender(SetupRequest.EmailConfig email) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(email.host());
        sender.setPort(email.port() == null ? 465 : email.port());
        sender.setUsername(email.username());
        sender.setPassword(email.password());
        sender.setDefaultEncoding("UTF-8");
        Properties properties = new Properties();
        String encryption = email.encryption() == null ? "SSL" : email.encryption().toUpperCase();
        if ("SSL".equals(encryption)) {
            properties.put("mail.smtp.ssl.enable", "true");
        } else if ("STARTTLS".equals(encryption)) {
            properties.put("mail.smtp.starttls.enable", "true");
        }
        if (email.username() != null && !email.username().isBlank()) {
            properties.put("mail.smtp.auth", "true");
        }
        sender.setJavaMailProperties(properties);
        return sender;
    }

    private void validate(SetupRequest request) {
        if (request == null || request.admin() == null || request.mysql() == null || request.redis() == null) {
            throw new SetupException("管理员、MySQL、Redis 配置不能为空");
        }
        SetupRequest.AdminAccount admin = request.admin();
        if (admin.username() == null || !admin.username().matches("[A-Za-z0-9_]{4,32}")) {
            throw new SetupException("管理员用户名需为 4-32 位字母、数字或下划线");
        }
        if (admin.password() == null || admin.password().length() < 8 || admin.password().length() > 32) {
            throw new SetupException("管理员密码长度需为 8-32 位");
        }
        SetupRequest.MysqlConfig mysql = request.mysql();
        if (isBlank(mysql.host()) || isBlank(mysql.database())
                || isBlank(mysql.username())) {
            throw new SetupException("MySQL 地址、库名、用户名不能为空");
        }
        SetupRequest.RedisConfig redis = request.redis();
        if (isBlank(redis.host())) {
            throw new SetupException("Redis 地址不能为空");
        }
        SetupRequest.EmailConfig email = request.email();
        if (email != null && email.enabled()) {
            if (isBlank(email.host()) || isBlank(email.from())
                    || email.to() == null || email.to().isEmpty()) {
                throw new SetupException("启用邮件告警时，SMTP 地址、发件人和收件人不能为空");
            }
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record SetupResult(boolean restartRequired, boolean adminCreated, String message) {
    }
}
