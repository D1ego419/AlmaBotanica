package cl.almabotanica.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import java.io.File;
import java.io.IOException;

public class AddPlantActivity extends AppCompatActivity {

    private String imagenUriSeleccionada = "";
    private Uri tempCameraUri;
    private ImageView ivPreview;
    private TextView tvUploadHint;

    private final ActivityResultLauncher<String[]> seleccionarImagenLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    imagenUriSeleccionada = uri.toString();
                    ivPreview.setImageURI(uri);
                    tvUploadHint.setVisibility(View.GONE);
                }
            });

    private final ActivityResultLauncher<Uri> tomarFotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && tempCameraUri != null) {
                    imagenUriSeleccionada = tempCameraUri.toString();
                    ivPreview.setImageURI(tempCameraUri);
                    tvUploadHint.setVisibility(View.GONE);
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
        ivPreview = findViewById(R.id.ivPreview);
        tvUploadHint = findViewById(R.id.tvUploadHint);
        EditText etCommonName = findViewById(R.id.etCommonName);
        EditText etScientificName = findViewById(R.id.etScientificName);
        EditText etPrice = findViewById(R.id.etPrice);
        EditText etStock = findViewById(R.id.etStock);
        Spinner spCategory = findViewById(R.id.spCategory);
        RadioGroup rgStatus = findViewById(R.id.rgStatus);
        Button btnSave = findViewById(R.id.btnSave);

        String[] categorias = {"Planta de Interior", "Planta de Exterior", "Árboles", "Flor de Temporada", "Suculentas/Cactus"};
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categorias));

        btnUploadImage.setOnClickListener(v -> {
            String[] opciones = {"Tomar fotografía con cámara", "Seleccionar desde galería"};
            new AlertDialog.Builder(this)
                    .setTitle("Fotografía de la Especie")
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) {
                            abrirCamara();
                        } else {
                            seleccionarImagenLauncher.launch(new String[]{"image/*"});
                        }
                    }).show();
        });

        btnSave.setOnClickListener(v -> {
            String nombre = etCommonName.getText().toString().trim();
            String cientifico = etScientificName.getText().toString().trim();
            String precioStr = etPrice.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();

            if (nombre.isEmpty() || cientifico.isEmpty() || precioStr.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "Complete nombre común, científico, precio y stock", Toast.LENGTH_SHORT).show();
                return;
            }

            int precio = Integer.parseInt(precioStr);
            int stock = Integer.parseInt(stockStr);
            if (precio <= 0) {
                Toast.makeText(this, "El precio debe ser mayor a 0", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSave.setEnabled(false);
            btnSave.setText("Guardando...");

            int estadoLogico = 1;
            int checkedId = rgStatus.getCheckedRadioButtonId();
            if (checkedId == R.id.rbQuarantine) estadoLogico = 2;
            else if (checkedId == R.id.rbOutOfStock || stock == 0) estadoLogico = 3;

            Planta nuevaPlanta = new Planta(
                    0,
                    nombre,
                    cientifico,
                    stock,
                    precio,
                    estadoLogico,
                    imagenUriSeleccionada,
                    spCategory.getSelectedItemPosition() + 1,
                    idUsuarioActual
            );

            long idGenerado = db.insertarPlanta(nuevaPlanta);
            if (idGenerado > 0) {
                nuevaPlanta.idPlanta = (int) idGenerado;
                FirebaseFirestore.getInstance().collection("plantas")
                        .add(nuevaPlanta)
                        .addOnSuccessListener(docRef -> {
                            db.actualizarFirestoreId((int) idGenerado, docRef.getId());
                            docRef.update("firestoreId", docRef.getId());
                            Toast.makeText(this, "Especie registrada en la nube y local", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Guardado localmente (sin red)", Toast.LENGTH_SHORT).show();
                            finish();
                        });
            } else {
                btnSave.setEnabled(true);
                btnSave.setText("Guardar");
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void abrirCamara() {
        try {
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File fotoFile = File.createTempFile("planta_" + System.currentTimeMillis(), ".jpg", storageDir);
            tempCameraUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", fotoFile);
            tomarFotoLauncher.launch(tempCameraUri);
        } catch (IOException e) {
            Toast.makeText(this, "No se pudo abrir la cámara", Toast.LENGTH_SHORT).show();
        }
    }
}