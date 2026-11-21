package cl.almabotanica.app;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class CatalogActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private PlantAdapter adapter;
    private List<Planta> plantasDisponibles = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalog);

        db = new DatabaseHelper(this);

        RecyclerView rvPlants = findViewById(R.id.rvPlants);
        EditText etSearch = findViewById(R.id.etSearch);
        rvPlants.setLayoutManager(new GridLayoutManager(this, 3));

        // Al tocar cualquier planta se abre Layout Detalle (pág. 24 del informe)
        adapter = new PlantAdapter(new ArrayList<>(), planta -> {
            Intent intent = new Intent(this, PlantDetailActivity.class);
            intent.putExtra("planta", planta);
            startActivity(intent);
        });
        rvPlants.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                String texto = s.toString().toLowerCase().trim();
                List<Planta> filtradas = new ArrayList<>();
                for (Planta p : plantasDisponibles) {
                    String comun = p.nombreComun != null ? p.nombreComun.toLowerCase() : "";
                    String cient = p.nombreCientifico != null ? p.nombreCientifico.toLowerCase() : "";
                    if (comun.contains(texto) || cient.contains(texto)) {
                        filtradas.add(p);
                    }
                }
                adapter.actualizarLista(filtradas);
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        findViewById(R.id.chipInterior).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrar(1); });
        findViewById(R.id.chipExterior).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrar(2); });
        findViewById(R.id.chipArboles).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrar(3); });
        findViewById(R.id.chipFlor).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrar(4); });
        findViewById(R.id.chipSuculentas).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrar(5); });
        findViewById(R.id.chipTodas).setOnClickListener(v -> {
            animateButtonClick(v);
            actualizarEstiloChips((TextView) v);
            animateRecyclerView();
            adapter.actualizarLista(plantasDisponibles);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        plantasDisponibles = db.obtenerPlantas(true);
        adapter.actualizarLista(plantasDisponibles);

        // Sincronización en tiempo real solo con plantas ACTIVAS (estadoLogico == 1)
        FirebaseFirestore.getInstance().collection("plantas")
                .whereEqualTo("estadoLogico", 1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        List<Planta> plantasCloud = new ArrayList<>();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Planta p = doc.toObject(Planta.class);
                            if (p != null) {
                                p.firestoreId = doc.getId();
                                plantasCloud.add(p);
                            }
                        }
                        if (!plantasCloud.isEmpty()) {
                            plantasDisponibles = plantasCloud;
                            adapter.actualizarLista(plantasDisponibles);
                        }
                    }
                });
    }

    private void filtrar(int idCat) {
        List<Planta> filtradas = new ArrayList<>();
        for (Planta p : plantasDisponibles) {
            if (p.idCategoria == idCat) {
                filtradas.add(p);
            }
        }
        animateRecyclerView();
        adapter.actualizarLista(filtradas);
    }

    private void animateButtonClick(View view) {
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).withEndAction(() ->
                view.animate().scaleX(1f).scaleY(1f).setDuration(80).start()).start();
    }

    private void actualizarEstiloChips(TextView chipActivo) {
        TextView[] chips = {
                findViewById(R.id.chipExterior),
                findViewById(R.id.chipInterior),
                findViewById(R.id.chipArboles),
                findViewById(R.id.chipFlor),
                findViewById(R.id.chipSuculentas),
                findViewById(R.id.chipTodas)
        };
        for (TextView chip : chips) {
            if (chip == chipActivo) {
                chip.setBackgroundResource(R.drawable.bg_menu_button);
                chip.setTextColor(Color.WHITE);
                chip.setTypeface(null, Typeface.BOLD);
            } else {
                chip.setBackgroundResource(R.drawable.bg_input);
                chip.setTextColor(Color.parseColor("#2D3B2D"));
                chip.setTypeface(null, Typeface.NORMAL);
            }
        }
    }

    private void animateRecyclerView() {
        RecyclerView rvPlants = findViewById(R.id.rvPlants);
        rvPlants.setAlpha(0.2f);
        rvPlants.animate().alpha(1f).setDuration(300).start();
    }
}