package cl.almabotanica.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddPlantActivity extends AppCompatActivity {

    private String imagenUriSeleccionada = "";

    private final ActivityResultLauncher<String[]> seleccionarImagenLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    imagenUriSeleccionada = uri.toString();
                    ImageView ivPreview = findViewById(R.id.ivPreview);
                    ivPreview.setImageURI(uri);
                    findViewById(R.id.tvUploadHint).setVisibility(View.GONE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_plant);

        DatabaseHelper db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("SesionAlmaBotanica", MODE_PRIVATE);
        int idUsuarioActual = prefs.getInt("id_usuario", 1);

        FrameLayout btnUploadImage = findViewById(R.id.btnUploadImage);
        EditText etCommonName = findViewById(R.id.etCommonName);
        EditText etScientificName = findViewById(R.id.etScientificName);
        EditText etPrice = findViewById(R.id.etPrice);
        EditText etStock = findViewById(R.id.etStock);
        Spinner spCategory = findViewById(R.id.spCategory);
        RadioGroup rgStatus = findViewById(R.id.rgStatus);
        Button btnSave = findViewById(R.id.btnSave);

        String[] categorias = {"Planta de Interior", "Planta de Exterior", "Árboles", "Flor de Temporada", "Suculentas/Cactus"};
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categorias));

        btnUploadImage.setOnClickListener(v -> seleccionarImagenLauncher.launch(new String[]{"image/*"}));

        btnSave.setOnClickListener(v -> {
            String nombre = etCommonName.getText().toString().trim();
            String cientifico = etScientificName.getText().toString().trim();
            String precioStr = etPrice.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();

            if (nombre.isEmpty() || precioStr.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "Complete nombre, precio y stock", Toast.LENGTH_SHORT).show();
                return;
            }

            int estadoLogico = 1;
            int checkedId = rgStatus.getCheckedRadioButtonId();
            if (checkedId == R.id.rbQuarantine) estadoLogico = 2;
            else if (checkedId == R.id.rbOutOfStock) estadoLogico = 3;

            Planta nuevaPlanta = new Planta(
                    0,
                    nombre,
                    cientifico,
                    Integer.parseInt(stockStr),
                    Integer.parseInt(precioStr),
                    estadoLogico,
                    imagenUriSeleccionada,
                    spCategory.getSelectedItemPosition() + 1,
                    idUsuarioActual
            );

            if (db.insertarPlanta(nuevaPlanta) > 0) {
                FirebaseFirestore.getInstance().collection("plantas")
                        .add(nuevaPlanta)
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(this, "Especie guardada en la nube y local", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Guardado local OK", Toast.LENGTH_SHORT).show();
                            finish();
                        });
            } else {
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            }
        });
    }
}