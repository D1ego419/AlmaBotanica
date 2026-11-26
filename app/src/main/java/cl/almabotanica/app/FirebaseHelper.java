package cl.almabotanica.app;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class FirebaseHelper {

    public interface OnSeedingCompleteListener {
        void onComplete();
    }

    public static void inicializarDatosBaseSiVacio(OnSeedingCompleteListener listener) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("usuarios").get().addOnSuccessListener(snapshot -> {
            if (snapshot.isEmpty()) {
                // Insertar usuarios por defecto
                crearUsuarioInicial(db, "admin", "Administrador Principal", "admini", 1);
                crearUsuarioInicial(db, "11111111-1", "Dueña Vivero", "admin123", 1);
                crearUsuarioInicial(db, "22222222-2", "Encargado Cultivo", "cultivo123", 2);
                crearUsuarioInicial(db, "33333333-3", "Vendedor Redes", "ventas123", 3);
            }

            db.collection("plantas").get().addOnSuccessListener(plantSnapshot -> {
                if (plantSnapshot.isEmpty()) {
                    // Insertar plantas por defecto
                    crearPlantaInicial(db, "Rosario", "Curio Rowleyanus", 12, 6990, 1, 5, 1);
                    crearPlantaInicial(db, "Monstera Deliciosa", "Monstera deliciosa", 5, 11990, 1, 1, 1);
                    crearPlantaInicial(db, "Verónica Hebe", "Hebe speciosa", 0, 14990, 3, 2, 2);
                    crearPlantaInicial(db, "Cardenal", "Pelargonium", 4, 5990, 2, 4, 2);
                }
                if (listener != null) {
                    listener.onComplete();
                }
            }).addOnFailureListener(e -> {
                if (listener != null) listener.onComplete();
            });
        }).addOnFailureListener(e -> {
            if (listener != null) listener.onComplete();
        });
    }

    private static void crearUsuarioInicial(FirebaseFirestore db, String rut, String nombre, String pass, int rol) {
        Map<String, Object> u = new HashMap<>();
        u.put("rut", rut);
        u.put("nombre", nombre);
        u.put("contrasena", pass);
        u.put("idRol", rol);
        u.put("id_rol", rol);
        u.put("activo", true);
        db.collection("usuarios").document(rut).set(u);
    }

    private static void crearPlantaInicial(FirebaseFirestore db, String nombreC, String nombreSci, int stock, int precio, int estado, int cat, int user) {
        DocumentReference docRef = db.collection("plantas").document();
        Map<String, Object> p = new HashMap<>();
        p.put("firestoreId", docRef.getId());
        p.put("nombreComun", nombreC);
        p.put("nombreCientifico", nombreSci);
        p.put("stock", stock);
        p.put("precio", precio);
        p.put("estadoLogico", estado);
        p.put("urlImagen", "");
        p.put("idCategoria", cat);
        p.put("idUsuario", user);
        docRef.set(p);
    }
}
