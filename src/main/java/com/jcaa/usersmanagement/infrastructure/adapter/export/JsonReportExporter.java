package com.jcaa.usersmanagement.infrastructure.adapter.export;
import com.jcaa.usersmanagement.application.service.report.ReportResult;
import java.nio.file.*; import java.nio.charset.StandardCharsets; import java.util.*;
public final class JsonReportExporter implements ReportExporter {
 public String extension(){return "json";}
 public Path export(ReportResult r, Path dir) throws Exception {
  Files.createDirectories(dir); StringBuilder b=new StringBuilder("{\n  \"consulta\":\"").append(esc(r.queryName())).append("\",\n  \"generado\":\"").append(r.generatedAt()).append("\",\n  \"registros\":[\n");
  for(int i=0;i<r.rows().size();i++){ b.append("    {"); List<Object> row=r.rows().get(i); for(int j=0;j<r.columns().size();j++){ if(j>0)b.append(','); Object v=row.get(j); b.append("\"").append(esc(r.columns().get(j))).append("\":").append(jsonValue(v)); } b.append("}").append(i+1<r.rows().size()?",":"").append('\n'); }
  b.append("  ]\n}\n"); Path p=dir.resolve("reporte_"+System.currentTimeMillis()+".json"); Files.writeString(p,b,StandardCharsets.UTF_8); return p;
 }
 private String jsonValue(Object value){
  if(value==null)return "null";
  if(value instanceof Number || value instanceof Boolean)return value.toString();
  return "\""+esc(value.toString())+"\"";
 }
 private String esc(String s){return s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r");}
}
