package cl.almabotanica.app;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class EditPlantActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_plant);

        DatabaseHelper db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("SesionAlmaBotanica", MODE_PRIVATE);
        int idRol = prefs.getInt("id_rol", 3);

        int idPlanta = getIntent().getIntExtra("id_planta", 0);
        String nombreActual = getIntent().getStringExtra("nombre_comun");
        String cientificoActual = getIntent().getStringExtra("nombre_cientifico");
        int precioActual = getIntent().getIntExtra("precio", 0);
        int stockActual = getIntent().getIntExtra("stock", 0);
        int estadoActual = getIntent().getIntExtra("estado_logico", 1);
        int categoriaActual = getIntent().getIntExtra("id_categoria", 1);
        String urlImagenActual = getIntent().getStringExtra("url_imagen");

        ImageView imgPlant = findViewById(R.id.imgPlant);
        EditText etCommonName = findViewById(R.id.etCommonName);
        EditText etScientificName = findViewById(R.id.etScientificName);
        EditText etPrice = findViewById(R.id.etPrice);
        EditText etStock = findViewById(R.id.etStock);
        Spinner spCategory = findViewById(R.id.spCategory);
        RadioGroup rgStatus = findViewById(R.id.rgStatus);
        Button btnUpdate = findViewById(R.id.btnUpdate);

        etCommonName.setText(nombreActual);
        etScientificName.setText(cientificoActual);
        etPrice.setText(String.valueOf(precioActual));
        etStock.setText(String.valueOf(stockActual));

        if (urlImagenActual != null && !urlImagenActual.isEmpty()) {
            try {
                imgPlant.setImageURI(Uri.parse(urlImagenActual));
            } catch (Exception ignored) {}
        }

        String[] categorias = {"Planta de Interior", "Planta de Exterior", "Árboles", "Flor de Temporada", "Suculentas/Cactus"};
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categorias));
        spCategory.setSelection(categoriaActual - 1);

        if (estadoActual == 1) rgStatus.check(R.id.rbAvailable);
        else if (estadoActual == 2) rgStatus.check(R.id.rbQuarantine);
        else if (estadoActual == 3) rgStatus.check(R.id.rbOutOfStock);

        btnUpdate.setOnClickListener(v -> {
            int nuevoEstado = 1;
            int checkedId = rgStatus.getCheckedRadioButtonId();
            if (checkedId == R.id.rbQuarantine) nuevoEstado = 2;
            else if (checkedId == R.id.rbOutOfStock) nuevoEstado = 3;

            int precioFinal = 0;
            int stockFinal = 0;
            try { precioFinal = Integer.parseInt(etPrice.getText().toString().trim()); } catch (NumberFormatException ignored) {}
            try { stockFinal = Integer.parseInt(etStock.getText().toString().trim()); } catch (NumberFormatException ignored) {}

            Planta plantaActualizada = new Planta(
                    idPlanta,
                    etCommonName.getText().toString().trim(),
                    etScientificName.getText().toString().trim(),
                    stockFinal,
                    precioFinal,
                    nuevoEstado,
                    urlImagenActual != null ? urlImagenActual : "",
                    spCategory.getSelectedItemPosition() + 1,
                    1
            );

            db.actualizarPlanta(plantaActualizada);
            Toast.makeText(this, "Especie actualizada", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Borrado Físico exclusivo para Rol 1 (Administración) al mantener presionado "Actualizar Especie"
        if (idRol == 1) {
            btnUpdate.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Eliminación Definitiva")
                        .setMessage("¿Eliminar '" + nombreActual + "' permanentemente de la base de datos?")
                        .setPositiveButton("Eliminar", (dialog, which) -> {
                            db.eliminarPlantaFisicamente(idPlanta);
                            Toast.makeText(this, "Eliminada definitivamente", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
                return true;
            });
        }
    }
}