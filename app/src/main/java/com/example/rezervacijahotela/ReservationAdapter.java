package com.example.rezervacijahotela;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter za prikaz seznama rezervacij v RecyclerView.
 * Omogoča prikaz podrobnosti o gostu, sobi, datumih bivanja in preklic rezervacije.
 */
public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    private List<Reservation> reservations;
    private OnReservationActionListener listener;

    /**
     * Vmesnik za poslušanje dogodkov na posamezni rezervaciji.
     */
    public interface OnReservationActionListener {
        void onCancel(Reservation reservation); // Metoda za preklic rezervacije
    }

    /**
     * Konstruktor za inicializacijo adapterja.
     * @param reservations Seznam rezervacij za prikaz.
     * @param listener Poslušalec za akcije (npr. preklic).
     */
    public ReservationAdapter(List<Reservation> reservations, OnReservationActionListener listener) {
        this.reservations = reservations;
        this.listener = listener;
    }

    /**
     * Posodobi seznam rezervacij in osveži prikaz.
     * @param newReservations Nov seznam rezervacij.
     */
    public void updateData(List<Reservation> newReservations) {
        this.reservations = newReservations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Napihne postavitev za posamezen element rezervacije
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reservation, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        Reservation res = reservations.get(position);
        
        // Nastavitev podatkov o gostu in sobi
        holder.tvGuest.setText(holder.itemView.getContext().getString(R.string.guest_name) + ": " + res.getGuestName());
        holder.tvRoom.setText(holder.itemView.getContext().getString(R.string.room_number) + ": " + res.getRoomNumber());
        holder.tvDates.setText(res.getCheckInDate() + " - " + res.getCheckOutDate());
        
        // Prikaz statusa rezervacije z ustrezno barvo
        if ("Active".equals(res.getReservationStatus())) {
            holder.tvStatus.setText(R.string.reserved);
            holder.tvStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.status_reserved));
        } else {
            holder.tvStatus.setText(res.getReservationStatus());
        }

        // Akcija ob kliku na gumb za preklic
        holder.btnCancel.setOnClickListener(v -> listener.onCancel(res));
    }

    @Override
    public int getItemCount() {
        return reservations.size();
    }

    /**
     * ViewHolder razred za shranjevanje referenc na gradnike posameznega elementa seznama.
     */
    static class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView tvGuest, tvRoom, tvDates, tvStatus;
        Button btnCancel;

        public ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGuest = itemView.findViewById(R.id.tvHistoryGuest);
            tvRoom = itemView.findViewById(R.id.tvHistoryRoom);
            tvDates = itemView.findViewById(R.id.tvHistoryDates);
            tvStatus = itemView.findViewById(R.id.tvHistoryStatus);
            btnCancel = itemView.findViewById(R.id.btnCancelReservation);
        }
    }
}
