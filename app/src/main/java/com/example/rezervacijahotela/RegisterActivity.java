package com.example.rezervacijahotela;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Aktivnost za registracijo novega uporabnika.
 * Omogoča ustvarjanje novega računa, ki se shrani v lokalno bazo podatkov.
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword; // Polja za vnos uporabniškega imena in gesla
    private MaterialButton btnRegister, btnBack; // Gumba za registracijo in vrnitev
    private HotelDatabaseHelper dbHelper; // Pomočnik za bazo podatkov

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new HotelDatabaseHelper(this);
        etUsername = findViewById(R.id.etRegUsername);
        etPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnDoRegister);
        btnBack = findViewById(R.id.btnBackToLogin);

        // Logika ob kliku na gumb za registracijo
        btnRegister.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            // Preverjanje, če sta polji prazni
            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            // Poskus registracije uporabnika v bazi
            long id = dbHelper.registerUser(user, pass);
            if (id != -1) {
                // Uspešna registracija
                Toast.makeText(this, R.string.registration_success, Toast.LENGTH_SHORT).show();
                finish(); // Zapre zaslon in se vrne na prijavo
            } else {
                // Napaka (npr. uporabniško ime že obstaja)
                Toast.makeText(this, R.string.registration_error, Toast.LENGTH_SHORT).show();
            }
        });

        // Gumb za vrnitev na zaslon za prijavo
        btnBack.setOnClickListener(v -> finish());
    }
}
