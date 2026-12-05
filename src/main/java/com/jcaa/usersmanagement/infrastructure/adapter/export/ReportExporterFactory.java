package com.jcaa.usersmanagement.infrastructure.adapter.export;
public final class ReportExporterFactory {
 private ReportExporterFactory(){}
 public static ReportExporter forFormat(ExportFormat f){return switch(f){case JSON->new JsonReportExporter();case EXCEL->new ExcelReportExporter();case PDF->new PdfReportExporter();};}
}
