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
public class SalasAsignadasActivity extends AppCompatActivity {

    private static final String URL_SALAS_ASIG = ApiConfig.BASE_URL + "SalasAsignadas";
    private static final String URL_PELICULAS = ApiConfig.BASE_URL + "Peliculas";
    private static final String URL_SALAS = ApiConfig.BASE_URL + "Salas";

    private EditText edtSalaAsigId, edtSalaAsigHorario;
    private Spinner spPelicula, spSala;
    private Button btnSalaAsigGuardar, btnSalaAsigActualizar, btnSalaAsigEliminar, btnSalaAsigLimpiar;
    private ListView listSalasAsignadas;

    private ArrayList<SalaAsignada> listaSalasAsignadas = new ArrayList<>();
    private SalaAsignadaAdapter adapter;

    private ArrayList<Peliculas> listaPeliculas = new ArrayList<>();
    private ArrayList<Sala> listaSalas = new ArrayList<>();
    private ArrayAdapter<Peliculas> peliculasAdapter;
    private ArrayAdapter<Sala> salasAdapter;

    private SalaAsignada salaAsignadaSeleccionada = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_salas_asignadas);

        inicializarControles();

        adapter = new SalaAsignadaAdapter(this, listaSalasAsignadas);
        listSalasAsignadas.setAdapter(adapter);

        peliculasAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaPeliculas);
        peliculasAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPelicula.setAdapter(peliculasAdapter);

        salasAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaSalas);
        salasAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSala.setAdapter(salasAdapter);

        configurarEventos();

        // Cargar datos iniciales
        new GetPeliculasTask().execute();
        new GetSalasTask().execute();
        new GetSalasAsignadasTask().execute();
    }

    private void inicializarControles() {
        edtSalaAsigId = findViewById(R.id.edtSalaAsigId);
        edtSalaAsigHorario = findViewById(R.id.edtSalaAsigHorario);

        spPelicula = findViewById(R.id.spPelicula);
        spSala = findViewById(R.id.spSala);

        btnSalaAsigGuardar = findViewById(R.id.btnSalaAsigGuardar);
        btnSalaAsigActualizar = findViewById(R.id.btnSalaAsigActualizar);
        btnSalaAsigEliminar = findViewById(R.id.btnSalaAsigEliminar);
        btnSalaAsigLimpiar = findViewById(R.id.btnSalaAsigLimpiar);

        listSalasAsignadas = findViewById(R.id.listSalasAsignadas);
    }

    private void configurarEventos() {

        btnSalaAsigGuardar.setOnClickListener(v -> {
            SalaAsignada sa = obtenerDesdeFormulario(false);
            if (sa != null) new PostSalaAsignadaTask().execute(sa);
        });

        btnSalaAsigActualizar.setOnClickListener(v -> {
            SalaAsignada sa = obtenerDesdeFormulario(true);
            if (sa != null) new PutSalaAsignadaTask().execute(sa);
        });

        btnSalaAsigEliminar.setOnClickListener(v -> {
            if (salaAsignadaSeleccionada == null) {
                Toast.makeText(this, "Seleccione una asignación", Toast.LENGTH_SHORT).show();
                return;
            }
            new DeleteSalaAsignadaTask().execute(salaAsignadaSeleccionada.getId());
        });

        btnSalaAsigLimpiar.setOnClickListener(v -> limpiar());

        listSalasAsignadas.setOnItemClickListener((adapterView, view, position, id) -> {
            salaAsignadaSeleccionada = listaSalasAsignadas.get(position);
            mostrarEnFormulario(salaAsignadaSeleccionada);
        });
    }

    private SalaAsignada obtenerDesdeFormulario(boolean requireId) {
        try {
            int id = 0;
            if (requireId) {
                String idStr = edtSalaAsigId.getText().toString().trim();
                if (idStr.isEmpty()) {
                    Toast.makeText(this, "ID requerido para actualizar", Toast.LENGTH_SHORT).show();
                    return null;
                }
                id = Integer.parseInt(idStr);
            }

            Peliculas peliSel = (Peliculas) spPelicula.getSelectedItem();
            Sala salaSel = (Sala) spSala.getSelectedItem();
            String horario = edtSalaAsigHorario.getText().toString().trim();

            if (peliSel == null || salaSel == null || horario.isEmpty()) {
                Toast.makeText(this, "Complete película, sala y horario", Toast.LENGTH_SHORT).show();
                return null;
            }

            SalaAsignada sa = new SalaAsignada();
            sa.setId(id);
            sa.setPeliculaId(peliSel.getId());
            sa.setSalaId(salaSel.getId());
            sa.setHorario(horario);
            return sa;

        } catch (Exception e) {
            Toast.makeText(this, "Datos inválidos", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void mostrarEnFormulario(SalaAsignada sa) {
        edtSalaAsigId.setText(String.valueOf(sa.getId()));
        edtSalaAsigHorario.setText(sa.getHorario());

        // Buscar y seleccionar película
        for (int i = 0; i < listaPeliculas.size(); i++) {
            if (listaPeliculas.get(i).getId() == sa.getPeliculaId()) {
                spPelicula.setSelection(i);
                break;
            }
        }

        // Buscar y seleccionar sala
        for (int i = 0; i < listaSalas.size(); i++) {
            if (listaSalas.get(i).getId() == sa.getSalaId()) {
                spSala.setSelection(i);
                break;
            }
        }
    }

    private void limpiar() {
        edtSalaAsigId.setText("");
        edtSalaAsigHorario.setText("");
        salaAsignadaSeleccionada = null;
    }

    // ========== GET Películas para Spinner ==========
    private class GetPeliculasTask extends AsyncTask<Void, Void, ArrayList<Peliculas>> {
        @Override
        protected ArrayList<Peliculas> doInBackground(Void... voids) {
            ArrayList<Peliculas> lista = new ArrayList<>();
            HttpURLConnection con = null;
            BufferedReader reader = null;
            try {
                URL url = new URL(URL_PELICULAS);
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
                        Peliculas p = new Peliculas();
                        p.setId(o.getInt("id"));
                        p.setTitulo(o.getString("titulo"));
                        p.setDuracionMinutos(o.getInt("duracionMinutos"));
                        p.setGeneroId(o.getInt("generoId"));
                        p.setDirectorId(o.getInt("directorId"));
                        lista.add(p);
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
            finally {
                try { if (reader != null) reader.close(); } catch (Exception ignored) {}
                if (con != null) con.disconnect();
            }
            return lista;
        }

        @Override
        protected void onPostExecute(ArrayList<Peliculas> pelis) {
            listaPeliculas.clear();
            listaPeliculas.addAll(pelis);
            peliculasAdapter.notifyDataSetChanged();
        }
    }

    // ========== GET Salas para Spinner ==========
    private class GetSalasTask extends AsyncTask<Void, Void, ArrayList<Sala>> {
        @Override
        protected ArrayList<Sala> doInBackground(Void... voids) {
            ArrayList<Sala> lista = new ArrayList<>();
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
                        lista.add(s);
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
            finally {
                try { if (reader != null) reader.close(); } catch (Exception ignored) {}
                if (con != null) con.disconnect();
            }
            return lista;
        }

        @Override
        protected void onPostExecute(ArrayList<Sala> salas) {
            listaSalas.clear();
            listaSalas.addAll(salas);
            salasAdapter.notifyDataSetChanged();
        }
    }

    // ========== GET SalasAsignadas ==========
    private class GetSalasAsignadasTask extends AsyncTask<Void, Void, ArrayList<SalaAsignada>> {
        @Override
        protected ArrayList<SalaAsignada> doInBackground(Void... voids) {
            ArrayList<SalaAsignada> lista = new ArrayList<>();
            HttpURLConnection con = null;
            BufferedReader reader = null;
            try {
                URL url = new URL(URL_SALAS_ASIG);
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
                        SalaAsignada sa = new SalaAsignada();
                        sa.setId(o.getInt("id"));
                        sa.setPeliculaId(o.getInt("peliculaId"));
                        sa.setSalaId(o.getInt("salaId"));
                        sa.setHorario(o.getString("horario"));
                        lista.add(sa);
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
            finally {
                try { if (reader != null) reader.close(); } catch (Exception ignored) {}
                if (con != null) con.disconnect();
            }
            return lista;
        }

        @Override
        protected void onPostExecute(ArrayList<SalaAsignada> lista) {
            listaSalasAsignadas.clear();
            listaSalasAsignadas.addAll(lista);
            adapter.notifyDataSetChanged();
        }
    }

    // ========== POST SalaAsignada ==========
    private class PostSalaAsignadaTask extends AsyncTask<SalaAsignada, Void, Boolean> {
        @Override
        protected Boolean doInBackground(SalaAsignada... sas) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_SALAS_ASIG);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("peliculaId", sas[0].getPeliculaId());
                obj.put("salaId", sas[0].getSalaId());
                obj.put("horario", sas[0].getHorario());

                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(con.getOutputStream()));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                return con.getResponseCode() == 201 || con.getResponseCode() == 200;

            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(SalasAsignadasActivity.this, ok ? "Sala asignada creada" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetSalasAsignadasTask().execute();
            }
        }
    }

    // ========== PUT SalaAsignada ==========
    private class PutSalaAsignadaTask extends AsyncTask<SalaAsignada, Void, Boolean> {
        @Override
        protected Boolean doInBackground(SalaAsignada... sas) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_SALAS_ASIG + "/" + sas[0].getId());
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("PUT");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("id", sas[0].getId());
                obj.put("peliculaId", sas[0].getPeliculaId());
                obj.put("salaId", sas[0].getSalaId());
                obj.put("horario", sas[0].getHorario());

                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(con.getOutputStream()));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                return con.getResponseCode() == 204 || con.getResponseCode() == 200;

            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(SalasAsignadasActivity.this, ok ? "Sala asignada actualizada" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetSalasAsignadasTask().execute();
            }
        }
    }

    // ========== DELETE SalaAsignada ==========
    private class DeleteSalaAsignadaTask extends AsyncTask<Integer, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Integer... ids) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_SALAS_ASIG + "/" + ids[0]);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("DELETE");
                return con.getResponseCode() == 204 || con.getResponseCode() == 200;
            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(SalasAsignadasActivity.this, ok ? "Sala asignada eliminada" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetSalasAsignadasTask().execute();
            }
        }
    }
}
