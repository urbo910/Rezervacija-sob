package com.example.rezervacijahotela;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Aktivnost za iskanje sob.
 * Omogoča uporabnikom iskanje po številki ali tipu sobe ter izvajanje akcij (rezervacija, urejanje, brisanje).
 */
public class SearchActivity extends AppCompatActivity implements RoomAdapter.OnRoomActionListener {

    private TextInputEditText etSearchQuery; // Polje za vnos iskalnega niza
    private Button btnSearch; // Gumb za sprožitev iskanja
    private RecyclerView rvSearchResults; // Seznam za prikaz rezultatov
    private RoomAdapter adapter; // Adapter za sobe
    private HotelDatabaseHelper dbHelper; // Pripomoček za delo z bazo
    private String userRole = "user"; // Vloga uporabnika (privzeto 'user')

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Nastavitev orodne vrstice (Toolbar) z gumbom za nazaj
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle(R.string.search_rooms);
            }
            // Sledenje sodobnim Android smernicam za navigacijo nazaj
            toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }

        // Pridobitev vloge trenutno prijavljenega uporabnika
        SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userRole = pref.getString("role", "user");

        dbHelper = new HotelDatabaseHelper(this);
        etSearchQuery = findViewById(R.id.etSearchQuery);
        btnSearch = findViewById(R.id.btnSearch);
        rvSearchResults = findViewById(R.id.rvSearchResults);

        // Nastavitev RecyclerView za prikaz rezultatov iskanja
        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        
        // Inicializacija adapterja s praznim seznamom
        adapter = new RoomAdapter(new ArrayList<>(), userRole, this);
        rvSearchResults.setAdapter(adapter);

        // Logika ob kliku na gumb za iskanje
        btnSearch.setOnClickListener(v -> {
            if (etSearchQuery.getText() == null) return;
            String query = etSearchQuery.getText().toString().trim();
            
            if (query.isEmpty()) {
                Toast.makeText(this, R.string.enter_search_query, Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Iskanje sob v bazi glede na vpisano besedilo
            List<Room> results = dbHelper.searchRooms(query);
            adapter.updateData(results);
            
            if (results.isEmpty()) {
                Toast.makeText(this, R.string.no_rooms_found, Toast.LENGTH_SHORT).show();
            }
        });

        // Nastavitev spodnje navigacije (BottomNavigationView)
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_search);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_search) {
                return true; // Že na tem zaslonu
            } else if (id == R.id.nav_reservations) {
                startActivity(new Intent(this, ReservationHistoryActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(this, AboutActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    /**
     * Akcija ob kliku na gumb za rezervacijo sobe.
     */
    @Override
    public void onReserve(Room room) {
        // Opomba: Preverjanje statusa je le informativno, ReservationActivity preverja datume
        if ("Reserved".equals(room.getStatus())) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.room_already_reserved_title)
                    .setMessage(R.string.room_already_reserved_msg)
                    .setPositiveButton(R.string.ok, null)
                    .show();
        } else {
            Intent intent = new Intent(this, ReservationActivity.class);
            intent.putExtra("room", room);
            startActivity(intent);
        }
    }

    /**
     * Akcija za urednika: Odpre zaslon za urejanje sobe.
     */
    @Override
    public void onEdit(Room room) {
        Intent intent = new Intent(this, EditRoomActivity.class);
        intent.putExtra("room", room);
        startActivity(intent);
    }

    /**
     * Akcija za urednika: Izbriše sobo iz baze po potrditvi.
     */
    @Override
    public void onDelete(Room room) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_room_title)
                .setMessage(getString(R.string.delete_room_confirm, room.getRoomNumber()))
                .setPositiveButton(R.string.yes, (dialog, id) -> {
                    dbHelper.deleteRoom(room.getId());
                    btnSearch.performClick(); // Osveži seznam po brisanju
                    Toast.makeText(this, R.string.room_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
