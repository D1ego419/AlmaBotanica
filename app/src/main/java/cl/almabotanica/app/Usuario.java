package cl.almabotanica.app;

import java.io.Serializable;

public class Usuario implements Serializable {
    public int idUsuario;
    public String firestoreId;
    public String rut;
    public String nombre;
    public String contrasena;
    public int idRol; // 1: Administración, 2: Cultivo, 3: Ventas
    public boolean activo;

    public Usuario() {
        this.activo = true;
    }

    public Usuario(int idUsuario, String rut, String nombre, String contrasena, int idRol) {
        this.idUsuario = idUsuario;
        this.firestoreId = "";
        this.rut = rut;
        this.nombre = nombre;
        this.contrasena = contrasena;
        this.idRol = idRol;
        this.activo = true;
    }

    public String getNombreRol() {
        if (idRol == 1) return "Administración";
        if (idRol == 2) return "Área de Cultivo";
        return "Área de Ventas";
    }
}