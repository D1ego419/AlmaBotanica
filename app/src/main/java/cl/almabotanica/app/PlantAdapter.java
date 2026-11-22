package cl.almabotanica.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class PlantAdapter extends RecyclerView.Adapter<PlantAdapter.PlantViewHolder> {

    public interface OnPlantClickListener {
        void onPlantClick(Planta planta);
    }

    private List<Planta> listaPlantas;
    private final OnPlantClickListener listener;

    public PlantAdapter(List<Planta> listaPlantas, OnPlantClickListener listener) {
        this.listaPlantas = listaPlantas;
        this.listener = listener;
    }

    public static class PlantViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPlant;
        TextView tvName, tvPrice;

        public PlantViewHolder(View view) {
            super(view);
            imgPlant = view.findViewById(R.id.imgPlant);
            tvName = view.findViewById(R.id.tvPlantName);
            tvPrice = view.findViewById(R.id.tvPlantPrice);
        }
    }

    @NonNull
    @Override
    public PlantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_plant, parent, false);
        return new PlantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlantViewHolder holder, int position) {
        Planta planta = listaPlantas.get(position);

        SpannableStringBuilder nombreCompleto = new SpannableStringBuilder(planta.nombreComun);
        if (planta.nombreCientifico != null && !planta.nombreCientifico.trim().isEmpty()) {
            int inicioCientifico = nombreCompleto.length();
            nombreCompleto.append("\n").append(planta.nombreCientifico);
            nombreCompleto.setSpan(new StyleSpan(Typeface.ITALIC), inicioCientifico, nombreCompleto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            nombreCompleto.setSpan(new RelativeSizeSpan(0.82f), inicioCientifico, nombreCompleto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            nombreCompleto.setSpan(new ForegroundColorSpan(Color.parseColor("#5A6B5A")), inicioCientifico, nombreCompleto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        holder.tvName.setText(nombreCompleto);

        NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
        String precioStr = formatoCLP.format(planta.precio);

        String etiquetaEstado;
        int colorEstado;
        if (planta.estadoLogico == 2) {
            etiquetaEstado = "\n● En Cuarentena";
            colorEstado = Color.parseColor("#E65100");
            holder.itemView.setAlpha(0.85f);
        } else if (planta.estadoLogico == 1 && planta.stock > 0) {
            etiquetaEstado = "\n● Disponible (" + planta.stock + ")";
            colorEstado = Color.parseColor("#2E7D32");
            holder.itemView.setAlpha(1.0f);
        } else {
            etiquetaEstado = "\n● Agotado";
            colorEstado = Color.parseColor("#C62828");
            holder.itemView.setAlpha(0.75f);
        }

        SpannableStringBuilder precioYEstado = new SpannableStringBuilder(precioStr + etiquetaEstado);
        int inicioEstado = precioStr.length();
        precioYEstado.setSpan(new RelativeSizeSpan(0.80f), inicioEstado, precioYEstado.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        precioYEstado.setSpan(new StyleSpan(Typeface.BOLD), inicioEstado, precioYEstado.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        precioYEstado.setSpan(new ForegroundColorSpan(colorEstado), inicioEstado, precioYEstado.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        holder.tvPrice.setText(precioYEstado);

        if (planta.urlImagen != null && !planta.urlImagen.isEmpty()) {
            try {
                holder.imgPlant.setImageURI(Uri.parse(planta.urlImagen));
            } catch (Exception e) {
                setPlantImageDefault(holder.imgPlant, planta.nombreComun);
            }
        } else {
            setPlantImageDefault(holder.imgPlant, planta.nombreComun);
        }

        holder.itemView.setOnClickListener(v -> listener.onPlantClick(planta));
    }

    private void setPlantImageDefault(ImageView imageView, String nombre) {
        String lower = nombre != null ? nombre.toLowerCase() : "";
        if (lower.contains("monstera") || lower.contains("cardenal")) {
            imageView.setImageResource(R.drawable.ma);
        } else {
            imageView.setImageResource(R.drawable.ros);
        }
    }

    @Override
    public int getItemCount() {
        return listaPlantas.size();
    }

    public void actualizarLista(List<Planta> nuevaLista) {
        this.listaPlantas = nuevaLista;
        notifyDataSetChanged();
    }
}