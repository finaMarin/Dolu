package com.dolu.family.dto;

public class AuthResponse {
    private String token;
    private String rol;
    private Integer idUsuario;
    private String nombreUsuario;
    private Integer idFamilia;
    private String nombreFamilia;

    public AuthResponse(String token, String rol, Integer idUsuario, String nombreUsuario, Integer idFamilia, String nombreFamilia) {
        this.token = token;
        this.rol = rol;
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.idFamilia = idFamilia;
        this.nombreFamilia = nombreFamilia;
    }

    public String getToken() { return token; }
    public String getRol() { return rol; }
    public Integer getIdUsuario() { return idUsuario; }
    public String getNombreUsuario() { return nombreUsuario; }
    public Integer getIdFamilia() { return idFamilia; }
    public String getNombreFamilia() { return nombreFamilia; }
}