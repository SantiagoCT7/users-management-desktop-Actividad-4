package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

/**
 * Connection settings of the relational database (local MySQL or a remote MySQL-compatible
 * service such as Aiven or TiDB Cloud).
 *
 * @param sslMode MySQL Connector/J {@code sslMode}: DISABLED (local), REQUIRED (Aiven, TiDB Cloud),
 *     VERIFY_CA or VERIFY_IDENTITY
 */
public record DatabaseConfig(
    String host,
    int port,
    String databaseName,
    String username,
    String password,
    String sslMode) {

  private static final String DEFAULT_SSL_MODE = "DISABLED";
  private static final int CONNECT_TIMEOUT_MILLIS = 10_000;
  private static final int SOCKET_TIMEOUT_MILLIS = 30_000;
  private static final String URL_TEMPLATE =
      "jdbc:mysql://%s:%d/%s?sslMode=%s&serverTimezone=UTC&allowPublicKeyRetrieval=true"
          + "&connectTimeout=%d&socketTimeout=%d";

  public DatabaseConfig {
    sslMode = sslMode == null || sslMode.isBlank() ? DEFAULT_SSL_MODE : sslMode.trim();
  }

  /** Local connection without TLS (same behaviour as before Activity 4). */
  public DatabaseConfig(
      final String host,
      final int port,
      final String databaseName,
      final String username,
      final String password) {
    this(host, port, databaseName, username, password, DEFAULT_SSL_MODE);
  }

  public String buildJdbcUrl() {
    return String.format(
        URL_TEMPLATE,
        host,
        port,
        databaseName,
        sslMode,
        CONNECT_TIMEOUT_MILLIS,
        SOCKET_TIMEOUT_MILLIS);
  }

  /** The generated toString never prints the password. */
  @Override
  public String toString() {
    return "DatabaseConfig[host=" + host + ", port=" + port + ", databaseName=" + databaseName
        + ", username=" + username + ", password=****, sslMode=" + sslMode + "]";
  }
}
