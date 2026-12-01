package com.gyg.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gyg.backend.exception.ResourceNotFoundException;
import com.gyg.backend.model.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class InduccionReportService {
    private final JdbcTemplate db;
    private final ObjectMapper json;
    private final PanelObrasService panel;
    private final InduccionReportPdf pdf;

    public InduccionReportService(JdbcTemplate db, ObjectMapper json, PanelObrasService panel,
            InduccionReportPdf pdf) {
        this.db = db;
        this.json = json;
        this.panel = panel;
        this.pdf = pdf;
    }

    public Map<String, Object> historico(long obra, Usuario actor) {
        panel.verificarAcceso(obra, actor);
        List<Map<String, Object>> jornadas = rows("""
                SELECT a.id, m.titulo, a.version, a.creada_en, a.cerrada_en,
                    COUNT(t.id) AS total,
                    SUM(CASE WHEN EXISTS (SELECT 1 FROM apoyo.sst_entrega e WHERE e.trabajador_id = t.id)
                        THEN 1 ELSE 0 END) AS entregaron,
                    SUM(CASE WHEN t.estado = 'VALIDADA' THEN 1 ELSE 0 END) AS validadas,
                    SUM(CASE WHEN t.estado = 'POR_REVISAR' THEN 1 ELSE 0 END) AS por_revisar,
                    SUM(CASE WHEN t.estado = 'CORRECCION' THEN 1 ELSE 0 END) AS correccion,
                    SUM(CASE WHEN t.estado = 'PENDIENTE' THEN 1 ELSE 0 END) AS pendientes
                FROM apoyo.sst_asignacion a
                JOIN apoyo.sst_material m ON m.id = a.material_id
                LEFT JOIN apoyo.sst_trabajador t ON t.asignacion_id = a.id
                WHERE a.obra_id = ?
                GROUP BY a.id, m.titulo, a.version, a.creada_en, a.cerrada_en
                ORDER BY a.creada_en DESC
                """, obra);
        jornadas.forEach(this::percentages);
        long total = jornadas.stream().mapToLong(row -> number(row.get("total"))).sum();
        long delivered = jornadas.stream().mapToLong(row -> number(row.get("entregaron"))).sum();
        long validated = jornadas.stream().mapToLong(row -> number(row.get("validadas"))).sum();
        long closed = jornadas.stream().filter(row -> row.get("cerrada_en") != null).count();
        return Map.of(
                "resumen", Map.of(
                        "jornadas", jornadas.size(),
                        "cerradas", closed,
                        "trabajadores", total,
                        "entregaron", delivered,
                        "validadas", validated,
                        "porcentaje_entrega", percent(delivered, total),
                        "porcentaje_completado", percent(validated, total)),
                "jornadas", jornadas);
    }

    public Map<String, Object> jornada(long obra, UUID assignment, Usuario actor) throws IOException {
        ReportBundle bundle = bundle(obra, assignment, actor, false);
        var result = new LinkedHashMap<String, Object>();
        result.put("jornada", bundle.jornada());
        result.put("trabajadores", bundle.trabajadores());
        result.put("material", Map.of("secciones", bundle.contenido().secciones(), "preguntas", bundle.contenido().preguntas()));
        result.put("respuestas", bundle.respuestas());
        result.put("informes", rows("""
                SELECT id, tipo, generado_en, generado_nombre, huella
                FROM apoyo.sst_informe_auditoria WHERE asignacion_id = ? ORDER BY generado_en DESC
                """, assignment));
        return result;
    }

    @Transactional
    public PdfResult pdf(long obra, UUID assignment, Usuario actor, String requestedType) throws IOException {
        String type = switch (requestedType.toLowerCase(Locale.ROOT)) {
            case "general" -> "GENERAL";
            case "evidencias" -> "EVIDENCIAS";
            default -> throw new IllegalArgumentException("El tipo de informe debe ser general o evidencias.");
        };
        boolean evidence = "EVIDENCIAS".equals(type);
        ReportBundle bundle = bundle(obra, assignment, actor, evidence);
        UUID code = UUID.randomUUID();
        OffsetDateTime generated = OffsetDateTime.now();
        String generatedBy = displayName(actor);
        String fingerprint = fingerprint(bundle, type, code, generated, generatedBy);
        ReportMetadata metadata = new ReportMetadata(code, generated, generatedBy, fingerprint, type);
        byte[] bytes = evidence ? pdf.evidencias(bundle, metadata) : pdf.general(bundle, metadata);
        db.update("""
                INSERT INTO apoyo.sst_informe_auditoria
                    (id, asignacion_id, tipo, generado_en, generado_uid, generado_nombre, huella)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, code, assignment, type, generated, actor.getSupabaseUid(), generatedBy, fingerprint);
        String filename = "induccion-" + requestedType.toLowerCase(Locale.ROOT) + "-" + code + ".pdf";
        return new PdfResult(bytes, code, fingerprint, filename);
    }

    private ReportBundle bundle(long obra, UUID assignment, Usuario actor, boolean includePhotos) throws IOException {
        panel.verificarAcceso(obra, actor);
        Map<String, Object> jornada = find("""
                SELECT a.id, a.obra_id, o.nombre_obra AS obra, m.titulo, a.version, a.creada_en, a.cerrada_en,
                    v.contenido
                FROM apoyo.sst_asignacion a
                JOIN apoyo.obras_ingenieros o ON o.id = a.obra_id
                JOIN apoyo.sst_material m ON m.id = a.material_id
                JOIN apoyo.sst_version v ON v.material_id = a.material_id AND v.version = a.version
                WHERE a.id = ? AND a.obra_id = ?
                """, assignment, obra);
        var content = json.readValue((String) jornada.remove("contenido"), InduccionService.Contenido.class);
        List<Map<String, Object>> workers = rows("""
                SELECT t.id, t.nombre, t.numero, t.estado,
                    (SELECT MAX(e.enviada_en) FROM apoyo.sst_entrega e WHERE e.trabajador_id = t.id) AS enviada_en,
                    (SELECT MAX(e.revisada_en) FROM apoyo.sst_entrega e WHERE e.trabajador_id = t.id) AS revisada_en,
                    (SELECT e.observacion FROM apoyo.sst_entrega e WHERE e.trabajador_id = t.id
                        ORDER BY e.enviada_en DESC LIMIT 1) AS observacion,
                    (SELECT e.revisor_uid FROM apoyo.sst_entrega e WHERE e.trabajador_id = t.id
                        ORDER BY e.enviada_en DESC LIMIT 1) AS revisor_uid,
                    (SELECT COUNT(*) FROM apoyo.sst_respuesta r WHERE r.trabajador_id = t.id AND r.correcta) AS aciertos,
                    (SELECT COUNT(*) FROM apoyo.sst_entrega e WHERE e.trabajador_id = t.id) AS entregas
                FROM apoyo.sst_trabajador t WHERE t.asignacion_id = ? ORDER BY t.numero
                """, assignment);
        boolean closed = jornada.get("cerrada_en") != null;
        for (Map<String, Object> worker : workers) {
            String status = (String) worker.get("estado");
            worker.put("estado_historico", closed && "PENDIENTE".equals(status) ? "NO_REALIZO" : status);
            worker.put("entrego", number(worker.get("entregas")) > 0);
            worker.put("total_preguntas", content.preguntas().size());
            Object uid = worker.get("revisor_uid");
            worker.put("revisor", uid == null ? null : reviewerName(uid.toString()));
        }
        long total = workers.size();
        long delivered = workers.stream().filter(w -> Boolean.TRUE.equals(w.get("entrego"))).count();
        long validated = workers.stream().filter(w -> "VALIDADA".equals(w.get("estado"))).count();
        long pending = workers.stream().filter(w -> "PENDIENTE".equals(w.get("estado"))).count();
        jornada.put("total", total);
        jornada.put("entregaron", delivered);
        jornada.put("validadas", validated);
        jornada.put("pendientes", pending);
        jornada.put("por_revisar", workers.stream().filter(w -> "POR_REVISAR".equals(w.get("estado"))).count());
        jornada.put("correccion", workers.stream().filter(w -> "CORRECCION".equals(w.get("estado"))).count());
        percentages(jornada);
        List<Map<String, Object>> answers = rows("""
                SELECT r.trabajador_id, r.pregunta, r.opcion, r.correcta, r.intentada_en
                FROM apoyo.sst_respuesta r JOIN apoyo.sst_trabajador t ON t.id = r.trabajador_id
                WHERE t.asignacion_id = ? ORDER BY t.numero, r.pregunta
                """, assignment);
        List<Evidence> evidences = includePhotos ? db.query("""
                SELECT e.id, e.trabajador_id, t.nombre, t.numero, e.enviada_en, e.revisada_en,
                    e.decision, e.observacion, e.foto
                FROM apoyo.sst_entrega e JOIN apoyo.sst_trabajador t ON t.id = e.trabajador_id
                WHERE t.asignacion_id = ? ORDER BY t.numero, e.enviada_en
                """, (rs, row) -> new Evidence(
                    rs.getObject("id", UUID.class), rs.getObject("trabajador_id", UUID.class),
                    rs.getString("nombre"), rs.getInt("numero"), rs.getObject("enviada_en"),
                    rs.getObject("revisada_en"), rs.getString("decision"), rs.getString("observacion"),
                    rs.getBytes("foto")), assignment) : List.of();
        return new ReportBundle(jornada, workers, content, answers, evidences);
    }

    private String reviewerName(String uid) {
        return rows("SELECT nombre, email FROM public.administradores_autorizados WHERE supabase_uid = ?", uid)
                .stream().findFirst().map(row -> {
                    String name = (String) row.get("nombre");
                    return name == null || name.isBlank() ? (String) row.get("email") : name;
                }).orElse(uid);
    }

    private String fingerprint(ReportBundle bundle, String type, UUID code, OffsetDateTime generated, String generatedBy) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(json.writeValueAsBytes(Map.of(
                    "jornada", bundle.jornada(), "trabajadores", bundle.trabajadores(),
                    "respuestas", bundle.respuestas(), "tipo", type, "codigo", code,
                    "generado", generated.toString(), "generador", generatedBy)));
            for (Evidence evidence : bundle.evidencias()) digest.update(sha256(evidence.foto()).getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException | IOException exception) {
            throw new IllegalStateException("No se pudo calcular la huella del informe.", exception);
        }
    }

    static String sha256(byte[] value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private void percentages(Map<String, Object> row) {
        long total = number(row.get("total"));
        row.put("porcentaje_entrega", percent(number(row.get("entregaron")), total));
        row.put("porcentaje_completado", percent(number(row.get("validadas")), total));
    }

    private static int percent(long value, long total) {
        return total == 0 ? 0 : (int) Math.round(value * 100d / total);
    }

    private static long number(Object value) {
        return value == null ? 0 : ((Number) value).longValue();
    }

    private String displayName(Usuario actor) {
        if (actor.getNombre() != null && !actor.getNombre().isBlank()) return actor.getNombre();
        if (actor.getEmail() != null && !actor.getEmail().isBlank()) return actor.getEmail();
        return actor.getSupabaseUid();
    }

    private List<Map<String, Object>> rows(String sql, Object... args) {
        return db.queryForList(sql, args).stream().<Map<String, Object>>map(row -> {
            var normalized = new LinkedHashMap<String, Object>();
            row.forEach((key, value) -> normalized.put(key.toLowerCase(Locale.ROOT), value));
            return normalized;
        }).toList();
    }

    private Map<String, Object> find(String sql, Object... args) {
        return rows(sql, args).stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la jornada de inducción."));
    }

    public record Evidence(UUID id, UUID trabajador, String nombre, int numero, Object enviadaEn,
            Object revisadaEn, String decision, String observacion, byte[] foto) {}
    public record ReportBundle(Map<String, Object> jornada, List<Map<String, Object>> trabajadores,
            InduccionService.Contenido contenido, List<Map<String, Object>> respuestas,
            List<Evidence> evidencias) {}
    public record ReportMetadata(UUID code, OffsetDateTime generatedAt, String generatedBy,
            String fingerprint, String type) {}
    public record PdfResult(byte[] bytes, UUID code, String fingerprint, String filename) {}
}
