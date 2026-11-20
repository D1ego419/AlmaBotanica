package cl.almabotanica.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "AlmaBotanica.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE ROL (id_rol INTEGER PRIMARY KEY, nombre_rol TEXT)");
        db.execSQL("CREATE TABLE CATEGORIA (id_categoria INTEGER PRIMARY KEY, nombre_categoria TEXT)");
        db.execSQL("CREATE TABLE USUARIO (" +
                "id_usuario INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "rut TEXT UNIQUE, " +
                "nombre TEXT, " +
                "contrasena TEXT, " +
                "id_rol INTEGER, " +
                "FOREIGN KEY(id_rol) REFERENCES ROL(id_rol))");

        db.execSQL("CREATE TABLE PLANTA (" +
                "id_planta INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre_comun TEXT, " +
                "nombre_cientifico TEXT, " +
                "stock INTEGER, " +
                "precio INTEGER, " +
                "estado_logico INTEGER, " +
                "url_imagen TEXT, " +
                "id_categoria INTEGER, " +
                "id_usuario INTEGER, " +
                "FOREIGN KEY(id_categoria) REFERENCES CATEGORIA(id_categoria), " +
                "FOREIGN KEY(id_usuario) REFERENCES USUARIO(id_usuario))");

        db.execSQL("INSERT INTO ROL VALUES (1, 'Administración'), (2, 'Área de Cultivo'), (3, 'Área de Ventas')");
        db.execSQL("INSERT INTO CATEGORIA VALUES " +
                "(1, 'Planta de Interior'), " +
                "(2, 'Planta de Exterior'), " +
                "(3, 'Árboles'), " +
                "(4, 'Flor de Temporada'), " +
                "(5, 'Suculentas/Cactus')");

        db.execSQL("INSERT INTO USUARIO (rut, nombre, contrasena, id_rol) VALUES ('11111111-1', 'Dueña Vivero', 'admin123', 1)");
        db.execSQL("INSERT INTO USUARIO (rut, nombre, contrasena, id_rol) VALUES ('22222222-2', 'Encargado Cultivo', 'cultivo123', 2)");
        db.execSQL("INSERT INTO USUARIO (rut, nombre, contrasena, id_rol) VALUES ('33333333-3', 'Vendedor Redes', 'ventas123', 3)");

        db.execSQL("INSERT INTO PLANTA (nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario) VALUES ('Rosario', 'Curio Rowleyanus', 12, 6990, 1, '', 5, 1)");
        db.execSQL("INSERT INTO PLANTA (nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario) VALUES ('Monstera Deliciosa', 'Monstera deliciosa', 5, 11990, 1, '', 1, 1)");
        db.execSQL("INSERT INTO PLANTA (nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario) VALUES ('Verónica Hebe', 'Hebe speciosa', 0, 14990, 3, '', 2, 2)");
        db.execSQL("INSERT INTO PLANTA (nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario) VALUES ('Cardenal', 'Pelargonium', 4, 5990, 2, '', 4, 2)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS PLANTA");
        db.execSQL("DROP TABLE IF EXISTS USUARIO");
        db.execSQL("DROP TABLE IF EXISTS CATEGORIA");
        db.execSQL("DROP TABLE IF EXISTS ROL");
        onCreate(db);
    }

    public Usuario validarUsuario(String rut, String pass) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM USUARIO WHERE rut = ? AND contrasena = ?", new String[]{rut, pass});
        Usuario usuario = null;
        if (cursor.moveToFirst()) {
            usuario = new Usuario(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getInt(4)
            );
        }
        cursor.close();
        return usuario;
    }

    public long insertarPlanta(Planta p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre_comun", p.nombreComun);
        values.put("nombre_cientifico", p.nombreCientifico);
        values.put("stock", p.stock);
        values.put("precio", p.precio);
        values.put("estado_logico", p.estadoLogico);
        values.put("url_imagen", p.urlImagen);
        values.put("id_categoria", p.idCategoria);
        values.put("id_usuario", p.idUsuario);
        return db.insert("PLANTA", null, values);
    }

    public List<Planta> obtenerPlantas(boolean soloDisponibles) {
        List<Planta> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = soloDisponibles ? "SELECT * FROM PLANTA WHERE estado_logico = 1"
                : "SELECT * FROM PLANTA WHERE estado_logico != 1";
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            lista.add(new Planta(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getInt(3),
                    cursor.getInt(4),
                    cursor.getInt(5),
                    cursor.getString(6),
                    cursor.getInt(7),
                    cursor.getInt(8)
            ));
        }
        cursor.close();
        return lista;
    }

    public int actualizarPlanta(Planta p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre_comun", p.nombreComun);
        values.put("nombre_cientifico", p.nombreCientifico);
        values.put("stock", p.stock);
        values.put("precio", p.precio);
        values.put("estado_logico", p.estadoLogico);
        values.put("url_imagen", p.urlImagen);
        values.put("id_categoria", p.idCategoria);
        return db.update("PLANTA", values, "id_planta = ?", new String[]{String.valueOf(p.idPlanta)});
    }

    public int eliminarPlantaFisicamente(int idPlanta) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("PLANTA", "id_planta = ?", new String[]{String.valueOf(idPlanta)});
    }
}