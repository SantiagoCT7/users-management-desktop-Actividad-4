package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for AppProperties.fromEnvironment(): the committed classpath file only holds placeholders,
 * and real credentials come from an external file or from environment variables.
 */
@DisplayName("AppProperties - external configuration")
class AppPropertiesExternalConfigTest {

  private static Path newHome() throws IOException {
    return Files.createTempDirectory("app-properties-home");
  }

  @Test
  @DisplayName("without external file or variables it returns the classpath values")
  void shouldReturnClasspathValuesByDefault() throws IOException {
    final AppProperties properties = AppProperties.fromEnvironment(Map.of(), newHome());

    assertEquals("localhost", properties.get("db.host"));
  }

  @Test
  @DisplayName("the default external file ~/.users-management/application.properties overrides it")
  void shouldReadDefaultExternalFile() throws IOException {
    final Path home = newHome();
    final Path dir = Files.createDirectories(home.resolve(".users-management"));
    Files.writeString(dir.resolve("application.properties"), "db.host=remote.example.com\n");

    final AppProperties properties = AppProperties.fromEnvironment(Map.of(), home);

    assertEquals("remote.example.com", properties.get("db.host"));
    assertEquals("3306", properties.get("db.port"), "keys not in the external file stay as they were");
  }

  @Test
  @DisplayName("USERS_MANAGEMENT_CONFIG points to a custom external file")
  void shouldReadFileFromConfigVariable() throws IOException {
    final Path file = Files.createTempFile("custom-config", ".properties");
    Files.writeString(file, "db.name=custom_db\n");

    final AppProperties properties =
        AppProperties.fromEnvironment(
            Map.of(AppProperties.CONFIG_PATH_VARIABLE, file.toString()), newHome());

    assertEquals("custom_db", properties.get("db.name"));
  }

  @Test
  @DisplayName("environment variables win over the external file")
  void shouldLetEnvironmentVariablesWin() throws IOException {
    final Path home = newHome();
    final Path dir = Files.createDirectories(home.resolve(".users-management"));
    Files.writeString(dir.resolve("application.properties"), "db.password=from-file\n");

    final AppProperties properties =
        AppProperties.fromEnvironment(Map.of("DB_PASSWORD", "from-env"), home);

    assertEquals("from-env", properties.get("db.password"));
  }

  @Test
  @DisplayName("find() and getOrDefault() handle missing and blank values")
  void shouldHandleOptionalKeys() throws IOException {
    final AppProperties properties = AppProperties.fromEnvironment(Map.of(), newHome());

    assertTrue(properties.find("report.notification.to").isEmpty());
    assertEquals("exports", properties.getOrDefault("report.output.dir", "exports"));
  }
}
