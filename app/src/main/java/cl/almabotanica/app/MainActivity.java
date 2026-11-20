package cl.almabotanica.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private EditText etUser;
    private EditText etPass;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        mAuth = FirebaseAuth.getInstance();
        etUser = findViewById(R.id.usuario_field);
        etPass = findViewById(R.id.contrasena_field);
        ImageView plantPot = findViewById(R.id.plant_pot);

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

        if (!rutIngresado.equalsIgnoreCase("admin") && !rutIngresado.contains("@")) {
            String limpio = rutIngresado.replace(".", "").replace("-", "");
            if (limpio.length() < 7 || limpio.length() > 9) {
                Toast.makeText(this, "RUT incompleto o inválido", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        String rut = formatearRut(rutIngresado);

        Usuario usuario = db.validarUsuario(rut, pass);
        if (usuario != null) {
            guardarSesionYEntrar(usuario);
        } else {
            String email = rut.contains("@") ? rut : rut + "@almabotanica.cl";
            mAuth.signInWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(authResult -> {
                        Usuario usuarioCloud = new Usuario(1, rut, "Usuario Nube", pass, 1);
                        guardarSesionYEntrar(usuarioCloud);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private String formatearRut(String rut) {
        if (rut == null) return "";
        rut = rut.trim();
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