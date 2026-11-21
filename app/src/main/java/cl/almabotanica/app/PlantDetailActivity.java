package cl.almabotanica.app;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.NumberFormat;
import java.util.Locale;

public class PlantDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plant_detail);

        DatabaseHelper db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("SesionAlmaBotanica", MODE_PRIVATE);
        int idRol = prefs.getInt("id_rol", 3);

        Planta planta = (Planta) getIntent().getSerializableExtra("planta");
        if (planta == null) {
            finish();
            return;
        }

        ImageView ivDetailPlant = findViewById(R.id.ivDetailPlant);
        TextView tvCommon = findViewById(R.id.tvDetailCommonName);
        TextView tvScientific = findViewById(R.id.tvDetailScientificName);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvStock = findViewById(R.id.tvDetailStock);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);

        Button btnCopyShare = findViewById(R.id.btnCopyShareSales);
        Button btnGoToEdit = findViewById(R.id.btnGoToEdit);
        Button btnDeletePhysical = findViewById(R.id.btnDeletePhysical);

        NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

        tvCommon.setText(planta.nombreComun);
        tvScientific.setText(planta.nombreCientifico != null && !planta.nombreCientifico.isEmpty()
                ? planta.nombreCientifico : "Sin nombre científico");
        tvCategory.setText("Categoría: " + planta.getNombreCategoria());
        tvPrice.setText("Precio: " + formatoCLP.format(planta.precio));
        tvStock.setText("Stock disponible: " + planta.stock + " unidades");
        tvStatus.setText("Estado: " + planta.getNombreEstado());

        if (planta.urlImagen != null && !planta.urlImagen.isEmpty()) {
            try {
                ivDetailPlant.setImageURI(Uri.parse(planta.urlImagen));
            } catch (Exception ignored) {}
        }

        // Restricción de interfaz por rol (RFP-02 / CU-06)
        if (idRol == 3) { // Ventas: solo consulta y copia ficha
            btnGoToEdit.setVisibility(View.GONE);
            btnDeletePhysical.setVisibility(View.GONE);
        } else if (idRol == 2) { // Cultivo: edita y hace borrado lógico, no físico
            btnGoToEdit.setVisibility(View.VISIBLE);
            btnDeletePhysical.setVisibility(View.GONE);
        } else if (idRol == 1) { // Administración: acceso total + borrado físico
            btnGoToEdit.setVisibility(View.VISIBLE);
            btnDeletePhysical.setVisibility(View.VISIBLE);
        }

        // RNFE-01: Copiar ficha formateada para WhatsApp / Instagram
        btnCopyShare.setOnClickListener(v -> {
            String ficha = "🌿 *" + planta.nombreComun + "*\n"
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

        // CU-06: Borrado físico irreversible exclusivo para Administración
        btnDeletePhysical.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Borrado Físico")
                    .setMessage("¿Eliminar definitivamente '" + planta.nombreComun + "' de la base de datos? Esta acción es irreversible.")
                    .setPositiveButton("Eliminar Definitivamente", (dialog, which) -> {
                        db.eliminarPlantaFisicamente(planta.idPlanta, planta.firestoreId);
                        if (planta.firestoreId != null && !planta.firestoreId.isEmpty()) {
                            FirebaseFirestore.getInstance().collection("plantas")
                                    .document(planta.firestoreId)
                                    .delete();
                        }
                        Toast.makeText(this, "Especie eliminada definitivamente", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }
}