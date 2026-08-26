package com.example.rezervacijahotela;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Aktivnost za prikaz zgodovine rezervacij.
 * Uporabniku omogoča pregled vseh rezervacij in njihov preklic.
 */
public class ReservationHistoryActivity extends AppCompatActivity implements ReservationAdapter.OnReservationActionListener {

    private RecyclerView rvHistory;
    private ReservationAdapter adapter;
    private HotelDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_history);

        // Nastavitev orodne vrstice (Toolbar) z gumbom za nazaj
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        // Uporaba sodobnega načina za obdelavo gumba nazaj
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        dbHelper = new HotelDatabaseHelper(this);
        rvHistory = findViewById(R.id.rvReservationHistory);

        // Nastavitev seznama (RecyclerView)
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        loadReservations();

        // Nastavitev spodnje navigacije
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_reservations);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // Vrnitev na glavni zaslon
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_search) {
                // Odpiranje zaslona za iskanje
                startActivity(new Intent(this, SearchActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_reservations) {
                return true; // Že smo na tem zaslonu
            } else if (id == R.id.nav_about) {
                // Odpiranje zaslona "O nas"
                startActivity(new Intent(this, AboutActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    /**
     * Naloži vse rezervacije iz baze podatkov in osveži seznam.
     */
    private void loadReservations() {
        List<Reservation> reservations = dbHelper.getReservations();
        if (adapter == null) {
            adapter = new ReservationAdapter(reservations, this);
            rvHistory.setAdapter(adapter);
        } else {
            adapter.updateData(reservations);
        }
    }

    /**
     * Metoda, ki se pokliče ob kliku na gumb za preklic rezervacije.
     * Prikaže potrditveno okno pred brisanjem.
     */
    @Override
    public void onCancel(Reservation reservation) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.cancel_reservation_title)
                .setMessage(R.string.cancel_reservation_confirm)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    // Izbris rezervacije iz baze
                    dbHelper.cancelReservation(reservation.getId(), reservation.getRoomId());
                    // Ponovno nalaganje seznama po izbrisu
                    loadReservations();
                    Toast.makeText(this, R.string.reservation_cancelled, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
