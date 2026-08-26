package com.example.rezervacijahotela;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Glavna aktivnost aplikacije.
 * Prikazuje seznam vseh sob in omogoča filtriranje, sortiranje ter navigacijo.
 */
public class MainActivity extends AppCompatActivity implements RoomAdapter.OnRoomActionListener {

    private RecyclerView rvRooms; // Komponenta za prikaz seznama sob
    private RoomAdapter adapter; // Adapter za povezavo podatkov s seznamom
    private HotelDatabaseHelper dbHelper; // Pomočnik za bazo podatkov
    private FloatingActionButton fabAddRoom; // Gumb za dodajanje sob (viden samo adminu)
    
    private String currentSort = null; // Trenutni način sortiranja
    private String currentFilter = null; // Trenutni filter statusa
    private String userRole = "user"; // Vloga uporabnika

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Nastavitev teme (temna/svetla) ob zagonu
        SharedPreferences themePref = getSharedPreferences("ThemePrefs", MODE_PRIVATE);
        boolean isDarkMode = themePref.getBoolean("isDarkMode", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Pridobitev podatkov o prijavljenem uporabniku
        SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userRole = pref.getString("role", "user");

        // Nastavitev orodne vrstice
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        dbHelper = new HotelDatabaseHelper(this);
        rvRooms = findViewById(R.id.rvRooms);
        fabAddRoom = findViewById(R.id.fabAddRoom);

        // Prikaz gumba za dodajanje samo za administratorje
        if (!"admin".equals(userRole)) {
            fabAddRoom.setVisibility(View.GONE);
        }

        rvRooms.setLayoutManager(new LinearLayoutManager(this));
        loadRooms(); // Naloži podatke v seznam

        // Gumb za dodajanje nove sobe
        fabAddRoom.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddRoomActivity.class);
            startActivity(intent);
        });

        // Spodnja navigacija
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadRooms();
                return true;
            } else if (id == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity.class));
                return true;
            } else if (id == R.id.nav_reservations) {
                startActivity(new Intent(this, ReservationHistoryActivity.class));
                return true;
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(this, AboutActivity.class));
                return true;
            }
            return false;
        });
    }

    /**
     * Naloži sobe iz baze glede na trenutno sortiranje in filtre.
     */
    private void loadRooms() {
        List<Room> rooms = dbHelper.getAllRooms(currentSort, currentFilter);
        if (adapter == null) {
            adapter = new RoomAdapter(rooms, userRole, this);
            rvRooms.setAdapter(adapter);
        } else {
            adapter.updateData(rooms);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRooms(); // Osveži seznam ob vrnitvi v aktivnost
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Prikaže meni v orodni vrstici
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        // Menjava teme
        if (id == R.id.action_theme_toggle) {
            SharedPreferences themePref = getSharedPreferences("ThemePrefs", MODE_PRIVATE);
            boolean isDarkMode = themePref.getBoolean("isDarkMode", false);
            
            if (isDarkMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                themePref.edit().putBoolean("isDarkMode", false).apply();
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                themePref.edit().putBoolean("isDarkMode", true).apply();
            }
            return true;
        } 
        // Odjava iz aplikacije
        else if (id == R.id.action_logout) {
            SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            pref.edit().clear().apply();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        } 
        // Razvrščanje
        else if (id == R.id.sort_price_asc) {
            currentSort = HotelDatabaseHelper.COLUMN_ROOM_PRICE + " ASC";
            loadRooms();
            return true;
        } 
        else if (id == R.id.sort_price_desc) {
            currentSort = HotelDatabaseHelper.COLUMN_ROOM_PRICE + " DESC";
            loadRooms();
            return true;
        }
        else if (id == R.id.sort_number) {
            currentSort = HotelDatabaseHelper.COLUMN_ROOM_NUMBER + " ASC";
            loadRooms();
            return true;
        }
        // Filtriranje po statusu
        else if (id == R.id.filter_available) {
            currentFilter = "Available";
            loadRooms();
            return true;
        }
        else if (id == R.id.filter_reserved) {
            currentFilter = "Reserved";
            loadRooms();
            return true;
        }
        else if (id == R.id.filter_all) {
            currentFilter = null;
            loadRooms();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Odzivi na akcije v seznamu sob

    @Override
    public void onReserve(Room room) {
        Intent intent = new Intent(this, ReservationActivity.class);
        intent.putExtra("room", room);
        startActivity(intent);
    }

    @Override
    public void onEdit(Room room) {
        Intent intent = new Intent(this, EditRoomActivity.class);
        intent.putExtra("room", room);
        startActivity(intent);
    }

    @Override
    public void onDelete(Room room) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_room_title)
                .setMessage(getString(R.string.delete_room_confirm, room.getRoomNumber()))
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    dbHelper.deleteRoom(room.getId());
                    loadRooms();
                    Toast.makeText(MainActivity.this, R.string.room_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
