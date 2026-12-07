package com.gyg.backend.service;

import com.gyg.backend.model.AdministradorAutorizado;
import com.gyg.backend.model.Rol;
import com.gyg.backend.model.Usuario;
import com.gyg.backend.repository.AdministradorAutorizadoRepository;
import com.gyg.backend.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final AdministradorAutorizadoRepository administradorRepository;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          AdministradorAutorizadoRepository administradorRepository) {
        this.usuarioRepository = usuarioRepository;
        this.administradorRepository = administradorRepository;
    }

    @Transactional
    public Usuario obtenerOCrear(SupabaseAuth.Identity token) {
        return obtenerOCrear(token.uid(), token.email(), token.emailVerified(), Map.of());
    }

    @Transactional
    Usuario obtenerOCrear(String uid, String email, boolean emailVerificado, Map<String, Object> claims) {
        return usuarioRepository.findBySupabaseUidForUpdate(uid)
                .map(usuario -> {
                    return aplicarDatosDelToken(usuario, email, emailVerificado, claims)
                            ? usuarioRepository.save(usuario)
                            : usuario;
                })
                .orElseGet(() -> crearORecuperarCarrera(uid, email, emailVerificado, claims));
    }

    private Usuario crearORecuperarCarrera(
            String uid, String email, boolean emailVerificado, Map<String, Object> claims) {
        if (email != null) {
            Usuario pending = usuarioRepository.findAuthorizationForUpdate(
                    email.trim().toLowerCase(Locale.ROOT)).orElse(null);
            if (pending != null && uid.equals(pending.getSupabaseUid())) {
                aplicarDatosDelToken(pending, email, emailVerificado, claims);
                return usuarioRepository.save(pending);
            }
            if (pending != null && pending.getSupabaseUid() == null) {
                if (!emailVerificado) {
                    Usuario principal = new Usuario();
                    principal.setId(pending.getId());
                    principal.setSupabaseUid(uid);
                    principal.setActivo(pending.isActivo());
                    aplicarDatosDelToken(principal, email, false, claims);
                    return principal;
                }
                pending.setSupabaseUid(uid);
                aplicarDatosDelToken(pending, email, true, claims);
                return usuarioRepository.saveAndFlush(pending);
            }
        }
        Usuario usuario = new Usuario();
        usuario.setSupabaseUid(uid);
        aplicarDatosDelToken(usuario, email, emailVerificado, claims);
        try {
            return usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException exception) {
            return usuarioRepository.findBySupabaseUid(uid)
                    .map(existing -> {
                        return aplicarDatosDelToken(existing, email, emailVerificado, claims)
                                ? usuarioRepository.save(existing)
                                : existing;
                    })
                    .orElseThrow(() -> exception);
        }
    }

    private boolean aplicarDatosDelToken(
            Usuario usuario, String email, boolean emailVerificado, Map<String, Object> claims) {
        String normalizedEmail = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
        Object name = claims.get("name");
        String nombre = usuario.getNombre();
        if (nombre == null && name instanceof String value) nombre = value;

        Rol assignedRole = usuario.getRol() == Rol.CLIENTE ? Rol.CLIENTE : null;
        Rol rol = emailVerificado && normalizedEmail != null
                ? administradorRepository.findByEmail(normalizedEmail)
                        .filter(AdministradorAutorizado::isActivo)
                        .filter(authorization -> java.util.Objects.equals(authorization.getId(), usuario.getId()))
                        .map(AdministradorAutorizado::getRol)
                        .orElse(assignedRole)
                : assignedRole;
        boolean changed = !java.util.Objects.equals(usuario.getEmail(), normalizedEmail)
                || usuario.isEmailVerificado() != emailVerificado
                || !java.util.Objects.equals(usuario.getNombre(), nombre)
                || usuario.getRol() != rol;
        if (changed) {
            usuario.setEmail(normalizedEmail);
            usuario.setEmailVerificado(emailVerificado);
            usuario.setNombre(nombre);
            usuario.setRol(rol);
        }
        return changed;
    }
}
