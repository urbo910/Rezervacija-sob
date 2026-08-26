package com.example.rezervacijahotela;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Aktivnost za prijavo uporabnika.
 * Preverja poverilnice v bazi podatkov in upravlja s sejami preko SharedPreferences.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword; // Vnosna polja za uporabniško ime in geslo
    private MaterialButton btnLogin; // Gumb za prijavo
    private HotelDatabaseHelper dbHelper; // Pomočnik za delo z bazo podatkov

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new HotelDatabaseHelper(this);

        // Preverjanje, ali je uporabnik že prijavljen (avtomatska prijava)
        SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        if (pref.contains("role") && pref.contains("username")) {
            String savedUser = pref.getString("username", "");
            // Preverimo, če uporabnik še vedno obstaja v bazi
            if (dbHelper.userExists(savedUser)) {
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
                return;
            } else {
                // Če ne obstaja več, pobrišemo neveljavno sejo
                pref.edit().clear().apply();
            }
        }

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Logika ob kliku na gumb za prijavo
        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            // Preverjanje praznih vnosov
            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, R.string.please_enter_credentials, Toast.LENGTH_SHORT).show();
                return;
            }

            // Preverjanje uporabnika v bazi
            String role = dbHelper.checkUserRole(user, pass);
            if (role != null) {
                // Shranjevanje vloge in uporabniškega imena v nastavitve
                pref.edit()
                    .putString("role", role)
                    .putString("username", user)
                    .apply();

                Toast.makeText(this, getString(R.string.login_successful, role), Toast.LENGTH_SHORT).show();
                // Preusmeritev na glavni zaslon
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            } else {
                // Opozorilo ob napačnih podatkih
                Toast.makeText(this, R.string.invalid_credentials, Toast.LENGTH_SHORT).show();
            }
        });

        // Gumb za prehod na zaslon za registracijo
        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }
}
