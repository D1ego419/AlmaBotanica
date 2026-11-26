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
import com.google.firebase.firestore.ListenerRegistration;
import java.util.ArrayList;
import java.util.List;

public class CatalogActivity extends AppCompatActivity {

    private PlantAdapter adapter;
    private List<Planta> todasLasPlantas = new ArrayList<>();
    private ListenerRegistration firestoreListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalog);

        RecyclerView rvPlants = findViewById(R.id.rvPlants);
        EditText etSearch = findViewById(R.id.etSearch);
        rvPlants.setLayoutManager(new GridLayoutManager(this, 3));

        adapter = new PlantAdapter(new ArrayList<>(), planta -> {
            Intent intent = new Intent(this, PlantDetailActivity.class);
            intent.putExtra("planta", planta);
            startActivity(intent);
        });
        rvPlants.setAdapter(adapter);

        // Buscador en tiempo real por nombre común o científico
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                String texto = s.toString().toLowerCase().trim();
                List<Planta> filtradas = new ArrayList<>();
                for (Planta p : todasLasPlantas) {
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

        findViewById(R.id.chipInterior).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrarPorCategoria(1); });
        findViewById(R.id.chipExterior).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrarPorCategoria(2); });
        findViewById(R.id.chipArboles).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrarPorCategoria(3); });
        findViewById(R.id.chipFlor).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrarPorCategoria(4); });
        findViewById(R.id.chipSuculentas).setOnClickListener(v -> { animateButtonClick(v); actualizarEstiloChips((TextView) v); filtrarPorCategoria(5); });
        findViewById(R.id.chipTodas).setOnClickListener(v -> {
            animateButtonClick(v);
            actualizarEstiloChips((TextView) v);
            animateRecyclerView();
            adapter.actualizarLista(todasLasPlantas);
        });

        TextView chipDisponibles = findViewById(R.id.chipDisponibles);
        if (chipDisponibles != null) {
            chipDisponibles.setOnClickListener(v -> {
                animateButtonClick(v);
                actualizarEstiloChips((TextView) v);
                filtrarPorEstado(1);
            });
        }

        TextView chipCuarentena = findViewById(R.id.chipCuarentena);
        if (chipCuarentena != null) {
            chipCuarentena.setOnClickListener(v -> {
                animateButtonClick(v);
                actualizarEstiloChips((TextView) v);
                filtrarPorEstado(2);
            });
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        firestoreListener = FirebaseFirestore.getInstance().collection("plantas")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;

                    List<Planta> plantasCloud = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Planta p = doc.toObject(Planta.class);
                        if (p == null) p = new Planta();
                        p.firestoreId = doc.getId();
                        if (doc.contains("nombreComun")) p.nombreComun = doc.getString("nombreComun");
                        if (doc.contains("nombreCientifico")) p.nombreCientifico = doc.getString("nombreCientifico");
                        if (doc.contains("stock") && doc.getLong("stock") != null) p.stock = doc.getLong("stock").intValue();
                        if (doc.contains("precio") && doc.getLong("precio") != null) p.precio = doc.getLong("precio").intValue();
                        if (doc.contains("estadoLogico") && doc.getLong("estadoLogico") != null) p.estadoLogico = doc.getLong("estadoLogico").intValue();
                        if (doc.contains("urlImagen")) p.urlImagen = doc.getString("urlImagen");
                        if (doc.contains("idCategoria") && doc.getLong("idCategoria") != null) p.idCategoria = doc.getLong("idCategoria").intValue();
                        if (doc.contains("idUsuario") && doc.getLong("idUsuario") != null) p.idUsuario = doc.getLong("idUsuario").intValue();

                        plantasCloud.add(p);
                    }
                    todasLasPlantas = plantasCloud;
                    adapter.actualizarLista(todasLasPlantas);
                });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (firestoreListener != null) {
            firestoreListener.remove();
        }
    }

    private void filtrarPorCategoria(int idCat) {
        List<Planta> filtradas = new ArrayList<>();
        for (Planta p : todasLasPlantas) {
            if (p.idCategoria == idCat) {
                filtradas.add(p);
            }
        }
        animateRecyclerView();
        adapter.actualizarLista(filtradas);
    }

    private void filtrarPorEstado(int estadoBuscado) {
        List<Planta> filtradas = new ArrayList<>();
        for (Planta p : todasLasPlantas) {
            if (estadoBuscado == 1) {
                if (p.estadoLogico == 1 && p.stock > 0) {
                    filtradas.add(p);
                }
            } else if (p.estadoLogico == estadoBuscado) {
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
                findViewById(R.id.chipTodas),
                findViewById(R.id.chipDisponibles),
                findViewById(R.id.chipCuarentena)
        };
        for (TextView chip : chips) {
            if (chip == null) continue;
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
