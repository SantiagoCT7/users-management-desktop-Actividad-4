package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateSampleUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteSampleUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllSamplesUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetSampleByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportUseCase;
import com.jcaa.usersmanagement.application.port.in.RunLabReportUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateSampleUseCase;
import com.jcaa.usersmanagement.application.port.out.LabReportQueryPort;
import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.service.CreateSampleService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteSampleService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.GetAllSamplesService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetSampleByIdService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.RunLabReportService;
import com.jcaa.usersmanagement.application.service.UpdateSampleService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.LazyConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.LabReportQueryJdbcAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.SampleRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.SampleController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;
import jakarta.validation.Validator;

public final class DependencyContainer {

  private static final String DB_HOST = "db.host";
  private static final String DB_PORT = "db.port";
  private static final String DB_NAME = "db.name";
  private static final String DB_USER = "db.username";
  private static final String DB_PASSWORD = "db.password";
  private static final String DB_SSL_MODE = "db.ssl.mode";

  private static final String REPORT_OUTPUT_DIR = "report.output.dir";
  private static final String REPORT_RECIPIENT_EMAIL = "report.notification.to";
  private static final String REPORT_RECIPIENT_NAME = "report.notification.name";

  private static final String SMTP_HOST = "smtp.host";
  private static final String SMTP_PORT = "smtp.port";
  private static final String SMTP_USER = "smtp.username";
  private static final String SMTP_PASSWORD = "smtp.password";
  private static final String SMTP_FROM = "smtp.from.address";
  private static final String SMTP_FROM_NAME = "smtp.from.name";

  private final UserController userController;
  private final SampleController sampleController;
  private final ReportController reportController;

  public DependencyContainer() {
    // classpath placeholders + external file (outside the repo) + environment variables
    final AppProperties properties = AppProperties.fromEnvironment();

    final DatabaseConfig databaseConfig = buildDatabaseConfig(properties);
    // Lazy connection: the console starts even if the remote database is down
    final Connection connection = LazyConnectionFactory.create(databaseConfig);
    final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);
    final SampleRepositoryMySQL sampleRepository = new SampleRepositoryMySQL(connection);

    final JavaMailEmailSenderAdapter emailSender =
        new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

    // Construir Validator para las validaciones en la capa de aplicación
    final Validator validator = ValidatorProvider.buildValidator();

    final CreateUserUseCase createUserUseCase =
        new CreateUserService(userRepository, userRepository, emailNotification, validator);
    final UpdateUserUseCase updateUserUseCase =
        new UpdateUserService(userRepository, userRepository, userRepository, emailNotification, validator);
    final DeleteUserUseCase deleteUserUseCase =
        new DeleteUserService(userRepository, userRepository, validator);
    final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(userRepository, validator);
    final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);
    final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

    this.userController =
        new UserController(
            createUserUseCase,
            updateUserUseCase,
            deleteUserUseCase,
            getUserByIdUseCase,
            getAllUsersUseCase,
            loginUseCase);

    final CreateSampleUseCase createSampleUseCase =
        new CreateSampleService(sampleRepository, sampleRepository, validator);
    final UpdateSampleUseCase updateSampleUseCase =
        new UpdateSampleService(sampleRepository, sampleRepository, validator);
    final DeleteSampleUseCase deleteSampleUseCase =
        new DeleteSampleService(sampleRepository, sampleRepository, validator);
    final GetSampleByIdUseCase getSampleByIdUseCase =
        new GetSampleByIdService(sampleRepository, validator);
    final GetAllSamplesUseCase getAllSamplesUseCase = new GetAllSamplesService(sampleRepository);

    this.sampleController =
        new SampleController(
            createSampleUseCase,
            updateSampleUseCase,
            deleteSampleUseCase,
            getSampleByIdUseCase,
            getAllSamplesUseCase);

    // Activity 4: CEA queries (JDBC), exporters (Strategy) and e-mail notification
    final LabReportQueryPort labReportQueryPort = new LabReportQueryJdbcAdapter(databaseConfig);
    final List<ReportExporter> exporters =
        List.of(new JsonReportExporter(), new ExcelReportExporter(), new PdfReportExporter());
    final RunLabReportUseCase runLabReportUseCase = new RunLabReportService(labReportQueryPort);
    final ExportReportUseCase exportReportUseCase =
        new ExportReportService(exporters, Path.of(properties.getOrDefault(REPORT_OUTPUT_DIR, "exports")));
    final NotifyReportUseCase notifyReportUseCase = new ReportNotificationService(emailSender);

    this.reportController =
        new ReportController(
            runLabReportUseCase,
            exportReportUseCase,
            notifyReportUseCase,
            properties.getOrDefault(REPORT_RECIPIENT_EMAIL, ""),
            properties.getOrDefault(REPORT_RECIPIENT_NAME, "Laboratory test account"));
  }

  public SampleController sampleController() {
    return sampleController;
  }

  public ReportController reportController() {
    return reportController;
  }

  public UserController userController() {
    return userController;
  }

  private static DatabaseConfig buildDatabaseConfig(final AppProperties properties) {
    return new DatabaseConfig(
        properties.get(DB_HOST),
        properties.getInt(DB_PORT),
        properties.get(DB_NAME),
        properties.get(DB_USER),
        properties.get(DB_PASSWORD),
        properties.getOrDefault(DB_SSL_MODE, "DISABLED"));
  }

  private static SmtpConfig buildSmtpConfig(final AppProperties properties) {
    return new SmtpConfig(
        properties.get(SMTP_HOST),
        properties.getInt(SMTP_PORT),
        properties.get(SMTP_USER),
        properties.get(SMTP_PASSWORD),
        properties.get(SMTP_FROM),
        properties.get(SMTP_FROM_NAME));
  }
}
