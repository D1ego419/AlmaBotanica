package cl.almabotanica.app;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class ReportInactivePlantsActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private InactivePlantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_inactive_plants);

        db = new DatabaseHelper(this);
        RecyclerView rvInactive = findViewById(R.id.rvInactivePlants);
        rvInactive.setLayoutManager(new GridLayoutManager(this, 2));

        adapter = new InactivePlantAdapter(new ArrayList<>(), planta -> {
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
        });
        rvInactive.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.actualizarLista(db.obtenerPlantas(false));
    }
}