package com.dolu.family.dto;

public class PerfilResponse {
    private Integer idUsuario;
    private String nombre;
    private String email;
    private String rol;
    private Integer xp;
    private Integer nivel;
    private Integer idFamilia;
    private String nombreFamilia;

    public PerfilResponse(Integer idUsuario, String nombre, String email, String rol,
                          Integer xp, Integer nivel, Integer idFamilia, String nombreFamilia) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
        this.xp = xp;
        this.nivel = nivel;
        this.idFamilia = idFamilia;
        this.nombreFamilia = nombreFamilia;
    }

    public Integer getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getRol() { return rol; }
    public Integer getXp() { return xp; }
    public Integer getNivel() { return nivel; }
    public Integer getIdFamilia() { return idFamilia; }
    public String getNombreFamilia() { return nombreFamilia; }
}