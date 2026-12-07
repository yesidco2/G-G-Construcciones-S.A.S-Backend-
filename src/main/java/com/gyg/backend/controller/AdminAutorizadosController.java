package com.gyg.backend.controller;

import com.gyg.backend.dto.AdministradorAutorizadoDTO;
import com.gyg.backend.dto.AutorizacionRequest;
import com.gyg.backend.model.Usuario;
import com.gyg.backend.service.AdministracionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/autorizados")
@Validated
public class AdminAutorizadosController {

    private final AdministracionService administracionService;

    public AdminAutorizadosController(AdministracionService administracionService) {
        this.administracionService = administracionService;
    }

    @GetMapping
    public List<AdministradorAutorizadoDTO> listar() {
        return administracionService.listarAutorizados();
    }

    @PostMapping
    public ResponseEntity<AdministradorAutorizadoDTO> crear(
            @Valid @RequestBody AutorizacionRequest request,
            @AuthenticationPrincipal Usuario actor) {
        var autorizacion = administracionService.crearAutorizacion(request, actor);
        HttpStatus status = autorizacion.estadoAlta() == AdministradorAutorizadoDTO.EstadoAlta.YA_AUTORIZADO
                ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(autorizacion);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable @Positive Long id,
            @AuthenticationPrincipal Usuario actor) {
        administracionService.eliminarAutorizacion(id, actor);
        return ResponseEntity.noContent().build();
    }
}
