package cl.almabotanica.app;

public class Usuario {
    public int idUsuario;
    public String rut;
    public String nombre;
    public String contrasena;
    public int idRol; // 1: Administración, 2: Cultivo, 3: Ventas

    public Usuario(int idUsuario, String rut, String nombre, String contrasena, int idRol) {
        this.idUsuario = idUsuario;
        this.rut = rut;
        this.nombre = nombre;
        this.contrasena = contrasena;
        this.idRol = idRol;
    }
}