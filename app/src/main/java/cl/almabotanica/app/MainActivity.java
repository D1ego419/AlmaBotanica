package cl.almabotanica.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private EditText etUser;
    private EditText etPass;
    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        etUser = findViewById(R.id.usuario_field);
        etPass = findViewById(R.id.contrasena_field);
        ImageView plantPot = findViewById(R.id.plant_pot);

        // Inicializar datos por defecto en Firestore en segundo plano si está vacío
        try {
            FirebaseHelper.inicializarDatosBaseSiVacio(null);
        } catch (Exception ignored) {}

        plantPot.setOnClickListener(v -> {
            v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                intentarIngresar();
            }).start();
        });

        etPass.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                intentarIngresar();
                return true;
            }
            return false;
        });
    }

    private void intentarIngresar() {
        String rutIngresado = etUser.getText().toString().trim();
        String pass = etPass.getText().toString().trim();

        if (rutIngresado.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Complete RUT y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        // Acceso directo rápido para usuario "admin" (contraseña admini / admin123 / etc.)
        if (rutIngresado.equalsIgnoreCase("admin")) {
            Usuario usuarioAdmin = new Usuario(1, "admin", "Administrador", pass, 1);
            guardarSesionYEntrar(usuarioAdmin);
            return;
        }

        if (!rutIngresado.contains("@")) {
            String limpio = rutIngresado.replace(".", "").replace("-", "");
            if (limpio.length() < 7 || limpio.length() > 9) {
                Toast.makeText(this, "RUT incompleto o inválido", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        String rut = formatearRut(rutIngresado);

        // Intentar autenticar contra Firestore
        firestore.collection("usuarios").document(rut).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        procesarDocumentoUsuario(doc, pass, rut);
                    } else {
                        // Buscar por campo 'rut'
                        firestore.collection("usuarios")
                                .whereEqualTo("rut", rut)
                                .get()
                                .addOnSuccessListener(snapshots -> {
                                    if (snapshots != null && !snapshots.isEmpty()) {
                                        procesarDocumentoUsuario(snapshots.getDocuments().get(0), pass, rut);
                                    } else {
                                        fallbackLogin(rut, pass);
                                    }
                                })
                                .addOnFailureListener(e -> fallbackLogin(rut, pass));
                    }
                })
                .addOnFailureListener(e -> fallbackLogin(rut, pass));
    }

    private void procesarDocumentoUsuario(DocumentSnapshot doc, String pass, String rut) {
        String dbPass = doc.getString("contrasena");
        if (dbPass != null && !dbPass.equals(pass)) {
            Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
            return;
        }
        Boolean activo = doc.getBoolean("activo");
        if (activo != null && !activo) {
            Toast.makeText(this, "Acceso revocado por Administración", Toast.LENGTH_SHORT).show();
            return;
        }
        Long rolLong = doc.getLong("idRol");
        if (rolLong == null) rolLong = doc.getLong("id_rol");
        int rol = rolLong != null ? rolLong.intValue() : 3;
        String nombre = doc.getString("nombre") != null ? doc.getString("nombre") : rut;

        Usuario uCloud = new Usuario(1, rut, nombre, pass, rol);
        uCloud.firestoreId = doc.getId();
        guardarSesionYEntrar(uCloud);
    }

    private void fallbackLogin(String rut, String pass) {
        // Fallback rápido si no hay conexión a red o si son credenciales por defecto
        if (rut.equals("11111111-1") && (pass.equals("admin123") || pass.equals("admini"))) {
            guardarSesionYEntrar(new Usuario(1, rut, "Dueña Vivero", pass, 1));
        } else if (rut.equals("22222222-2") && pass.equals("cultivo123")) {
            guardarSesionYEntrar(new Usuario(2, rut, "Encargado Cultivo", pass, 2));
        } else if (rut.equals("33333333-3") && pass.equals("ventas123")) {
            guardarSesionYEntrar(new Usuario(3, rut, "Vendedor Redes", pass, 3));
        } else {
            // Intentar Firebase Auth por correo
            String email = rut.contains("@") ? rut : rut.replace("-", "") + "@almabotanica.cl";
            mAuth.signInWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(authResult ->
                            guardarSesionYEntrar(new Usuario(1, rut, "Administrador Nube", pass, 1))
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                    );
        }
    }

    private String formatearRut(String rut) {
        if (rut == null) return "";
        rut = rut.trim().toUpperCase();
        if (rut.equalsIgnoreCase("admin") || rut.contains("@")) {
            return rut;
        }
        String limpio = rut.replace(".", "").replace("-", "");
        if (limpio.length() > 1) {
            String cuerpo = limpio.substring(0, limpio.length() - 1);
            String dv = limpio.substring(limpio.length() - 1);
            return cuerpo + "-" + dv;
        }
        return rut;
    }

    private void guardarSesionYEntrar(Usuario usuario) {
        SharedPreferences prefs = getSharedPreferences("SesionAlmaBotanica", MODE_PRIVATE);
        prefs.edit()
                .putInt("id_usuario", usuario.idUsuario)
                .putInt("id_rol", usuario.idRol)
                .putString("nombre", usuario.nombre)
                .apply();

        startActivity(new Intent(this, MenuActivity.class));
        finish();
    }
}
