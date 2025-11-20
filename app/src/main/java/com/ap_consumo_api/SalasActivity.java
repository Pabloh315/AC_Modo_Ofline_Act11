package com.ap_consumo_api;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

@SuppressWarnings("deprecation")
public class SalasActivity extends AppCompatActivity {

    private static final String URL_SALAS = ApiConfig.BASE_URL + "Salas";

    private EditText edtSalaId, edtSalaNombre, edtSalaCapacidad;
    private Button btnSalaGuardar, btnSalaActualizar, btnSalaEliminar, btnSalaLimpiar;
    private ListView listSalas;

    private ArrayList<Sala> listaSalas = new ArrayList<>();
    private SalaAdapter adapter;
    private Sala salaSeleccionada = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_salas);

        edtSalaId = findViewById(R.id.edtSalaId);
        edtSalaNombre = findViewById(R.id.edtSalaNombre);
        edtSalaCapacidad = findViewById(R.id.edtSalaCapacidad);

        btnSalaGuardar = findViewById(R.id.btnSalaGuardar);
        btnSalaActualizar = findViewById(R.id.btnSalaActualizar);
        btnSalaEliminar = findViewById(R.id.btnSalaEliminar);
        btnSalaLimpiar = findViewById(R.id.btnSalaLimpiar);

        listSalas = findViewById(R.id.listSalas);

        adapter = new SalaAdapter(this, listaSalas);
        listSalas.setAdapter(adapter);

        new GetSalasTask().execute();

        btnSalaGuardar.setOnClickListener(v -> guardar());
        btnSalaActualizar.setOnClickListener(v -> actualizar());
        btnSalaEliminar.setOnClickListener(v -> eliminar());
        btnSalaLimpiar.setOnClickListener(v -> limpiar());

        listSalas.setOnItemClickListener((adapterView, view, position, id) -> {
            salaSeleccionada = listaSalas.get(position);
            mostrarEnFormulario(salaSeleccionada);
        });
    }

    private void mostrarEnFormulario(Sala s) {
        edtSalaId.setText(String.valueOf(s.getId()));
        edtSalaNombre.setText(s.getNombre());
        edtSalaCapacidad.setText(String.valueOf(s.getCapacidad()));
    }

    private void limpiar() {
        edtSalaId.setText("");
        edtSalaNombre.setText("");
        edtSalaCapacidad.setText("");
        salaSeleccionada = null;
    }

    private void guardar() {
        String nombre = edtSalaNombre.getText().toString().trim();
        String capStr = edtSalaCapacidad.getText().toString().trim();

        if (nombre.isEmpty() || capStr.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Sala s = new Sala();
        s.setNombre(nombre);
        s.setCapacidad(Integer.parseInt(capStr));

        new PostSalaTask().execute(s);
    }

    private void actualizar() {
        if (salaSeleccionada == null) {
            Toast.makeText(this, "Seleccione una sala", Toast.LENGTH_SHORT).show();
            return;
        }

        salaSeleccionada.setNombre(edtSalaNombre.getText().toString());
        salaSeleccionada.setCapacidad(Integer.parseInt(edtSalaCapacidad.getText().toString()));

        new PutSalaTask().execute(salaSeleccionada);
    }

    private void eliminar() {
        if (salaSeleccionada == null) {
            Toast.makeText(this, "Seleccione una sala", Toast.LENGTH_SHORT).show();
            return;
        }

        new DeleteSalaTask().execute(salaSeleccionada.getId());
    }

    // ========== GET SALAS ==========
    private class GetSalasTask extends AsyncTask<Void, Void, ArrayList<Sala>> {
        @Override
        protected ArrayList<Sala> doInBackground(Void... voids) {
            ArrayList<Sala> resultado = new ArrayList<>();
            HttpURLConnection con = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(URL_SALAS);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("GET");

                if (con.getResponseCode() == 200) {
                    reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);

                    JSONArray arr = new JSONArray(sb.toString());
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        Sala s = new Sala(
                                o.getInt("id"),
                                o.getString("nombre"),
                                o.getInt("capacidad")
                        );
                        resultado.add(s);
                    }
                }

            } catch (Exception e) { e.printStackTrace(); }

            return resultado;
        }

        @Override
        protected void onPostExecute(ArrayList<Sala> salas) {
            listaSalas.clear();
            listaSalas.addAll(salas);
            adapter.notifyDataSetChanged();
        }
    }

    // ========== POST SALA ==========
    private class PostSalaTask extends AsyncTask<Sala, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Sala... salas) {
            HttpURLConnection con = null;

            try {
                URL url = new URL(URL_SALAS);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("nombre", salas[0].getNombre());
                obj.put("capacidad", salas[0].getCapacidad());

                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(con.getOutputStream()));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                return con.getResponseCode() == 201 || con.getResponseCode() == 200;

            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(SalasActivity.this, ok ? "Sala agregada" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetSalasTask().execute();
            }
        }
    }

    // ========== PUT SALA ==========
    private class PutSalaTask extends AsyncTask<Sala, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Sala... salas) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_SALAS + "/" + salas[0].getId());
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("PUT");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("id", salas[0].getId());
                obj.put("nombre", salas[0].getNombre());
                obj.put("capacidad", salas[0].getCapacidad());

                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(con.getOutputStream()));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                return con.getResponseCode() == 204 || con.getResponseCode() == 200;

            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(SalasActivity.this, ok ? "Sala actualizada" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetSalasTask().execute();
            }
        }
    }

    // ========== DELETE SALA ==========
    private class DeleteSalaTask extends AsyncTask<Integer, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Integer... ids) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_SALAS + "/" + ids[0]);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("DELETE");
                return con.getResponseCode() == 200 || con.getResponseCode() == 204;
            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(SalasActivity.this, ok ? "Sala eliminada" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetSalasTask().execute();
            }
        }
    }
}
