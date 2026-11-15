package cl.almabotanica.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;

public class MainActivity extends Activity {

    private final int FONDO = Color.rgb(225, 239, 223);
    private final int VERDE_CLARO = Color.rgb(199, 229, 199);
    private final int VERDE = Color.rgb(82, 112, 85);
    private final int TEXTO = Color.rgb(42, 65, 45);

    private LinearLayout pantalla;
    private SharedPreferences preferencias;
    private ArrayList<Planta> plantas = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferencias = getSharedPreferences("AlmaBotanica", MODE_PRIVATE);
        cargarPlantas();
        mostrarLogin();
    }

    private void prepararPantalla(String titulo) {
        pantalla = new LinearLayout(this);
        pantalla.setOrientation(LinearLayout.VERTICAL);
        pantalla.setPadding(24, 24, 24, 24);
        pantalla.setBackgroundColor(FONDO);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout contenido = new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setGravity(Gravity.CENTER_HORIZONTAL);
        contenido.setPadding(18, 20, 18, 24);
        contenido.setBackgroundColor(VERDE_CLARO);

        TextView encabezado = new TextView(this);
        encabezado.setText("🌿 AlmaBotánica");
        encabezado.setTextColor(TEXTO);
        encabezado.setTextSize(27);
        encabezado.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        encabezado.setGravity(Gravity.CENTER);
        encabezado.setPadding(8, 12, 8, 24);
        contenido.addView(encabezado);

        TextView subtitulo = new TextView(this);
        subtitulo.setText(titulo);
        subtitulo.setTextColor(TEXTO);
        subtitulo.setTextSize(18);
        subtitulo.setGravity(Gravity.CENTER);
        subtitulo.setPadding(8, 0, 8, 18);
        contenido.addView(subtitulo);

        scroll.addView(contenido);
        pantalla.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT));
        setContentView(pantalla);
        pantalla = contenido;
    }

    private TextView texto(String valor, int tamano) {
        TextView t = new TextView(this);
        t.setText(valor);
        t.setTextSize(tamano);
        t.setTextColor(TEXTO);
        t.setPadding(6, 8, 6, 8);
        return t;
    }

    private EditText campo(String pista) {
        EditText e = new EditText(this);
        e.setHint(pista);
        e.setTextColor(TEXTO);
        e.setHintTextColor(Color.GRAY);
        e.setSingleLine(true);
        e.setTextSize(15);
        e.setPadding(14, 8, 14, 8);
        e.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 7, 0, 7);
        pantalla.addView(e, p);
        return e;
    }

    private Button boton(String nombre, Runnable accion) {
        Button b = new Button(this);
        b.setText(nombre);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(VERDE));
        b.setAllCaps(false);
        b.setTextSize(15);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 10, 0, 10);
        pantalla.addView(b, p);
        b.setOnClickListener(v -> accion.run());
        return b;
    }

    private void mostrarLogin() {
        prepararPantalla("Inicio de sesión");

        pantalla.addView(texto("Ingresa tus datos para continuar", 15));
        EditText usuario = campo("Usuario");
        EditText clave = campo("Contraseña");
        clave.setInputType(129);

        boton("Ingresar", () -> {
            String u = usuario.getText().toString().trim();
            String c = clave.getText().toString();

            // Usuario de demostración. Más adelante se puede reemplazar por usuarios reales.
            if (u.equals("admin") && c.equals("1234")) {
                mostrarMenu();
            } else {
                Toast.makeText(this,
                        "Usuario o contraseña incorrectos",
                        Toast.LENGTH_SHORT).show();
            }
        });

        pantalla.addView(texto("Acceso de prueba: admin / 1234", 13));
    }

    private void mostrarMenu() {
        prepararPantalla("Menú principal");
        boton("Ir al catálogo", this::mostrarCatalogo);
        boton("Administrar plantas", this::mostrarFormulario);
        boton("Reporte: plantas inactivas", this::mostrarInactivas);
        boton("Cerrar sesión", this::mostrarLogin);
    }

    private void mostrarCatalogo() {
        prepararPantalla("Catálogo de plantas");

        EditText buscador = campo("Buscar por nombre o especie...");
        Spinner filtro = new Spinner(this);
        String[] categorias = {
                "Todas",
                "Planta de Interior",
                "Planta de Exterior",
                "Árboles",
                "Flor de Temporada",
                "Suculentas/Cactus"
        };
        filtro.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categorias));
        pantalla.addView(filtro);

        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        pantalla.addView(lista);

        Runnable actualizar = () -> {
            lista.removeAllViews();
            String busqueda = buscador.getText().toString().toLowerCase();
            String categoria = filtro.getSelectedItem().toString();

            for (Planta p : plantas) {
                boolean coincideTexto =
                        p.nombre.toLowerCase().contains(busqueda)
                                || p.cientifico.toLowerCase().contains(busqueda);
                boolean coincideCategoria =
                        categoria.equals("Todas") || p.categoria.equals(categoria);

                if (coincideTexto && coincideCategoria) {
                    TextView item = texto(
                            "🌱 " + p.nombre
                                    + "\nNombre científico: " + p.cientifico
                                    + "\nPrecio: $" + p.precio
                                    + "\nStock: " + p.stock + " unidades"
                                    + "\nEstado: " + p.estado,
                            15);
                    item.setBackgroundColor(Color.WHITE);
                    item.setPadding(14, 14, 14, 14);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
                    lp.setMargins(0, 7, 0, 7);
                    lista.addView(item, lp);
                }
            }
            if (lista.getChildCount() == 0) {
                lista.addView(texto("No se encontraron plantas.", 15));
            }
        };

        buscador.addTextChangedListener(new SimpleWatcher(actualizar));
        filtro.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int pos, long id) {
                actualizar.run();
            }
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        actualizar.run();
        boton("Volver al menú", this::mostrarMenu);
    }

    private void mostrarFormulario() {
        prepararPantalla("Agregar nueva planta");

        EditText nombre = campo("Nombre común");
        EditText cientifico = campo("Nombre científico (opcional)");
        EditText precio = campo("Precio de venta (CLP)");
        precio.setInputType(2);
        EditText stock = campo("Stock inicial");
        stock.setInputType(2);

        Spinner categoria = new Spinner(this);
        String[] opciones = {
                "Planta de Interior",
                "Planta de Exterior",
                "Árboles",
                "Flor de Temporada",
                "Suculentas/Cactus"
        };
        categoria.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                opciones));
        pantalla.addView(texto("Categoría", 15));
        pantalla.addView(categoria);

        Spinner estado = new Spinner(this);
        String[] estados = {
                "Disponible",
                "En Cuarentena / Tratamiento",
                "Agotado Temporal"
        };
        estado.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                estados));
        pantalla.addView(texto("Estado de la planta", 15));
        pantalla.addView(estado);

        boton("Guardar especie", () -> {
            String n = nombre.getText().toString().trim();
            String pr = precio.getText().toString().trim();
            String st = stock.getText().toString().trim();

            if (n.isEmpty() || pr.isEmpty() || st.isEmpty()) {
                Toast.makeText(this,
                        "Completa nombre, precio y stock",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Planta nueva = new Planta(
                        n,
                        cientifico.getText().toString().trim(),
                        Integer.parseInt(pr),
                        Integer.parseInt(st),
                        categoria.getSelectedItem().toString(),
                        estado.getSelectedItem().toString());

                plantas.add(nueva);
                guardarPlantas();
                Toast.makeText(this,
                        "Planta guardada correctamente",
                        Toast.LENGTH_SHORT).show();
                mostrarMenu();

            } catch (NumberFormatException ex) {
                Toast.makeText(this,
                        "Precio y stock deben ser números",
                        Toast.LENGTH_SHORT).show();
            }
        });

        boton("Volver al menú", this::mostrarMenu);
    }

    private void mostrarInactivas() {
        prepararPantalla("Reporte de plantas inactivas");
        int cantidad = 0;

        for (Planta p : plantas) {
            if (!p.estado.equals("Disponible")) {
                cantidad++;
                pantalla.addView(texto(
                        "🌿 " + p.nombre
                                + "\nPrecio: $" + p.precio
                                + "\nStock: " + p.stock
                                + "\nEstado: " + p.estado,
                        15));
            }
        }

        if (cantidad == 0) {
            pantalla.addView(texto(
                    "No hay plantas inactivas registradas.",
                    15));
        }

        boton("Volver al menú", this::mostrarMenu);
    }

    private void guardarPlantas() {
        JSONArray arreglo = new JSONArray();

        try {
            for (Planta p : plantas) {
                JSONObject objeto = new JSONObject();
                objeto.put("nombre", p.nombre);
                objeto.put("cientifico", p.cientifico);
                objeto.put("precio", p.precio);
                objeto.put("stock", p.stock);
                objeto.put("categoria", p.categoria);
                objeto.put("estado", p.estado);
                arreglo.put(objeto);
            }

            preferencias.edit()
                    .putString("plantas", arreglo.toString())
                    .apply();

        } catch (Exception e) {
            Toast.makeText(this,
                    "No se pudieron guardar los datos",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarPlantas() {
        plantas.clear();
        String datos = preferencias.getString("plantas", "");

        if (datos.isEmpty()) {
            plantas.add(new Planta(
                    "Rosario",
                    "Curio Rowleyanus",
                    6990,
                    12,
                    "Planta de Interior",
                    "Disponible"));

            plantas.add(new Planta(
                    "Verónica Hebe",
                    "",
                    14990,
                    0,
                    "Planta de Exterior",
                    "Agotado Temporal"));

            plantas.add(new Planta(
                    "Árbol de Jade",
                    "Crassula ovata",
                    34990,
                    4,
                    "Suculentas/Cactus",
                    "Disponible"));

            guardarPlantas();
            return;
        }

        try {
            JSONArray arreglo = new JSONArray(datos);

            for (int i = 0; i < arreglo.length(); i++) {
                JSONObject o = arreglo.getJSONObject(i);

                plantas.add(new Planta(
                        o.optString("nombre"),
                        o.optString("cientifico"),
                        o.optInt("precio"),
                        o.optInt("stock"),
                        o.optString("categoria"),
                        o.optString("estado")));
            }
        } catch (Exception e) {
            Toast.makeText(this,
                    "Error al cargar las plantas",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private static class Planta {
        String nombre;
        String cientifico;
        int precio;
        int stock;
        String categoria;
        String estado;

        Planta(String nombre, String cientifico, int precio,
               int stock, String categoria, String estado) {
            this.nombre = nombre;
            this.cientifico = cientifico;
            this.precio = precio;
            this.stock = stock;
            this.categoria = categoria;
            this.estado = estado;
        }
    }

    private static class SimpleWatcher implements android.text.TextWatcher {
        private final Runnable accion;

        SimpleWatcher(Runnable accion) {
            this.accion = accion;
        }

        public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            accion.run();
        }
        public void afterTextChanged(android.text.Editable s) { }
    }
}
