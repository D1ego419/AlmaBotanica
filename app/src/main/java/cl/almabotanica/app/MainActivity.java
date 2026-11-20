package cl.almabotanica.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private EditText etUser;
    private EditText etPass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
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
        String rut = etUser.getText().toString().trim();
        String pass = etPass.getText().toString().trim();

        if (rut.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Complete RUT y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        Usuario usuario = db.validarUsuario(rut, pass);
        if (usuario != null) {
            SharedPreferences prefs = getSharedPreferences("SesionAlmaBotanica", MODE_PRIVATE);
            prefs.edit()
                    .putInt("id_usuario", usuario.idUsuario)
                    .putInt("id_rol", usuario.idRol)
                    .putString("nombre", usuario.nombre)
                    .apply();

            startActivity(new Intent(this, MenuActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
        }
    }
}