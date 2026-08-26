package com.example.rezervacijahotela;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * Aktivnost "O aplikaciji".
 * Prikazuje informacije o projektu in razvijalcu.
 */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Nastavitev orodne vrstice z naslovom in gumbom za nazaj
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.about);
        }
        // Navigacija nazaj ob kliku na puščico
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        // Nastavitev spodnje navigacije
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_about);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // Preklop na domov
                android.content.Intent intent = new android.content.Intent(this, MainActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_search) {
                // Preklop na iskanje
                startActivity(new android.content.Intent(this, SearchActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_reservations) {
                // Preklop na zgodovino rezervacij
                startActivity(new android.content.Intent(this, ReservationHistoryActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_about) {
                return true; // Že smo tukaj
            }
            return false;
        });
    }
}
