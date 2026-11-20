package cl.almabotanica.app;

import android.net.Uri;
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
        holder.tvName.setText(planta.nombreComun);

        NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
        holder.tvPrice.setText(formatoCLP.format(planta.precio));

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