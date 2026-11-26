package cl.almabotanica.app;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class ReportInactivePlantsActivity extends AppCompatActivity {

    private InactivePlantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_inactive_plants);

        RecyclerView rvInactive = findViewById(R.id.rvInactivePlants);
        rvInactive.setLayoutManager(new GridLayoutManager(this, 2));

        adapter = new InactivePlantAdapter(new ArrayList<>(), planta -> {
            Intent intent = new Intent(this, EditPlantActivity.class);
            intent.putExtra("planta", planta);
            startActivity(intent);
        });
        rvInactive.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPlantasInactivas();
    }

    private void cargarPlantasInactivas() {
        FirebaseFirestore.getInstance().collection("plantas")
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<Planta> inactivasCloud = new ArrayList<>();
                    if (snapshots != null && !snapshots.isEmpty()) {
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

                            // Filtrar solo las inactivas (estadoLogico != 1 o stock <= 0)
                            if (p.estadoLogico != 1 || p.stock <= 0) {
                                inactivasCloud.add(p);
                            }
                        }
                    }
                    adapter.actualizarLista(inactivasCloud);
                });
    }
}
