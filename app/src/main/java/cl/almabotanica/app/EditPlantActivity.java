package cl.almabotanica.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class EditPlantActivity extends AppCompatActivity {

    private String urlImagenActual = "";
    private ImageView imgPlant;

    private final ActivityResultLauncher<String[]> cambiarImagenLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    urlImagenActual = uri.toString();
                    imgPlant.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_plant);

        Planta plantaRecibida = (Planta) getIntent().getSerializableExtra("planta");
        int idPlanta = plantaRecibida != null ? plantaRecibida.idPlanta : getIntent().getIntExtra("id_planta", 0);
        String firestoreId = plantaRecibida != null ? plantaRecibida.firestoreId : getIntent().getStringExtra("firestore_id");
        String nombreActual = plantaRecibida != null ? plantaRecibida.nombreComun : getIntent().getStringExtra("nombre_comun");
        String cientificoActual = plantaRecibida != null ? plantaRecibida.nombreCientifico : getIntent().getStringExtra("nombre_cientifico");
        int precioActual = plantaRecibida != null ? plantaRecibida.precio : getIntent().getIntExtra("precio", 0);
        int stockActual = plantaRecibida != null ? plantaRecibida.stock : getIntent().getIntExtra("stock", 0);
        int estadoActual = plantaRecibida != null ? plantaRecibida.estadoLogico : getIntent().getIntExtra("estado_logico", 1);
        int categoriaActual = plantaRecibida != null ? plantaRecibida.idCategoria : getIntent().getIntExtra("id_categoria", 1);
        int idUsuarioActual = plantaRecibida != null ? plantaRecibida.idUsuario : getIntent().getIntExtra("id_usuario", 1);
        urlImagenActual = plantaRecibida != null ? plantaRecibida.urlImagen : getIntent().getStringExtra("url_imagen");

        imgPlant = findViewById(R.id.imgPlant);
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

        imgPlant.setOnClickListener(v -> cambiarImagenLauncher.launch(new String[]{"image/*"}));

        String[] categorias = {"Planta de Interior", "Planta de Exterior", "Árboles", "Flor de Temporada", "Suculentas/Cactus"};
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categorias));
        spCategory.setSelection(Math.max(0, categoriaActual - 1));

        if (estadoActual == 1) rgStatus.check(R.id.rbAvailable);
        else if (estadoActual == 2) rgStatus.check(R.id.rbQuarantine);
        else if (estadoActual == 3) rgStatus.check(R.id.rbOutOfStock);

        btnUpdate.setOnClickListener(v -> {
            String nombreNuevo = etCommonName.getText().toString().trim();
            String cientificoNuevo = etScientificName.getText().toString().trim();

            if (nombreNuevo.isEmpty()) {
                Toast.makeText(this, "El nombre común no puede estar vacío", Toast.LENGTH_SHORT).show();
                return;
            }

            int precioFinal = 0;
            int stockFinal = 0;
            try {
                precioFinal = Integer.parseInt(etPrice.getText().toString().replace("$", "").replace(".", "").trim());
            } catch (NumberFormatException ignored) {}
            try {
                stockFinal = Integer.parseInt(etStock.getText().toString().replace("Unidades", "").trim());
            } catch (NumberFormatException ignored) {}

            if (precioFinal <= 0) {
                Toast.makeText(this, "El precio debe ser mayor a 0", Toast.LENGTH_SHORT).show();
                return;
            }

            btnUpdate.setEnabled(false);
            btnUpdate.setText("Actualizando...");

            int nuevoEstado = 1;
            int checkedId = rgStatus.getCheckedRadioButtonId();
            if (checkedId == R.id.rbQuarantine) nuevoEstado = 2;
            else if (checkedId == R.id.rbOutOfStock || stockFinal == 0) nuevoEstado = 3;

            Planta plantaActualizada = new Planta(
                    idPlanta,
                    nombreNuevo,
                    cientificoNuevo,
                    stockFinal,
                    precioFinal,
                    nuevoEstado,
                    urlImagenActual != null ? urlImagenActual : "",
                    spCategory.getSelectedItemPosition() + 1,
                    idUsuarioActual
            );
            plantaActualizada.firestoreId = firestoreId;

            Map<String, Object> updates = new HashMap<>();
            updates.put("nombreComun", plantaActualizada.nombreComun);
            updates.put("nombreCientifico", plantaActualizada.nombreCientifico);
            updates.put("stock", plantaActualizada.stock);
            updates.put("precio", plantaActualizada.precio);
            updates.put("estadoLogico", plantaActualizada.estadoLogico);
            updates.put("urlImagen", plantaActualizada.urlImagen);
            updates.put("idCategoria", plantaActualizada.idCategoria);

            if (firestoreId != null && !firestoreId.isEmpty()) {
                FirebaseFirestore.getInstance().collection("plantas")
                        .document(firestoreId)
                        .update(updates)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Especie actualizada en Firestore", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            btnUpdate.setEnabled(true);
                            btnUpdate.setText("Actualizar");
                            Toast.makeText(this, "Error al actualizar en Firestore", Toast.LENGTH_SHORT).show();
                        });
            } else {
                // Si no había docId, buscar por nombre o agregar como nuevo doc
                FirebaseFirestore.getInstance().collection("plantas")
                        .add(plantaActualizada)
                        .addOnSuccessListener(docRef -> {
                            docRef.update("firestoreId", docRef.getId());
                            Toast.makeText(this, "Especie actualizada en Firestore", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            btnUpdate.setEnabled(true);
                            btnUpdate.setText("Actualizar");
                            Toast.makeText(this, "Error al actualizar en Firestore", Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}
