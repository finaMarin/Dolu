package com.dolu.family.controller;

import com.dolu.family.dto.PerfilResponse;
import com.dolu.family.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    public ResponseEntity<PerfilResponse> obtenerPerfilPropio(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(usuarioService.obtenerPerfilPorEmail(email));
    }
}