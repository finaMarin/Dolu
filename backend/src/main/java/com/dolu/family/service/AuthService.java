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
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        if (request.getNombreFamilia() == null || request.getNombreFamilia().isBlank() ||
            request.getNombreUsuario() == null || request.getNombreUsuario().isBlank() ||
            request.getEmail() == null || request.getEmail().isBlank() ||
            request.getPassword() == null || request.getPassword().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Todos los campos son obligatorios y la contraseña debe tener al menos 6 caracteres");
        }

        if (usuarioRepository.existePorEmail(request.getEmail().trim().toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }

        Familia familia = new Familia();
        familia.setNombre(request.getNombreFamilia().trim());
        familia = familiaRepository.save(familia);

        Rol rolPare = rolRepository.buscarPorNombre("PARE")
                .orElseGet(() -> {
                    Rol nuevoRol = new Rol();
                    nuevoRol.setNombre("PARE");
                    return rolRepository.save(nuevoRol);
                });

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombreUsuario().trim());
        usuario.setEmail(request.getEmail().trim().toLowerCase());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setXp(0);
        usuario.setNivel(1);
        usuario.setFamilia(familia);
        usuario.setRol(rolPare);

        usuario = usuarioRepository.save(usuario);

        String token = jwtService.generateToken(usuario.getEmail(), rolPare.getNombre());
        return new AuthResponse(
                token,
                rolPare.getNombre(),
                usuario.getIdUsuario(),
                usuario.getNombre(),
                familia.getIdFamilia(),
                familia.getNombre()
        );
    }

    public AuthResponse iniciarSesion(LoginRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email y contraseña obligatorios");
        }

        Usuario usuario = usuarioRepository.buscarPorEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        String nombreRol = usuario.getRol().getNombre();
        String token = jwtService.generateToken(usuario.getEmail(), nombreRol);
        return new AuthResponse(
                token,
                nombreRol,
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getFamilia().getIdFamilia(),
                usuario.getFamilia().getNombre()
        );
    }
}