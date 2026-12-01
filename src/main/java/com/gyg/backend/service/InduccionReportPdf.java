package com.gyg.backend.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Component;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class InduccionReportPdf {
    private static final Color NAVY = new Color(4, 24, 54), ORANGE = new Color(198, 78, 0), PALE = new Color(239, 244, 248);
    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

    public byte[] general(InduccionReportService.ReportBundle bundle, InduccionReportService.ReportMetadata meta) {
        return render(bundle, meta, false);
    }

    public byte[] evidencias(InduccionReportService.ReportBundle bundle, InduccionReportService.ReportMetadata meta) {
        return render(bundle, meta, true);
    }

    private byte[] render(InduccionReportService.ReportBundle bundle, InduccionReportService.ReportMetadata meta, boolean photos) {
        try (var out = new ByteArrayOutputStream()) {
            var doc = new Document(PageSize.A4, 36, 36, 50, 46);
            var writer = PdfWriter.getInstance(doc, out);
            writer.setPageEvent(new AuditFooter(meta));
            doc.addTitle(photos ? "Informe de evidencias SST" : "Informe general de inducción SST");
            doc.addAuthor("G&G Construcciones S.A.S.");
            doc.addKeywords(meta.fingerprint());
            doc.open();
            heading(doc, photos ? "Informe de evidencias" : "Informe general", bundle, meta);
            summary(doc, bundle.jornada());
            if (photos) evidence(doc, bundle); else participants(doc, bundle);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el informe PDF.", e);
        }
    }

    private void heading(Document doc, String title, InduccionReportService.ReportBundle b, InduccionReportService.ReportMetadata meta) throws DocumentException {
        var band = new PdfPTable(1); band.setWidthPercentage(100); band.setSpacingAfter(12);
        var c = new PdfPCell(); c.setPadding(12); c.setBackgroundColor(NAVY);
        c.addElement(new Phrase("G&G  ·  " + title, font(19, Font.BOLD, Color.WHITE)));
        c.addElement(new Phrase("Seguridad y Salud en el Trabajo", font(9, Font.NORMAL, new Color(210,220,230)))); band.addCell(c); doc.add(band);
        var j = b.jornada();
        doc.add(new Paragraph(Objects.toString(j.get("titulo"), "Inducción SST"), font(16, Font.BOLD, NAVY)));
        doc.add(new Paragraph("Obra: " + j.get("obra") + "  ·  Versión: " + j.get("version"), font(10, Font.NORMAL, Color.DARK_GRAY)));
        doc.add(new Paragraph("Jornada: " + date(j.get("creada_en")) + "  ·  Cierre: " + date(j.get("cerrada_en")), font(9, Font.NORMAL, Color.DARK_GRAY)));
        var audit = new Paragraph("Código: " + meta.code() + "  ·  Generado: " + date(meta.generatedAt()) + "  ·  Por: " + meta.generatedBy(), font(8, Font.NORMAL, Color.GRAY));
        audit.setSpacingAfter(12); doc.add(audit);
    }

    private void summary(Document doc, Map<String,Object> j) throws DocumentException {
        var t = new PdfPTable(4); t.setWidthPercentage(100); t.setSpacingAfter(16);
        metric(t,"Asignados",j.get("total")); metric(t,"Entregaron",j.get("entregaron")+" · "+j.get("porcentaje_entrega")+"%");
        metric(t,"Validados",j.get("validadas")+" · "+j.get("porcentaje_completado")+"%"); metric(t,"Pendientes",j.get("pendientes")); doc.add(t);
    }

    private void participants(Document doc, InduccionReportService.ReportBundle b) throws DocumentException {
        section(doc,"Resultado por trabajador");
        var t = new PdfPTable(new float[]{.4f,2.2f,1.2f,.7f,.7f,1.2f}); t.setWidthPercentage(100);
        headers(t,"#","Trabajador","Estado","Entregó","Aciertos","Revisión");
        for (var w : b.trabajadores()) {
            body(t,w.get("numero")); body(t,w.get("nombre")); body(t,status(w.get("estado_historico")));
            body(t,Boolean.TRUE.equals(w.get("entrego"))?"Sí":"No"); body(t,w.get("aciertos")+"/"+w.get("total_preguntas")); body(t,date(w.get("revisada_en")));
            if(w.get("observacion")!=null){ var c=cell("Observación: "+w.get("observacion"),new Color(255,247,235),Color.DARK_GRAY); c.setColspan(6); t.addCell(c); }
        }
        doc.add(t); section(doc,"Trazabilidad del cuestionario");
        var answers = new PdfPTable(new float[]{1.8f,.7f,.7f,.8f,1.3f}); answers.setWidthPercentage(100); headers(answers,"Trabajador","Pregunta","Opción","Correcta","Fecha");
        Map<Object,String> names=new HashMap<>(); b.trabajadores().forEach(w->names.put(w.get("id"),Objects.toString(w.get("nombre"),"—")));
        for(var a:b.respuestas()){body(answers,names.get(a.get("trabajador_id")));body(answers,num(a.get("pregunta"))+1);body(answers,num(a.get("opcion"))+1);body(answers,Boolean.TRUE.equals(a.get("correcta"))?"Sí":"No");body(answers,date(a.get("intentada_en")));}
        doc.add(answers);
    }

    private void evidence(Document doc, InduccionReportService.ReportBundle b) throws Exception {
        section(doc,"Evidencias fotográficas privadas");
        if(b.evidencias().isEmpty()){doc.add(new Paragraph("No hay evidencias fotográficas registradas."));return;}
        int i=0;
        for(var e:b.evidencias()){
            if(i++>0)doc.newPage(); doc.add(new Paragraph(e.numero()+". "+e.nombre(),font(16,Font.BOLD,NAVY)));
            doc.add(new Paragraph("Enviada: "+date(e.enviadaEn())+"  ·  Revisada: "+date(e.revisadaEn())+"  ·  Decisión: "+status(e.decision()),font(9,Font.NORMAL,Color.DARK_GRAY)));
            if(e.observacion()!=null)doc.add(new Paragraph("Observación: "+e.observacion(),font(10,Font.NORMAL,ORANGE)));
            var image=Image.getInstance(e.foto()); image.scaleToFit(500,545); image.setAlignment(Element.ALIGN_CENTER); image.setSpacingBefore(14); doc.add(image);
            doc.add(new Paragraph("SHA-256 de fotografía: "+InduccionReportService.sha256(e.foto()),font(7,Font.NORMAL,Color.GRAY)));
        }
    }

    private void section(Document d,String s)throws DocumentException{var p=new Paragraph(s,font(13,Font.BOLD,NAVY));p.setSpacingBefore(7);p.setSpacingAfter(7);d.add(p);}
    private void metric(PdfPTable t,String l,Object v){var c=new PdfPCell();c.setPadding(8);c.setBackgroundColor(PALE);c.setBorderColor(Color.WHITE);c.addElement(new Phrase(l.toUpperCase(),font(7,Font.BOLD,Color.GRAY)));c.addElement(new Phrase(Objects.toString(v,"0"),font(14,Font.BOLD,ORANGE)));t.addCell(c);}
    private void headers(PdfPTable t,String... labels){for(var l:labels)t.addCell(cell(l,NAVY,Color.WHITE));}
    private void body(PdfPTable t,Object v){t.addCell(cell(Objects.toString(v,"—"),Color.WHITE,NAVY));}
    private PdfPCell cell(String s,Color bg,Color fg){var c=new PdfPCell(new Phrase(s,font(7,Font.NORMAL,fg)));c.setPadding(5);c.setBackgroundColor(bg);c.setBorderColor(new Color(215,222,229));return c;}
    private Font font(float n,int style,Color c){return FontFactory.getFont(FontFactory.HELVETICA,n,style,c);}
    private static long num(Object v){return v instanceof Number n?n.longValue():0;}
    private static String status(Object v){if(v==null)return "Sin revisión";return switch(v.toString()){case"NO_REALIZO"->"No realizó";case"POR_REVISAR"->"Por revisar";case"VALIDADA","VALIDAR"->"Validada";case"CORRECCION","DEVOLVER"->"Requiere corrección";case"PENDIENTE"->"Pendiente";default->v.toString();};}
    private static String date(Object v){if(v==null)return"—";var f=DateTimeFormatter.ofPattern("dd/MM/yyyy h:mm a",new Locale("es","CO"));if(v instanceof OffsetDateTime d)return d.atZoneSameInstant(BOGOTA).format(f);if(v instanceof java.sql.Timestamp d)return d.toInstant().atZone(BOGOTA).format(f);if(v instanceof LocalDateTime d)return d.atZone(BOGOTA).format(f);return v.toString();}

    private final class AuditFooter extends PdfPageEventHelper { private final InduccionReportService.ReportMetadata m; AuditFooter(InduccionReportService.ReportMetadata m){this.m=m;}
        public void onEndPage(PdfWriter w,Document d){var cb=w.getDirectContent();var f=font(6.5f,Font.NORMAL,Color.GRAY);ColumnText.showTextAligned(cb,Element.ALIGN_LEFT,new Phrase("G&G · Código "+m.code(),f),d.left(),24,0);ColumnText.showTextAligned(cb,Element.ALIGN_RIGHT,new Phrase("Página "+w.getPageNumber()+" · Huella "+m.fingerprint().substring(0,16)+"…",f),d.right(),24,0);}}
}
