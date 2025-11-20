package com.ap_consumo_api;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class BoleteriaMainActivity extends AppCompatActivity {

    private Button btnBoletos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_boleteria_main);

        btnBoletos = findViewById(R.id.btnBoletos);

        // BoletoActivity la crearemos luego
        btnBoletos.setOnClickListener(v ->
                startActivity(new Intent(BoleteriaMainActivity.this, BoletosActivity.class)));
    }
}
