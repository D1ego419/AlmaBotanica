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
            intent.putExtra("planta", planta);
            startActivity(intent);
        });
        rvInactive.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.actualizarLista(db.obtenerPlantas(false));

        FirebaseFirestore.getInstance().collection("plantas")
                .whereNotEqualTo("estadoLogico", 1)
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (!snapshots.isEmpty()) {
                        List<Planta> inactivasCloud = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Planta p = doc.toObject(Planta.class);
                            if (p != null) {
                                p.firestoreId = doc.getId();
                                inactivasCloud.add(p);
                            }
                        }
                        if (!inactivasCloud.isEmpty()) {
                            adapter.actualizarLista(inactivasCloud);
                        }
                    }
                });
    }
}