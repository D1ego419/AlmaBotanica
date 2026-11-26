package cl.almabotanica.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageUsersActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private EditText etUserRut, etUserName, etUserPassword;
    private Spinner spUserRole;
    private final List<Usuario> listaUsuarios = new ArrayList<>();
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        firestore = FirebaseFirestore.getInstance();

        etUserRut = findViewById(R.id.etUserRut);
        etUserName = findViewById(R.id.etUserName);
        etUserPassword = findViewById(R.id.etUserPassword);
        spUserRole = findViewById(R.id.spUserRole);
        Button btnSaveUser = findViewById(R.id.btnSaveUser);
        RecyclerView rvUsers = findViewById(R.id.rvUsers);

        String[] roles = {"Área de Cultivo", "Área de Ventas", "Administración"};
        spUserRole.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles));

        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter();
        rvUsers.setAdapter(adapter);

        btnSaveUser.setOnClickListener(v -> guardarUsuario());
        cargarUsuarios();
    }

    private void guardarUsuario() {
        String rut = formatearRut(etUserRut.getText().toString().trim());
        String nombre = etUserName.getText().toString().trim();
        String pass = etUserPassword.getText().toString().trim();

        if (rut.isEmpty() || nombre.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Complete RUT, nombre y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        String rolStr = spUserRole.getSelectedItem().toString();
        int idRol = rolStr.equals("Administración") ? 1 : rolStr.equals("Área de Cultivo") ? 2 : 3;

        Map<String, Object> data = new HashMap<>();
        data.put("rut", rut);
        data.put("nombre", nombre);
        data.put("contrasena", pass);
        data.put("idRol", idRol);
        data.put("id_rol", idRol);
        data.put("nombre_rol", rolStr);
        data.put("activo", true);

        firestore.collection("usuarios").document(rut).set(data)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Usuario guardado en Firestore", Toast.LENGTH_SHORT).show();
                    etUserRut.setText("");
                    etUserName.setText("");
                    etUserPassword.setText("");
                    cargarUsuarios();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al guardar en Firestore", Toast.LENGTH_SHORT).show());
    }

    private void cargarUsuarios() {
        firestore.collection("usuarios").get().addOnSuccessListener(snapshots -> {
            listaUsuarios.clear();
            if (snapshots != null && !snapshots.isEmpty()) {
                for (DocumentSnapshot doc : snapshots.getDocuments()) {
                    String rut = doc.getString("rut");
                    String nombre = doc.getString("nombre");
                    String pass = doc.getString("contrasena");
                    Long rolLong = doc.getLong("idRol");
                    if (rolLong == null) rolLong = doc.getLong("id_rol");
                    Boolean activo = doc.getBoolean("activo");
                    if (rut != null && nombre != null) {
                        Usuario u = new Usuario(0, rut, nombre, pass != null ? pass : "123456", rolLong != null ? rolLong.intValue() : 3);
                        u.firestoreId = doc.getId();
                        u.activo = activo == null || activo;
                        listaUsuarios.add(u);
                    }
                }
            }
            adapter.notifyDataSetChanged();
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error al cargar usuarios de Firestore", Toast.LENGTH_SHORT).show()
        );
    }

    private void mostrarOpciones(Usuario u) {
        String[] opciones = {
                "Asignar rol: Administración",
                "Asignar rol: Área de Cultivo",
                "Asignar rol: Área de Ventas",
                u.activo ? "Revocar acceso" : "Reactivar acceso"
        };
        new AlertDialog.Builder(this)
                .setTitle(u.nombre + " (" + u.rut + ")")
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) u.idRol = 1;
                    else if (which == 1) u.idRol = 2;
                    else if (which == 2) u.idRol = 3;
                    else u.activo = !u.activo;

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("idRol", u.idRol);
                    updates.put("id_rol", u.idRol);
                    updates.put("nombre_rol", u.getNombreRol());
                    updates.put("activo", u.activo);
                    firestore.collection("usuarios").document(u.rut).update(updates)
                            .addOnSuccessListener(aVoid -> {
                                cargarUsuarios();
                                Toast.makeText(this, "Usuario actualizado", Toast.LENGTH_SHORT).show();
                            });
                }).show();
    }

    private String formatearRut(String rut) {
        String limpio = rut.replace(".", "").replace("-", "").toUpperCase();
        if (limpio.length() > 1) {
            return limpio.substring(0, limpio.length() - 1) + "-" + limpio.substring(limpio.length() - 1);
        }
        return rut;
    }

    private class UserAdapter extends RecyclerView.Adapter<UserAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            v.setBackgroundResource(R.drawable.bg_input_white);
            RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 10);
            v.setLayoutParams(lp);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Usuario u = listaUsuarios.get(position);
            holder.t1.setText(u.nombre + " • " + u.rut);
            holder.t2.setText(u.getNombreRol() + (u.activo ? " (Activo)" : " (Revocado)"));
            holder.itemView.setOnClickListener(v -> mostrarOpciones(u));
        }

        @Override
        public int getItemCount() { return listaUsuarios.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView t1, t2;
            VH(View v) {
                super(v);
                t1 = v.findViewById(android.R.id.text1);
                t2 = v.findViewById(android.R.id.text2);
            }
        }
    }
}
