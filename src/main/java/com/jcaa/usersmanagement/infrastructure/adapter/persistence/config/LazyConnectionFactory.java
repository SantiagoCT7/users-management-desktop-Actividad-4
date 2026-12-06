package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

/**
 * Builds a {@link Connection} that is opened on first use and re-opened when the remote server has
 * closed it (idle timeouts are common in cloud databases).
 *
 * <p>This keeps the console usable when the remote database is down at start-up: the menu is shown
 * and only the operations that need the database report the failure.
 */
public final class LazyConnectionFactory {

  private static final int VALIDATION_TIMEOUT_SECONDS = 2;

  private LazyConnectionFactory() {}

  public static Connection create(final DatabaseConfig config) {
    return create(() -> DatabaseConnectionFactory.createConnection(config));
  }

  static Connection create(final Supplier<Connection> opener) {
    return (Connection)
        Proxy.newProxyInstance(
            Connection.class.getClassLoader(),
            new Class<?>[] {Connection.class},
            new LazyConnectionHandler(opener));
  }

  private static final class LazyConnectionHandler implements InvocationHandler {

    private final Supplier<Connection> opener;
    private Connection delegate;

    private LazyConnectionHandler(final Supplier<Connection> opener) {
      this.opener = opener;
    }

    @Override
    public synchronized Object invoke(final Object proxy, final Method method, final Object[] args)
        throws Throwable {
      switch (method.getName()) {
        case "close":
          closeDelegate();
          return null;
        case "isClosed":
          return Boolean.FALSE; // a lazy connection is always usable: it re-opens on demand
        case "hashCode":
          return System.identityHashCode(proxy);
        case "equals":
          return proxy == args[0];
        case "toString":
          return "LazyConnection";
        default:
          break;
      }
      try {
        return method.invoke(openIfNeeded(), args);
      } catch (final InvocationTargetException exception) {
        throw exception.getCause();
      }
    }

    private Connection openIfNeeded() {
      if (delegate == null || !isUsable(delegate)) {
        closeDelegate();
        delegate = opener.get();
      }
      return delegate;
    }

    private static boolean isUsable(final Connection connection) {
      try {
        return !connection.isClosed() && connection.isValid(VALIDATION_TIMEOUT_SECONDS);
      } catch (final SQLException exception) {
        return false;
      }
    }

    private void closeDelegate() {
      if (delegate != null) {
        try {
          delegate.close();
        } catch (final SQLException ignored) {
          // the connection was already broken; nothing else to release
        }
        delegate = null;
      }
    }
  }
}
