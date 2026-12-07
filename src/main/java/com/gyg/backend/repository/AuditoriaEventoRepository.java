package com.gyg.backend.repository;

import com.gyg.backend.model.AuditoriaEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AuditoriaEventoRepository extends JpaRepository<AuditoriaEvento, Long> {
    @Query("""
            SELECT e.obraId AS obraId,
                   COALESCE(NULLIF(TRIM(u.nombre), ''), NULLIF(TRIM(u.email), '')) AS identidad
            FROM AuditoriaEvento e JOIN Usuario u ON u.supabaseUid = e.actorUid
            WHERE e.id IN (SELECT MIN(c.id) FROM AuditoriaEvento c
                           WHERE c.obraId IN :obraIds AND c.accion = 'OBRA_CREADA'
                           GROUP BY c.obraId)
            """)
    List<AutorObra> buscarAutores(@Param("obraIds") Collection<Long> obraIds);

    interface AutorObra {
        Long getObraId();
        String getIdentidad();
    }
}
