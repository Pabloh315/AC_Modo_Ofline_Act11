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
public class GenerosActivity extends AppCompatActivity {

    private static final String URL_GENEROS = ApiConfig.BASE_URL + "Generos";

    private EditText edtGenId, edtGenNombre;
    private Button btnGenGuardar, btnGenActualizar, btnGenEliminar, btnGenLimpiar;
    private ListView listGeneros;

    private ArrayList<Genero> listaGeneros = new ArrayList<>();
    private GeneroAdapter adapter;
    private Genero generoSeleccionado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generos);

        edtGenId = findViewById(R.id.edtGenId);
        edtGenNombre = findViewById(R.id.edtGenNombre);
        btnGenGuardar = findViewById(R.id.btnGenGuardar);
        btnGenActualizar = findViewById(R.id.btnGenActualizar);
        btnGenEliminar = findViewById(R.id.btnGenEliminar);
        btnGenLimpiar = findViewById(R.id.btnGenLimpiar);
        listGeneros = findViewById(R.id.listGeneros);

        adapter = new GeneroAdapter(this, listaGeneros);
        listGeneros.setAdapter(adapter);

        new GetGenerosTask().execute();

        btnGenGuardar.setOnClickListener(v -> {
            String nombre = edtGenNombre.getText().toString().trim();
            if (nombre.isEmpty()) {
                Toast.makeText(this, "Ingrese nombre", Toast.LENGTH_SHORT).show();
                return;
            }
            Genero g = new Genero();
            g.setNombre(nombre);
            new PostGeneroTask().execute(g);
        });

        btnGenActualizar.setOnClickListener(v -> {
            if (generoSeleccionado == null) {
                Toast.makeText(this, "Seleccione un género", Toast.LENGTH_SHORT).show();
                return;
            }
            String nombre = edtGenNombre.getText().toString().trim();
            if (nombre.isEmpty()) {
                Toast.makeText(this, "Ingrese nombre", Toast.LENGTH_SHORT).show();
                return;
            }
            generoSeleccionado.setNombre(nombre);
            new PutGeneroTask().execute(generoSeleccionado);
        });

        btnGenEliminar.setOnClickListener(v -> {
            if (generoSeleccionado == null) {
                Toast.makeText(this, "Seleccione un género", Toast.LENGTH_SHORT).show();
                return;
            }
            new DeleteGeneroTask().execute(generoSeleccionado.getId());
        });

        btnGenLimpiar.setOnClickListener(v -> limpiar());

        listGeneros.setOnItemClickListener((adapterView, view, position, l) -> {
            generoSeleccionado = listaGeneros.get(position);
            edtGenId.setText(String.valueOf(generoSeleccionado.getId()));
            edtGenNombre.setText(generoSeleccionado.getNombre());
        });
    }

    private void limpiar() {
        edtGenId.setText("");
        edtGenNombre.setText("");
        generoSeleccionado = null;
    }

    // GET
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
                        JSONObject o = array.getJSONObject(i);
                        resultado.add(new Genero(o.getInt("id"), o.getString("nombre")));
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
            finally {
                try { if (reader != null) reader.close(); } catch (Exception ignored) {}
                if (con != null) con.disconnect();
            }
            return resultado;
        }

        @Override
        protected void onPostExecute(ArrayList<Genero> generos) {
            listaGeneros.clear();
            listaGeneros.addAll(generos);
            adapter.notifyDataSetChanged();
        }
    }

    // POST
    private class PostGeneroTask extends AsyncTask<Genero, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Genero... generos) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_GENEROS);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("nombre", generos[0].getNombre());

                OutputStream os = con.getOutputStream();
                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(os));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                int code = con.getResponseCode();
                return code == 200 || code == 201;
            } catch (Exception e) { e.printStackTrace(); return false; }
            finally { if (con != null) con.disconnect(); }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(GenerosActivity.this, ok ? "Género agregado" : "Error al agregar", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetGenerosTask().execute();
            }
        }
    }

    // PUT
    private class PutGeneroTask extends AsyncTask<Genero, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Genero... generos) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_GENEROS + "/" + generos[0].getId());
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("PUT");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("id", generos[0].getId());
                obj.put("nombre", generos[0].getNombre());

                OutputStream os = con.getOutputStream();
                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(os));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                int code = con.getResponseCode();
                return code == 200 || code == 204;
            } catch (Exception e) { e.printStackTrace(); return false; }
            finally { if (con != null) con.disconnect(); }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(GenerosActivity.this, ok ? "Género actualizado" : "Error al actualizar", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetGenerosTask().execute();
            }
        }
    }

    // DELETE
    private class DeleteGeneroTask extends AsyncTask<Integer, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Integer... ids) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_GENEROS + "/" + ids[0]);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("DELETE");
                int code = con.getResponseCode();
                return code == 200 || code == 204;
            } catch (Exception e) { e.printStackTrace(); return false; }
            finally { if (con != null) con.disconnect(); }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(GenerosActivity.this, ok ? "Género eliminado" : "Error al eliminar", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetGenerosTask().execute();
            }
        }
    }
}
