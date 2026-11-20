package cl.almabotanica.app;

public class Planta {
    public int idPlanta;
    public String nombreComun;
    public String nombreCientifico;
    public int stock;
    public int precio;
    public int estadoLogico; // 1: Disponible, 2: En Cuarentena, 3: Agotada
    public String urlImagen;
    public int idCategoria;
    public int idUsuario;

    public Planta() {
    }

    public Planta(int idPlanta, String nombreComun, String nombreCientifico, int stock,
                  int precio, int estadoLogico, String urlImagen, int idCategoria, int idUsuario) {
        this.idPlanta = idPlanta;
        this.nombreComun = nombreComun;
        this.nombreCientifico = nombreCientifico;
        this.stock = stock;
        this.precio = precio;
        this.estadoLogico = estadoLogico;
        this.urlImagen = urlImagen;
        this.idCategoria = idCategoria;
        this.idUsuario = idUsuario;
    }
}