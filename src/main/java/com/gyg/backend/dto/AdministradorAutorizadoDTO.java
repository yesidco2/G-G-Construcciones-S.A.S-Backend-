package com.gyg.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.gyg.backend.model.AdministradorAutorizado;
import com.gyg.backend.model.Rol;

import java.time.LocalDateTime;

public record AdministradorAutorizadoDTO(
        Long id,
        String email,
        Rol rol,
        boolean activo,
        String creadoPor,
        LocalDateTime creadoEn,
        @JsonInclude(JsonInclude.Include.NON_NULL) EstadoAlta estadoAlta) {

    public enum EstadoAlta {
        AUTORIZADO, INVITADO, PENDIENTE_CONFIRMACION, YA_AUTORIZADO
    }

    public static AdministradorAutorizadoDTO from(AdministradorAutorizado autorizado) {
        return from(autorizado, null);
    }

    public static AdministradorAutorizadoDTO from(AdministradorAutorizado autorizado, EstadoAlta estado) {
        return new AdministradorAutorizadoDTO(
                autorizado.getId(),
                autorizado.getEmail(),
                autorizado.getRol(),
                autorizado.isActivo(),
                autorizado.getCreadoPor(),
                autorizado.getCreadoEn(),
                estado);
    }
}
