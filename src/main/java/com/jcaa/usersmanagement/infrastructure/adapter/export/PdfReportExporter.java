package com.jcaa.usersmanagement.infrastructure.adapter.export;
import com.jcaa.usersmanagement.application.service.report.ReportResult;
import java.nio.file.*; import org.apache.pdfbox.pdmodel.*; import org.apache.pdfbox.pdmodel.font.PDType1Font; import org.apache.pdfbox.pdmodel.font.Standard14Fonts; import org.apache.pdfbox.pdmodel.common.PDRectangle; import org.apache.pdfbox.pdmodel.PDPageContentStream;
public final class PdfReportExporter implements ReportExporter {
 public String extension(){return "pdf";}
 public Path export(ReportResult r, Path dir) throws Exception {
  Files.createDirectories(dir); Path p=dir.resolve("reporte_"+System.currentTimeMillis()+".pdf");
  try(PDDocument doc=new PDDocument()){PDPage page=new PDPage(PDRectangle.A4);doc.addPage(page);try(PDPageContentStream cs=new PDPageContentStream(doc,page)){
   cs.beginText();cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),14);cs.newLineAtOffset(40,800);cs.showText(safe(r.queryName()));cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA),8);cs.newLineAtOffset(0,-18);cs.showText("Generado: "+r.generatedAt()+" | Registros: "+r.recordCount());cs.newLineAtOffset(0,-20);
   StringBuilder header=new StringBuilder();for(String c:r.columns())header.append(c).append(" | ");cs.showText(safe(header.toString()));cs.newLineAtOffset(0,-14);
   int lines=0;for(var row:r.rows()){StringBuilder line=new StringBuilder();for(Object v:row)line.append(v==null?"":v).append(" | ");cs.showText(safe(line.toString()));cs.newLineAtOffset(0,-12);if(++lines>=48)break;}
   cs.endText();}doc.save(p);}return p;
 }
 private String safe(String s){String v=s.replaceAll("[^\\x20-\\x7E]","?");return v.length()>180?v.substring(0,180):v;}
}
