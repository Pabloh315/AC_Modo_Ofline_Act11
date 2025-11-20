package com.ap_consumo_api;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AdminMainActivity extends AppCompatActivity {

    private Button btnPeliculas, btnGeneros, btnDirectores, btnSalas, btnSalasAsignadas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);

        btnPeliculas = findViewById(R.id.btnPeliculas);
        btnGeneros = findViewById(R.id.btnGeneros);
        btnDirectores = findViewById(R.id.btnDirectores);
        btnSalas = findViewById(R.id.btnSalas);
        btnSalasAsignadas = findViewById(R.id.btnSalasAsignadas);

        btnPeliculas.setOnClickListener(v ->
                startActivity(new Intent(AdminMainActivity.this, PeliculasActivity.class)));

        // Estas Activities las iremos creando: GenerosActivity, DirectoresActivity, SalasActivity, SalasAsignadasActivity
        btnGeneros.setOnClickListener(v ->
                startActivity(new Intent(AdminMainActivity.this, GenerosActivity.class)));

        btnDirectores.setOnClickListener(v ->
                startActivity(new Intent(AdminMainActivity.this, DirectoresActivity.class)));

        btnSalas.setOnClickListener(v ->
                startActivity(new Intent(AdminMainActivity.this, SalasActivity.class)));

        btnSalasAsignadas.setOnClickListener(v ->
                startActivity(new Intent(AdminMainActivity.this, SalasAsignadasActivity.class)));
    }
}
