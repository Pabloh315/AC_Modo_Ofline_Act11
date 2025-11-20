package com.ap_consumo_api;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

/**
 * CRUD COMPLETO DE PELÍCULAS CON SPINNERS PARA FK
 * API CONSUMIDA DESDE SOMEE
 */
@SuppressWarnings("deprecation")
public class PeliculasActivity extends AppCompatActivity {

    // API pública de Somee
    private static final String URL_PELICULAS = ApiConfig.BASE_URL + "Peliculas";
    private static final String URL_GENEROS = ApiConfig.BASE_URL + "Generos";
    private static final String URL_DIRECTORES = ApiConfig.BASE_URL + "Directores";

    // Views
    private EditText edtId, edtTitulo, edtDuracion;
    private Spinner spGenero, spDirector;
    private Button btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private ListView listPeliculas;

    // Listas
    private ArrayList<Peliculas> listaPeliculas = new ArrayList<>();
    private ArrayList<Genero> listaGeneros = new ArrayList<>();
    private ArrayList<Director> listaDirectores = new ArrayList<>();

    private ArrayAdapter<Genero> generoAdapter;
    private ArrayAdapter<Director> directorAdapter;

    private PeliculaAdapter adapter;
    private Peliculas peliculaSeleccionada = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_peliculas);

        inicializarControles();
        configurarEventos();

        adapter = new PeliculaAdapter(this, listaPeliculas);
        listPeliculas.setAdapter(adapter);

        // Adaptadores para los spinners
        generoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaGeneros);
        generoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGenero.setAdapter(generoAdapter);

        directorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaDirectores);
        directorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDirector.setAdapter(directorAdapter);

        // Cargar FK de spinners
        new GetGenerosTask().execute();
        new GetDirectoresTask().execute();

        // Cargar películas
        new GetPeliculasTask().execute();
    }

    private void inicializarControles() {
        edtId = findViewById(R.id.edtId);
        edtTitulo = findViewById(R.id.edtTitulo);
        edtDuracion = findViewById(R.id.edtDuracion);

        // FK ahora son spinners
        spGenero = findViewById(R.id.spGenero);
        spDirector = findViewById(R.id.spDirector);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnLimpiar = findViewById(R.id.btnLimpiar);

        listPeliculas = findViewById(R.id.listPeliculas);
    }

    private void configurarEventos() {

        btnGuardar.setOnClickListener(v -> {
            Peliculas nueva = obtenerDatosFormulario(false);
            if (nueva != null) new PostPeliculaTask().execute(nueva);
        });

        btnActualizar.setOnClickListener(v -> {
            Peliculas actualizada = obtenerDatosFormulario(true);
            if (actualizada != null) new PutPeliculaTask().execute(actualizada);
        });

        btnEliminar.setOnClickListener(v -> {
            if (peliculaSeleccionada == null) {
                Toast.makeText(this, "Seleccione una película", Toast.LENGTH_SHORT).show();
                return;
            }
            new DeletePeliculaTask().execute(peliculaSeleccionada.getId());
        });

        btnLimpiar.setOnClickListener(v -> limpiarFormulario());

        listPeliculas.setOnItemClickListener((adapterView, view, position, l) -> {
            peliculaSeleccionada = listaPeliculas.get(position);
            mostrarEnFormulario(peliculaSeleccionada);
        });
    }

    private Peliculas obtenerDatosFormulario(boolean requireId) {
        try {
            int id = 0;
            if (requireId) {
                String idStr = edtId.getText().toString().trim();
                if (idStr.isEmpty()) {
                    Toast.makeText(this, "ID requerido para actualizar", Toast.LENGTH_SHORT).show();
                    return null;
                }
                id = Integer.parseInt(idStr);
            }

            String titulo = edtTitulo.getText().toString().trim();
            String duracionStr = edtDuracion.getText().toString().trim();

            if (titulo.isEmpty() || duracionStr.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
                return null;
            }

            int duracion = Integer.parseInt(duracionStr);

            Genero generoSel = (Genero) spGenero.getSelectedItem();
            Director directorSel = (Director) spDirector.getSelectedItem();

            if (generoSel == null || directorSel == null) {
                Toast.makeText(this, "Debe seleccionar género y director", Toast.LENGTH_SHORT).show();
                return null;
            }

            Peliculas p = new Peliculas();
            p.setId(id);
            p.setTitulo(titulo);
            p.setDuracionMinutos(duracion);
            p.setGeneroId(generoSel.getId());
            p.setDirectorId(directorSel.getId());

            return p;

        } catch (Exception e) {
            Toast.makeText(this, "Datos inválidos", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void mostrarEnFormulario(Peliculas p) {
        edtId.setText(String.valueOf(p.getId()));
        edtTitulo.setText(p.getTitulo());
        edtDuracion.setText(String.valueOf(p.getDuracionMinutos()));

        // Seleccionar en spinner
        for (int i = 0; i < listaGeneros.size(); i++) {
            if (listaGeneros.get(i).getId() == p.getGeneroId()) {
                spGenero.setSelection(i);
                break;
            }
        }

        for (int i = 0; i < listaDirectores.size(); i++) {
            if (listaDirectores.get(i).getId() == p.getDirectorId()) {
                spDirector.setSelection(i);
                break;
            }
        }
    }

    private void limpiarFormulario() {
        edtId.setText("");
        edtTitulo.setText("");
        edtDuracion.setText("");
        peliculaSeleccionada = null;
    }

    // ===================== ASYNC TASKS ======================

    private class GetGenerosTask extends AsyncTask<Void, Void, ArrayList<Genero>> {

        @Override
        protected ArrayList<Genero> doInBackground(Void... voids) {
            ArrayList<Genero> resultado = new ArrayList<>();
            HttpURLConnection con = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(URL_GENEROS);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("GET");

                if (con.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) sb.append(line);

                    JSONArray array = new JSONArray(sb.toString());

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);

                        Genero g = new Genero(obj.getInt("id"), obj.getString("nombre"));
                        resultado.add(g);
                    }
                }
            } catch (Exception e) {
                Log.e("ERROR_GEN", "Error cargando géneros", e);
            }
            return resultado;
        }

        @Override
        protected void onPostExecute(ArrayList<Genero> generos) {
            listaGeneros.clear();
            listaGeneros.addAll(generos);
            generoAdapter.notifyDataSetChanged();
        }
    }

    private class GetDirectoresTask extends AsyncTask<Void, Void, ArrayList<Director>> {

        @Override
        protected ArrayList<Director> doInBackground(Void... voids) {
            ArrayList<Director> resultado = new ArrayList<>();
            HttpURLConnection con = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(URL_DIRECTORES);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("GET");

                if (con.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) sb.append(line);

                    JSONArray array = new JSONArray(sb.toString());

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);

                        Director d = new Director(
                                obj.getInt("id"),
                                obj.getString("nombre"),
                                obj.optString("nacionalidad", "")
                        );
                        resultado.add(d);
                    }
                }
            } catch (Exception e) {
                Log.e("ERROR_DIR", "Error cargando directores", e);
            }
            return resultado;
        }

        @Override
        protected void onPostExecute(ArrayList<Director> directores) {
            listaDirectores.clear();
            listaDirectores.addAll(directores);
            directorAdapter.notifyDataSetChanged();
        }
    }

    // GET Películas
    private class GetPeliculasTask extends AsyncTask<Void, Void, ArrayList<Peliculas>> {

        @Override
        protected ArrayList<Peliculas> doInBackground(Void... voids) {
            ArrayList<Peliculas> resultado = new ArrayList<>();
            HttpURLConnection con = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(URL_PELICULAS);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("GET");

                if (con.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) sb.append(line);

                    JSONArray array = new JSONArray(sb.toString());

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);

                        Peliculas p = new Peliculas();
                        p.setId(obj.getInt("id"));
                        p.setTitulo(obj.getString("titulo"));
                        p.setDuracionMinutos(obj.getInt("duracionMinutos"));
                        p.setGeneroId(obj.getInt("generoId"));
                        p.setDirectorId(obj.getInt("directorId"));

                        resultado.add(p);
                    }
                }
            } catch (Exception e) {
                Log.e("ERROR_PEL", "Error cargando películas", e);
            }
            return resultado;
        }

        @Override
        protected void onPostExecute(ArrayList<Peliculas> peliculas) {
            listaPeliculas.clear();
            listaPeliculas.addAll(peliculas);
            adapter.notifyDataSetChanged();
        }
    }

    // POST
    private class PostPeliculaTask extends AsyncTask<Peliculas, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Peliculas... pelis) {
            HttpURLConnection con = null;

            try {
                URL url = new URL(URL_PELICULAS);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject nuevo = new JSONObject();
                nuevo.put("titulo", pelis[0].getTitulo());
                nuevo.put("duracionMinutos", pelis[0].getDuracionMinutos());
                nuevo.put("generoId", pelis[0].getGeneroId());
                nuevo.put("directorId", pelis[0].getDirectorId());

                OutputStream os = con.getOutputStream();
                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(os));
                bw.write(nuevo.toString());
                bw.flush();
                bw.close();

                int response = con.getResponseCode();
                return response == 200 || response == 201;

            } catch (Exception e) {
                Log.e("ERROR_POST", "Error POST", e);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(PeliculasActivity.this, ok ? "Agregado" : "Error al agregar", Toast.LENGTH_SHORT).show();
            if (ok) new GetPeliculasTask().execute();
        }
    }

    // PUT
    private class PutPeliculaTask extends AsyncTask<Peliculas, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Peliculas... pelis) {
            HttpURLConnection con = null;

            try {
                URL url = new URL(URL_PELICULAS + "/" + pelis[0].getId());
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("PUT");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("id", pelis[0].getId());
                obj.put("titulo", pelis[0].getTitulo());
                obj.put("duracionMinutos", pelis[0].getDuracionMinutos());
                obj.put("generoId", pelis[0].getGeneroId());
                obj.put("directorId", pelis[0].getDirectorId());

                OutputStream os = con.getOutputStream();
                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(os));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                int response = con.getResponseCode();
                return response == 200 || response == 204;

            } catch (Exception e) {
                Log.e("ERROR_PUT", "Error PUT", e);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(PeliculasActivity.this, ok ? "Actualizado" : "Error al actualizar", Toast.LENGTH_SHORT).show();
            if (ok) new GetPeliculasTask().execute();
        }
    }

    // DELETE
    private class DeletePeliculaTask extends AsyncTask<Integer, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Integer... ids) {
            HttpURLConnection con = null;

            try {
                URL url = new URL(URL_PELICULAS + "/" + ids[0]);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("DELETE");

                int response = con.getResponseCode();
                return response == 200 || response == 204;

            } catch (Exception e) {
                Log.e("ERROR_DEL", "Error DELETE", e);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(PeliculasActivity.this, ok ? "Eliminado" : "Error al eliminar", Toast.LENGTH_SHORT).show();
            if (ok) new GetPeliculasTask().execute();
        }
    }

}
