package com.dolu.family.service;

import com.dolu.family.config.JwtService;
import com.dolu.family.dto.AuthResponse;
import com.dolu.family.dto.LoginRequest;
import com.dolu.family.dto.RegisterRequest;
import com.dolu.family.entity.Familia;
import com.dolu.family.entity.Rol;
import com.dolu.family.entity.Usuario;
import com.dolu.family.repository.FamiliaRepository;
import com.dolu.family.repository.RolRepository;
import com.dolu.family.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final FamiliaRepository familiaRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       FamiliaRepository familiaRepository,
                       RolRepository rolRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.familiaRepository = familiaRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        if (usuarioRepository.existePorEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        // 1. Crear y guardar la nueva Familia
        Familia familia = new Familia();
        familia.setNombre(request.getNombreFamilia());
        familia = familiaRepository.save(familia);

        // 2. Obtener el rol PARE (o crearlo si la BD está vacía)
        Rol rolPare = rolRepository.buscarPorNombre("PARE")
                .orElseGet(() -> {
                    Rol nuevoRol = new Rol();
                    nuevoRol.setNombre("PARE");
                    return rolRepository.save(nuevoRol);
                });

        // 3. Crear y guardar el Usuario padre
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombreUsuario());
        usuario.setEmail(request.getEmail());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setXp(0);
        usuario.setNivel(1);
        usuario.setFamilia(familia);
        usuario.setRol(rolPare);

        usuarioRepository.save(usuario);

        // 4. Generar JWT y devolver respuesta
        String token = jwtService.generateToken(usuario.getEmail(), rolPare.getNombre());
        return new AuthResponse(token, rolPare.getNombre(), usuario.getNombre());
    }

    public AuthResponse iniciarSesion(LoginRequest request) {
        Usuario usuario = usuarioRepository.buscarPorEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales incorrectas"));

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new RuntimeException("Credenciales incorrectas");
        }

        String nombreRol = usuario.getRol().getNombre();
        String token = jwtService.generateToken(usuario.getEmail(), nombreRol);
        return new AuthResponse(token, nombreRol, usuario.getNombre());
    }
}