package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mockStatic;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.SampleController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import java.sql.DriverManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * Tests for DependencyContainer.
 *
 * <p>Covers: full wiring exposes non-null controllers, the same controller instance is returned on
 * every call (immutable composition graph), and the composition root does not open any database
 * connection while it is being built. The connection is lazy so the console can start even when
 * the remote database is down; the failure is reported only by the operations that need it.
 * DriverManager is mocked statically so no real database is required.
 */
@DisplayName("DependencyContainer")
class DependencyContainerTest {

  @Test
  @DisplayName("constructor wires all dependencies and exposes non-null controllers")
  void shouldWireAllDependenciesAndExposeNonNullControllers() {
    try (final MockedStatic<DriverManager> ignored = mockStatic(DriverManager.class)) {
      final DependencyContainer container = new DependencyContainer();

      final UserController userController = container.userController();
      final SampleController sampleController = container.sampleController();
      final ReportController reportController = container.reportController();

      assertNotNull(userController, "userController() must be wired by the container");
      assertNotNull(sampleController, "sampleController() must be wired by the container");
      assertNotNull(reportController, "reportController() must be wired by the container");
    }
  }

  @Test
  @DisplayName("controllers return the same instance on every call")
  void shouldReturnTheSameInstancesOnEveryCall() {
    try (final MockedStatic<DriverManager> ignored = mockStatic(DriverManager.class)) {
      final DependencyContainer container = new DependencyContainer();

      assertSame(container.userController(), container.userController());
      assertSame(container.reportController(), container.reportController());
    }
  }

  @Test
  @DisplayName("constructor does not open a database connection (lazy connection)")
  void shouldNotOpenDatabaseConnectionWhileWiring() {
    try (final MockedStatic<DriverManager> mockedDriverManager = mockStatic(DriverManager.class)) {
      assertDoesNotThrow(
          DependencyContainer::new,
          "the console must start even if the remote database is down; failures surface on use");

      mockedDriverManager.verifyNoInteractions();
    }
  }
}
