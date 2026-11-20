package cl.almabotanica.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        DatabaseHelper db = new DatabaseHelper(this);
        EditText etUser = findViewById(R.id.usuario_field);
        EditText etPass = findViewById(R.id.contraseña_field);
        FrameLayout btnIngresar = findViewById(R.id.ingresar_button);

        btnIngresar.setOnClickListener(v -> {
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
        });
    }
}