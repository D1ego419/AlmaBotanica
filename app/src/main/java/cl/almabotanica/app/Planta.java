package cl.almabotanica.app;

import java.io.Serializable;

public class Planta implements Serializable {
    public int idPlanta;
    public String firestoreId;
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
        this.firestoreId = "";
        this.nombreComun = nombreComun;
        this.nombreCientifico = nombreCientifico;
        this.stock = stock;
        this.precio = precio;
        this.estadoLogico = (stock <= 0 && estadoLogico == 1) ? 3 : estadoLogico;
        this.urlImagen = urlImagen;
        this.idCategoria = idCategoria;
        this.idUsuario = idUsuario;
    }

    public String getNombreCategoria() {
        switch (idCategoria) {
            case 1: return "Planta de Interior";
            case 2: return "Planta de Exterior";
            case 3: return "Árboles";
            case 4: return "Flor de Temporada";
            case 5: return "Suculentas/Cactus";
            default: return "General";
        }
    }

    public String getNombreEstado() {
        switch (estadoLogico) {
            case 1: return "Disponible";
            case 2: return "En Cuarentena / Tratamiento";
            case 3: return "Agotado Temporal";
            default: return "Desconocido";
        }
    }
}