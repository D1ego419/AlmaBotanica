package cl.almabotanica.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        SharedPreferences prefs = getSharedPreferences("SesionAlmaBotanica", MODE_PRIVATE);
        int idRol = prefs.getInt("id_rol", 3);
        String nombre = prefs.getString("nombre", "Usuario");

        TextView tvUserWelcome = findViewById(R.id.tvUserWelcome);
        Button btnCatalog = findViewById(R.id.btnCatalog);
        Button btnAdminPlants = findViewById(R.id.btnAdminPlants);
        Button btnManageUsers = findViewById(R.id.btnManageUsers);
        Button btnLogout = findViewById(R.id.btnLogout);

        String rolTexto = (idRol == 1) ? "Administración" : (idRol == 2) ? "Área de Cultivo" : "Área de Ventas";
        tvUserWelcome.setText(nombre + " • " + rolTexto);

        // RFP-02: Restricción dinámica de interfaz por rol
        if (idRol == 3) { // Ventas: solo consulta catálogo
            btnAdminPlants.setVisibility(View.GONE);
            btnManageUsers.setVisibility(View.GONE);
        } else if (idRol == 2) { // Cultivo: gestiona plantas, no usuarios
            btnManageUsers.setVisibility(View.GONE);
        }

        btnCatalog.setOnClickListener(v -> startActivity(new Intent(this, CatalogActivity.class)));

        btnAdminPlants.setOnClickListener(v -> {
            String[] opciones = {"Registrar Nueva Especie", "Reporte: Plantas Inactivas (Cuarentena/Agotadas)"};
            new AlertDialog.Builder(this)
                    .setTitle("Administrar Plantas")
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) {
                            startActivity(new Intent(this, AddPlantActivity.class));
                        } else {
                            startActivity(new Intent(this, ReportInactivePlantsActivity.class));
                        }
                    }).show();
        });

        btnManageUsers.setOnClickListener(v -> startActivity(new Intent(this, ManageUsersActivity.class)));

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            prefs.edit().clear().apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}