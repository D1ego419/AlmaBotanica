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
        super(context, "AlmaBotanica.db", null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE ROL (id_rol INTEGER PRIMARY KEY, nombre_rol TEXT)");
        db.execSQL("CREATE TABLE CATEGORIA (id_categoria INTEGER PRIMARY KEY, nombre_categoria TEXT)");
        db.execSQL("CREATE TABLE USUARIO (" +
                "id_usuario INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "firestore_id TEXT, " +
                "rut TEXT UNIQUE, " +
                "nombre TEXT, " +
                "contrasena TEXT, " +
                "id_rol INTEGER, " +
                "activo INTEGER DEFAULT 1, " +
                "FOREIGN KEY(id_rol) REFERENCES ROL(id_rol))");

        db.execSQL("CREATE TABLE PLANTA (" +
                "id_planta INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "firestore_id TEXT, " +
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

        db.execSQL("INSERT INTO USUARIO (rut, nombre, contrasena, id_rol, activo) VALUES ('11111111-1', 'Dueña Vivero', 'admin123', 1, 1)");
        db.execSQL("INSERT INTO USUARIO (rut, nombre, contrasena, id_rol, activo) VALUES ('22222222-2', 'Encargado Cultivo', 'cultivo123', 2, 1)");
        db.execSQL("INSERT INTO USUARIO (rut, nombre, contrasena, id_rol, activo) VALUES ('33333333-3', 'Vendedor Redes', 'ventas123', 3, 1)");

        db.execSQL("INSERT INTO PLANTA (firestore_id, nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario) VALUES ('', 'Rosario', 'Curio Rowleyanus', 12, 6990, 1, '', 5, 1)");
        db.execSQL("INSERT INTO PLANTA (firestore_id, nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario) VALUES ('', 'Monstera Deliciosa', 'Monstera deliciosa', 5, 11990, 1, '', 1, 1)");
        db.execSQL("INSERT INTO PLANTA (firestore_id, nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario) VALUES ('', 'Verónica Hebe', 'Hebe speciosa', 0, 14990, 3, '', 2, 2)");
        db.execSQL("INSERT INTO PLANTA (firestore_id, nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario) VALUES ('', 'Cardenal', 'Pelargonium', 4, 5990, 2, '', 4, 2)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS PLANTA");
        db.execSQL("DROP TABLE IF EXISTS USUARIO");
        db.execSQL("DROP TABLE IF EXISTS CATEGORIA");
        db.execSQL("DROP TABLE IF EXISTS ROL");
        onCreate(db);
    }

    // --- GESTIÓN DE USUARIOS (CU-01 y CU-07) ---
    public Usuario validarUsuario(String rut, String pass) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id_usuario, firestore_id, rut, nombre, contrasena, id_rol, activo FROM USUARIO WHERE rut = ? AND contrasena = ? AND activo = 1", new String[]{rut, pass});
        Usuario usuario = null;
        if (cursor.moveToFirst()) {
            usuario = new Usuario(
                    cursor.getInt(0),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getInt(5)
            );
            usuario.firestoreId = cursor.getString(1);
            usuario.activo = cursor.getInt(6) == 1;
        }
        cursor.close();
        return usuario;
    }

    public List<Usuario> obtenerTodosLosUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id_usuario, firestore_id, rut, nombre, contrasena, id_rol, activo FROM USUARIO", null);
        while (cursor.moveToNext()) {
            Usuario u = new Usuario(
                    cursor.getInt(0),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getInt(5)
            );
            u.firestoreId = cursor.getString(1);
            u.activo = cursor.getInt(6) == 1;
            lista.add(u);
        }
        cursor.close();
        return lista;
    }

    public long insertarUsuario(Usuario u) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("firestore_id", u.firestoreId != null ? u.firestoreId : "");
        values.put("rut", u.rut);
        values.put("nombre", u.nombre);
        values.put("contrasena", u.contrasena);
        values.put("id_rol", u.idRol);
        values.put("activo", u.activo ? 1 : 0);
        return db.insertWithOnConflict("USUARIO", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public int actualizarUsuario(Usuario u) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", u.nombre);
        values.put("contrasena", u.contrasena);
        values.put("id_rol", u.idRol);
        values.put("activo", u.activo ? 1 : 0);
        return db.update("USUARIO", values, "rut = ?", new String[]{u.rut});
    }

    // --- GESTIÓN DE PLANTAS (CRUD + Borrado Lógico y Físico) ---
    public long insertarPlanta(Planta p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("firestore_id", p.firestoreId != null ? p.firestoreId : "");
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

    public void actualizarFirestoreId(int idPlanta, String firestoreId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("firestore_id", firestoreId);
        db.update("PLANTA", values, "id_planta = ?", new String[]{String.valueOf(idPlanta)});
    }

    public List<Planta> obtenerPlantas(boolean incluirCatalogoCompleto) {
        List<Planta> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = incluirCatalogoCompleto
                ? "SELECT id_planta, firestore_id, nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario FROM PLANTA WHERE estado_logico IN (1, 2, 3)"
                : "SELECT id_planta, firestore_id, nombre_comun, nombre_cientifico, stock, precio, estado_logico, url_imagen, id_categoria, id_usuario FROM PLANTA WHERE estado_logico != 1";
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            Planta p = new Planta(
                    cursor.getInt(0),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getInt(4),
                    cursor.getInt(5),
                    cursor.getInt(6),
                    cursor.getString(7),
                    cursor.getInt(8),
                    cursor.getInt(9)
            );
            p.firestoreId = cursor.getString(1);
            lista.add(p);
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
        if (p.idPlanta > 0) {
            return db.update("PLANTA", values, "id_planta = ?", new String[]{String.valueOf(p.idPlanta)});
        } else if (p.firestoreId != null && !p.firestoreId.isEmpty()) {
            return db.update("PLANTA", values, "firestore_id = ?", new String[]{p.firestoreId});
        }
        return 0;
    }

    public int eliminarPlantaFisicamente(int idPlanta, String firestoreId) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (idPlanta > 0) {
            return db.delete("PLANTA", "id_planta = ?", new String[]{String.valueOf(idPlanta)});
        } else if (firestoreId != null && !firestoreId.isEmpty()) {
            return db.delete("PLANTA", "firestore_id = ?", new String[]{firestoreId});
        }
        return 0;
    }
}