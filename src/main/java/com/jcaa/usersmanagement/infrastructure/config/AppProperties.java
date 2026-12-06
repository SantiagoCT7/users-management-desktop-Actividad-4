package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;

public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";

  /** Environment variable that points to an external configuration file (outside the repo). */
  public static final String CONFIG_PATH_VARIABLE = "USERS_MANAGEMENT_CONFIG";

  private static final String EXTERNAL_DIRECTORY = ".users-management";

  private final Properties properties;

  public AppProperties() {
    this(AppProperties.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE));
  }

  // The extra parameter avoids an ambiguous call with AppProperties(InputStream) when a test
  // passes null.
  private AppProperties(final Properties alreadyLoaded, final boolean merged) {
    this.properties = alreadyLoaded;
  }

  /**
   * Loads the configuration for a real execution. Precedence (last one wins):
   *
   * <ol>
   *   <li>{@code application.properties} in the classpath (placeholders only, safe to commit);
   *   <li>external file: the path in {@code USERS_MANAGEMENT_CONFIG}, or {@code
   *       ~/.users-management/application.properties} when that variable is not set;
   *   <li>environment variables: key in upper case with dots replaced by underscores ({@code
   *       db.host} becomes {@code DB_HOST}).
   * </ol>
   *
   * Secrets (database and SMTP passwords) therefore never need to be written in the repository.
   */
  public static AppProperties fromEnvironment() {
    return fromEnvironment(System.getenv(), Path.of(System.getProperty("user.home")));
  }

  // Package-private — test entry point: inject a fake environment and home directory.
  static AppProperties fromEnvironment(final Map<String, String> environment, final Path homeDir) {
    final Properties merged = new Properties();
    merged.putAll(new AppProperties().properties);

    final String configuredPath = environment.get(CONFIG_PATH_VARIABLE);
    final Path externalFile =
        configuredPath == null || configuredPath.isBlank()
            ? homeDir.resolve(EXTERNAL_DIRECTORY).resolve(PROPERTIES_FILE)
            : Path.of(configuredPath);
    if (Files.isRegularFile(externalFile)) {
      try (InputStream stream = Files.newInputStream(externalFile)) {
        merged.load(stream);
      } catch (final IOException exception) {
        throw ConfigurationException.becauseLoadFailed(exception);
      }
    }

    final Set<String> keys = new HashSet<>(merged.stringPropertyNames());
    for (final String key : keys) {
      final String value = environment.get(toEnvironmentName(key));
      if (value != null && !value.isBlank()) {
        merged.setProperty(key, value);
      }
    }
    return new AppProperties(merged, true);
  }

  private static String toEnvironmentName(final String key) {
    return key.toUpperCase().replace('.', '_').replace('-', '_');
  }

  // Package-private — test entry point: inject null to simulate file-not-found,
  // a failing stream to simulate IOException, or a valid stream for the happy path.
  AppProperties(final InputStream stream) {
    this.properties = doLoad(stream);
  }

  private static Properties doLoad(final InputStream stream) {
    Objects.requireNonNull(stream, "File not found in classpath: " + PROPERTIES_FILE);
    final Properties props = new Properties();
    try (stream) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    return props;
  }

  public String get(final String key) {
    final String value = properties.getProperty(key);
    Objects.requireNonNull(value, "Property not found in " + PROPERTIES_FILE + ": " + key);
    return value;
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }

  /** Returns the value only when it exists and is not blank. */
  public Optional<String> find(final String key) {
    final String value = properties.getProperty(key);
    return value == null || value.isBlank() ? Optional.empty() : Optional.of(value.trim());
  }

  public String getOrDefault(final String key, final String defaultValue) {
    return find(key).orElse(defaultValue);
  }
}
