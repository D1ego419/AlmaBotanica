package cl.almabotanica.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        SharedPreferences prefs = getSharedPreferences("SesionAlmaBotanica", MODE_PRIVATE);
        int idRol = prefs.getInt("id_rol", 3);

        Button btnCatalog = findViewById(R.id.btnCatalog);
        Button btnAdminPlants = findViewById(R.id.btnAdminPlants);
        Button btnLogout = findViewById(R.id.btnLogout);

        // Rol 3 = Área de Ventas (Solo consulta catálogo)
        if (idRol == 3) {
            btnAdminPlants.setVisibility(View.GONE);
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

        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}