package com.jcaa.usersmanagement.infrastructure.adapter.export;
import com.jcaa.usersmanagement.application.service.report.ReportResult;
import java.nio.file.*; import org.apache.poi.xssf.usermodel.XSSFWorkbook; import org.apache.poi.ss.usermodel.*;
public final class ExcelReportExporter implements ReportExporter {
 public String extension(){return "xlsx";}
 public Path export(ReportResult r, Path dir) throws Exception {
  Files.createDirectories(dir); Path p=dir.resolve("reporte_"+System.currentTimeMillis()+".xlsx");
  try(Workbook wb=new XSSFWorkbook()) { Sheet s=wb.createSheet("Resultados"); Row title=s.createRow(0); title.createCell(0).setCellValue(r.queryName());
   Row h=s.createRow(2); for(int c=0;c<r.columns().size();c++)h.createCell(c).setCellValue(r.columns().get(c));
   int n=3; for(var data:r.rows()){Row row=s.createRow(n++); for(int c=0;c<data.size();c++)row.createCell(c).setCellValue(data.get(c)==null?"":String.valueOf(data.get(c)));}
   for(int c=0;c<r.columns().size();c++)s.autoSizeColumn(c); try(var out=Files.newOutputStream(p)){wb.write(out);} }
  return p;
 }
}
