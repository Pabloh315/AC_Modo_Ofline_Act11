package com.ap_consumo_api;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

@SuppressWarnings("deprecation")
public class LoginActivity extends AppCompatActivity {

    EditText edtUsuario, edtContrasena;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtUsuario = findViewById(R.id.edtUsuario);
        edtContrasena = findViewById(R.id.edtContrasena);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> login());
    }

    private void login() {
        String usuario = edtUsuario.getText().toString().trim();
        String contrasena = edtContrasena.getText().toString().trim();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "Ingrese usuario y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        new LoginTask().execute(usuario, contrasena);
    }

    // ========================================================
    //                LOGIN REAL CONTRA API
    // ========================================================
    private class LoginTask extends AsyncTask<String, Void, JSONObject> {

        @Override
        protected JSONObject doInBackground(String... params) {

            String usuario = params[0];
            String contrasena = params[1];

            try {
                URL url = new URL(ApiConfig.BASE_URL + "Auth/login");
                HttpURLConnection con = (HttpURLConnection) url.openConnection();

                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                // Crear JSON con usuario + contraseña
                JSONObject body = new JSONObject();
                body.put("usuario", usuario);
                body.put("contrasena", contrasena);

                // Enviar JSON
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(con.getOutputStream(), "UTF-8")
                );
                writer.write(body.toString());
                writer.flush();
                writer.close();

                int responseCode = con.getResponseCode();

                // Si login es incorrecto → resultará NULL
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    return null;
                }

                // Leer respuesta JSON
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(con.getInputStream())
                );
                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }

                reader.close();
                con.disconnect();

                return new JSONObject(sb.toString());

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(JSONObject response) {
            super.onPostExecute(response);

            if (response == null) {
                Toast.makeText(LoginActivity.this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                String rol = response.getString("rol");

                if (rol.equalsIgnoreCase("admin")) {
                    startActivity(new Intent(LoginActivity.this, AdminMainActivity.class));

                } else if (rol.equalsIgnoreCase("boleteria")) {
                    startActivity(new Intent(LoginActivity.this, BoleteriaMainActivity.class));

                } else {
                    Toast.makeText(LoginActivity.this, "Rol inválido", Toast.LENGTH_SHORT).show();
                    return;
                }

                finish();

            } catch (Exception e) {
                Toast.makeText(LoginActivity.this, "Error al procesar respuesta del servidor", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
