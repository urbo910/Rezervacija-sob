package com.example.rezervacijahotela;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter za prikaz seznama sob v RecyclerView.
 * Povezuje podatke o sobah z grafičnim vmesnikom (XML) in upravlja akcije uporabnika.
 */
public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private List<Room> rooms; // Seznam sob za prikaz
    private final OnRoomActionListener listener; // Poslušalec za interakcije (rezerviraj, uredi, izbriši)
    private final String userRole; // Vloga uporabnika (admin/user)

    /**
     * Vmesnik za obdelavo klikov na gumbe v posamezni vrstici seznama.
     */
    public interface OnRoomActionListener {
        void onReserve(Room room);
        void onEdit(Room room);
        void onDelete(Room room);
    }

    /**
     * Konstruktor adapterja.
     */
    public RoomAdapter(List<Room> rooms, String userRole, OnRoomActionListener listener) {
        this.rooms = rooms;
        this.userRole = userRole;
        this.listener = listener;
    }

    /**
     * Posodobi seznam sob in osveži prikaz.
     */
    public void updateData(List<Room> newRooms) {
        this.rooms = newRooms;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Priprava grafičnega elementa vrstice
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = rooms.get(position);
        
        // Nastavitev podatkov v elemente vrstice
        holder.tvRoomNumber.setText(room.getRoomNumber());
        holder.tvRoomType.setText(room.getRoomType());
        
        String priceText = holder.itemView.getContext().getString(R.string.price_info_format, room.getPrice());
        holder.tvPrice.setText(priceText);
        
        // Dinamično barvanje statusa sobe
        if ("Available".equals(room.getStatus())) {
            holder.tvStatus.setText(R.string.available);
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_available));
        } else {
            holder.tvStatus.setText(R.string.reserved);
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_reserved));
        }

        // Akcija ob kliku na rezervacijo
        holder.btnReserve.setOnClickListener(v -> listener.onReserve(room));
        
        // Prikaz gumbov za urejanje samo, če je uporabnik administrator
        if ("admin".equals(userRole)) {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnEdit.setOnClickListener(v -> listener.onEdit(room));
            holder.btnDelete.setOnClickListener(v -> listener.onDelete(room));
        } else {
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    /**
     * Razred, ki drži reference na gradnike (widgets) v item_room.xml.
     */
    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        final TextView tvRoomNumber, tvRoomType, tvPrice, tvStatus;
        final Button btnReserve, btnEdit, btnDelete;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomNumber = itemView.findViewById(R.id.tvRoomNumber);
            tvRoomType = itemView.findViewById(R.id.tvRoomType);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnReserve = itemView.findViewById(R.id.btnReserve);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
