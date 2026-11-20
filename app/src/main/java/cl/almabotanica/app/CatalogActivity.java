package cl.almabotanica.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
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
        SharedPreferences prefs = getSharedPreferences("SesionAlmaBotanica", MODE_PRIVATE);
        int idRol = prefs.getInt("id_rol", 3);

        RecyclerView rvPlants = findViewById(R.id.rvPlants);
        EditText etSearch = findViewById(R.id.etSearch);
        rvPlants.setLayoutManager(new GridLayoutManager(this, 3));

        adapter = new PlantAdapter(new ArrayList<>(), planta -> {
            if (idRol == 1 || idRol == 2) {
                Intent intent = new Intent(this, EditPlantActivity.class);
                intent.putExtra("id_planta", planta.idPlanta);
                intent.putExtra("nombre_comun", planta.nombreComun);
                intent.putExtra("nombre_cientifico", planta.nombreCientifico);
                intent.putExtra("precio", planta.precio);
                intent.putExtra("stock", planta.stock);
                intent.putExtra("estado_logico", planta.estadoLogico);
                intent.putExtra("id_categoria", planta.idCategoria);
                intent.putExtra("url_imagen", planta.urlImagen);
                startActivity(intent);
            } else {
                Toast.makeText(this, planta.nombreComun + " - Stock: " + planta.stock + " unid.", Toast.LENGTH_LONG).show();
            }
        });
        rvPlants.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                String texto = s.toString().toLowerCase().trim();
                List<Planta> filtradas = new ArrayList<>();
                for (Planta p : plantasDisponibles) {
                    if (p.nombreComun.toLowerCase().contains(texto) ||
                            p.nombreCientifico.toLowerCase().contains(texto)) {
                        filtradas.add(p);
                    }
                }
                adapter.actualizarLista(filtradas);
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        findViewById(R.id.chipInterior).setOnClickListener(v -> {
            animateButtonClick(v);
            actualizarEstiloChips((TextView) v);
            filtrar(1);
        });
        findViewById(R.id.chipExterior).setOnClickListener(v -> {
            animateButtonClick(v);
            actualizarEstiloChips((TextView) v);
            filtrar(2);
        });
        findViewById(R.id.chipArboles).setOnClickListener(v -> {
            animateButtonClick(v);
            actualizarEstiloChips((TextView) v);
            filtrar(3);
        });
        findViewById(R.id.chipFlor).setOnClickListener(v -> {
            animateButtonClick(v);
            actualizarEstiloChips((TextView) v);
            filtrar(4);
        });
        findViewById(R.id.chipSuculentas).setOnClickListener(v -> {
            animateButtonClick(v);
            actualizarEstiloChips((TextView) v);
            filtrar(5);
        });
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

        FirebaseFirestore.getInstance().collection("plantas")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        List<Planta> plantasCloud = queryDocumentSnapshots.toObjects(Planta.class);
                        if (plantasCloud != null && !plantasCloud.isEmpty()) {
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
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).withEndAction(() -> {
            view.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
        }).start();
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