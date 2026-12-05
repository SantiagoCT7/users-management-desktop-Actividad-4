package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;
import com.jcaa.usersmanagement.application.service.GenerateLaboratoryReportService;
import com.jcaa.usersmanagement.application.service.report.ReportResult;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.infrastructure.adapter.export.*;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import java.nio.file.Path; import java.time.format.DateTimeFormatter;
public final class LaboratoryReportsHandler implements OperationHandler {
 private final GenerateLaboratoryReportService service; private final EmailSenderPort email; private final ConsoleIO console;
 public LaboratoryReportsHandler(GenerateLaboratoryReportService s,EmailSenderPort e,ConsoleIO c){service=s;email=e;console=c;}
 @Override public void handle(){
  console.println("
Consultas del laboratorio: 1) Ensayos por lote 2) Medidas por ensayo 3) Resumen por tipo 4) Ensayos no satisfactorios 5) Certificados por lote");
  int q=console.readInt("Consulta [1-5]: "); String filter=(q==3)?"":console.readRequired(q==2?"Código del ensayo: ":"Código del lote: ");
  ReportResult report=service.execute(q,filter); console.println("Registros encontrados: "+report.recordCount());
  for(int i=0;i<report.columns().size();i++)console.printf("%s%s",report.columns().get(i),i+1==report.columns().size()?"%n":" | ");
  for(var row:report.rows())console.println("  "+row);
  String format=console.readRequired("Formato (JSON/EXCEL/PDF): ").toUpperCase();
  ExportFormat f=ExportFormat.valueOf(format); Path file;
  try{file=ReportExporterFactory.forFormat(f).export(report,Path.of("reportes"));console.println("Reporte exportado: "+file.toAbsolutePath());}
  catch(Exception ex){console.println("Falló la exportación: "+ex.getMessage());return;}
  String recipient=console.readOptional("Correo para notificar (Enter para omitir): ");
  if(!recipient.isBlank())try{String body="<p>Se generó un reporte.</p><ul><li>Consulta: "+report.queryName()+"</li><li>Fecha: "+report.generatedAt()+"</li><li>Formato: "+f+"</li><li>Registros: "+report.recordCount()+"</li></ul>";
    email.send(new EmailDestinationModel(recipient,"Usuario de prueba","Reporte de laboratorio generado",body));console.println("Notificación enviada correctamente.");
   }catch(RuntimeException ex){console.println("El archivo se conservó en "+file.toAbsolutePath()+" pero falló el correo: "+ex.getMessage());}
 }
}
