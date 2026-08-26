package com.example.rezervacijahotela;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

/**
 * Aktivnost za dodajanje nove sobe.
 * Dostopno samo administratorjem. Omogoča vnos številke, tipa in cene sobe.
 */
public class AddRoomActivity extends AppCompatActivity {

    private TextInputEditText etRoomNumber, etRoomType, etPrice; // Vnosna polja
    private Button btnSaveRoom; // Gumb za shranjevanje
    private HotelDatabaseHelper dbHelper; // Pripomoček za bazo

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_room);

        // Nastavitev orodne vrstice z gumbom za nazaj
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.add_room);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        dbHelper = new HotelDatabaseHelper(this);
        etRoomNumber = findViewById(R.id.etRoomNumber);
        etRoomType = findViewById(R.id.etRoomType);
        etPrice = findViewById(R.id.etPrice);
        btnSaveRoom = findViewById(R.id.btnSaveRoom);

        // Logika shranjevanja nove sobe
        btnSaveRoom.setOnClickListener(v -> {
            String number = etRoomNumber.getText().toString().trim();
            String type = etRoomType.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();

            // Preverjanje, če so vsa polja izpolnjena
            if (number.isEmpty() || type.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            // Validacija številčnega vnosa za ceno
            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Neveljaven vnos cene", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Preprečevanje vnosa negativnih cen
            if (price <= 0) {
                Toast.makeText(this, R.string.positive_price, Toast.LENGTH_SHORT).show();
                return;
            }

            // Vstavljanje v bazo
            long id = dbHelper.insertRoom(number, type, price);
            if (id == -1) {
                // Če številka sobe že obstaja (UNIQUE constraint)
                Toast.makeText(this, R.string.error_unique_room, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.room_added, Toast.LENGTH_SHORT).show();
                finish(); // Zapre aktivnost in se vrne na prejšnji zaslon
            }
        });
    }
}
