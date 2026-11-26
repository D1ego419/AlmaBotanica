package cl.almabotanica.app;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PlantDetailActivity extends AppCompatActivity {

    private Planta planta;
    private TextView tvStock, tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plant_detail);

        SharedPreferences prefs = getSharedPreferences("SesionAlmaBotanica", MODE_PRIVATE);
        int idRol = prefs.getInt("id_rol", 3);

        planta = (Planta) getIntent().getSerializableExtra("planta");
        if (planta == null) {
            finish();
            return;
        }

        ImageView ivDetailPlant = findViewById(R.id.ivDetailPlant);
        TextView tvCommon = findViewById(R.id.tvDetailCommonName);
        TextView tvScientific = findViewById(R.id.tvDetailScientificName);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        tvStock = findViewById(R.id.tvDetailStock);
        tvStatus = findViewById(R.id.tvDetailStatus);

        Button btnCopyShare = findViewById(R.id.btnCopyShareSales);
        Button btnGoToEdit = findViewById(R.id.btnGoToEdit);
        Button btnDeletePhysical = findViewById(R.id.btnDeletePhysical);

        NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

        tvCommon.setText(planta.nombreComun);
        tvScientific.setText(planta.nombreCientifico != null && !planta.nombreCientifico.isEmpty()
                ? planta.nombreCientifico : "Sin nombre científico");
        tvCategory.setText("Categoría: " + planta.getNombreCategoria());
        tvPrice.setText("Precio: " + formatoCLP.format(planta.precio));
        actualizarVistaStockYEstado();

        if (planta.urlImagen != null && !planta.urlImagen.isEmpty()) {
            try {
                ivDetailPlant.setImageURI(Uri.parse(planta.urlImagen));
            } catch (Exception ignored) {}
        }

        if (idRol == 3) {
            btnGoToEdit.setVisibility(View.GONE);
            btnDeletePhysical.setVisibility(View.GONE);
        } else if (idRol == 2) {
            btnGoToEdit.setVisibility(View.VISIBLE);
            btnDeletePhysical.setVisibility(View.GONE);
        } else if (idRol == 1) {
            btnGoToEdit.setVisibility(View.VISIBLE);
            btnDeletePhysical.setVisibility(View.VISIBLE);
        }

        if (idRol == 1 || idRol == 2) {
            tvStock.setOnClickListener(v -> mostrarDialogoActualizarStock());
            tvStatus.setOnClickListener(v -> mostrarDialogoCambiarEstado());
        }

        btnCopyShare.setOnClickListener(v -> {
            String ficha = "🌿 *" + planta.nombreComun + "* (" + planta.nombreCientifico + ")\n"
                    + "💰 Precio: " + formatoCLP.format(planta.precio) + "\n"
                    + "📦 Stock disponible: " + planta.stock + " unid.\n"
                    + "📍 Vivero Alma de Jardín (@almadejardin_)";
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("Ficha AlmaBotánica", ficha));
            Toast.makeText(this, "Ficha copiada para WhatsApp / Instagram", Toast.LENGTH_SHORT).show();
        });

        btnGoToEdit.setOnClickListener(v -> {
            Intent editIntent = new Intent(this, EditPlantActivity.class);
            editIntent.putExtra("planta", planta);
            startActivity(editIntent);
            finish();
        });

        btnDeletePhysical.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Borrado Físico")
                    .setMessage("¿Eliminar definitivamente '" + planta.nombreComun + "' de la base de datos? Esta acción es irreversible.")
                    .setPositiveButton("Eliminar Definitivamente", (dialog, which) -> {
                        if (planta.firestoreId != null && !planta.firestoreId.isEmpty()) {
                            FirebaseFirestore.getInstance().collection("plantas")
                                    .document(planta.firestoreId)
                                    .delete()
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(this, "Especie eliminada definitivamente", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Error al eliminar en Firestore", Toast.LENGTH_SHORT).show()
                                    );
                        } else {
                            Toast.makeText(this, "Especie no tiene ID de Firestore", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    private void actualizarVistaStockYEstado() {
        tvStock.setText("Stock disponible: " + planta.stock + " unidades (tocar para ajustar)");
        tvStatus.setText("Estado: " + planta.getNombreEstado() + " (tocar para cambiar)");
    }

    private void mostrarDialogoActualizarStock() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(planta.stock));
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
                .setTitle("Actualizar Existencias")
                .setMessage("Ingrese la nueva cantidad de unidades disponibles:")
                .setView(input)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String valor = input.getText().toString().trim();
                    if (valor.isEmpty()) return;

                    int nuevoStock = Integer.parseInt(valor);
                    planta.stock = nuevoStock;

                    if (planta.estadoLogico != 2) {
                        planta.estadoLogico = (nuevoStock <= 0) ? 3 : 1;
                    }

                    sincronizarCambiosEnNube("Existencias actualizadas a " + nuevoStock);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoCambiarEstado() {
        String[] estados = {
                "1. Disponible",
                "2. En Cuarentena / Tratamiento",
                "3. Agotado Temporal"
        };

        new AlertDialog.Builder(this)
                .setTitle("Cambiar Estado de la Planta")
                .setItems(estados, (dialog, which) -> {
                    int nuevoEstado = which + 1;
                    if (nuevoEstado == 1 && planta.stock <= 0) {
                        Toast.makeText(this, "No puede marcarse Disponible con stock 0. Ajuste el stock primero.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    planta.estadoLogico = nuevoEstado;
                    sincronizarCambiosEnNube("Estado cambiado a: " + planta.getNombreEstado());
                })
                .show();
    }

    private void sincronizarCambiosEnNube(String mensajeExito) {
        actualizarVistaStockYEstado();

        if (planta.firestoreId != null && !planta.firestoreId.isEmpty()) {
            Map<String, Object> updates = new HashMap<>();
            updates.put("stock", planta.stock);
            updates.put("estadoLogico", planta.estadoLogico);

            FirebaseFirestore.getInstance().collection("plantas")
                    .document(planta.firestoreId)
                    .update(updates)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(this, mensajeExito, Toast.LENGTH_SHORT).show()
                    );
        } else {
            Toast.makeText(this, mensajeExito, Toast.LENGTH_SHORT).show();
        }
    }
}
