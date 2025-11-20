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
public class DirectoresActivity extends AppCompatActivity {

    private static final String URL_DIRECTORES = ApiConfig.BASE_URL + "Directores";

    private EditText edtDirId, edtDirNombre, edtDirNacionalidad;
    private Button btnDirGuardar, btnDirActualizar, btnDirEliminar, btnDirLimpiar;
    private ListView listDirectores;

    private ArrayList<Director> listaDirectores = new ArrayList<>();
    private DirectorAdapter adapter;
    private Director directorSeleccionado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_directores);

        edtDirId = findViewById(R.id.edtDirId);
        edtDirNombre = findViewById(R.id.edtDirNombre);
        edtDirNacionalidad = findViewById(R.id.edtDirNacionalidad);

        btnDirGuardar = findViewById(R.id.btnDirGuardar);
        btnDirActualizar = findViewById(R.id.btnDirActualizar);
        btnDirEliminar = findViewById(R.id.btnDirEliminar);
        btnDirLimpiar = findViewById(R.id.btnDirLimpiar);

        listDirectores = findViewById(R.id.listDirectores);

        adapter = new DirectorAdapter(this, listaDirectores);
        listDirectores.setAdapter(adapter);

        new GetDirectoresTask().execute();

        btnDirGuardar.setOnClickListener(v -> {
            String nombre = edtDirNombre.getText().toString().trim();
            String nac = edtDirNacionalidad.getText().toString().trim();

            if (nombre.isEmpty()) {
                Toast.makeText(this, "Ingrese nombre", Toast.LENGTH_SHORT).show();
                return;
            }

            Director d = new Director();
            d.setNombre(nombre);
            d.setNacionalidad(nac);
            new PostDirectorTask().execute(d);
        });

        btnDirActualizar.setOnClickListener(v -> {
            if (directorSeleccionado == null) {
                Toast.makeText(this, "Seleccione un director", Toast.LENGTH_SHORT).show();
                return;
            }

            directorSeleccionado.setNombre(edtDirNombre.getText().toString());
            directorSeleccionado.setNacionalidad(edtDirNacionalidad.getText().toString());

            new PutDirectorTask().execute(directorSeleccionado);
        });

        btnDirEliminar.setOnClickListener(v -> {
            if (directorSeleccionado == null) {
                Toast.makeText(this, "Seleccione un director", Toast.LENGTH_SHORT).show();
                return;
            }
            new DeleteDirectorTask().execute(directorSeleccionado.getId());
        });

        btnDirLimpiar.setOnClickListener(v -> limpiar());

        listDirectores.setOnItemClickListener((a, v, pos, id) -> {
            directorSeleccionado = listaDirectores.get(pos);
            edtDirId.setText(String.valueOf(directorSeleccionado.getId()));
            edtDirNombre.setText(directorSeleccionado.getNombre());
            edtDirNacionalidad.setText(directorSeleccionado.getNacionalidad());
        });
    }

    private void limpiar() {
        edtDirId.setText("");
        edtDirNombre.setText("");
        edtDirNacionalidad.setText("");
        directorSeleccionado = null;
    }

    // GET
    private class GetDirectoresTask extends AsyncTask<Void, Void, ArrayList<Director>> {
        @Override
        protected ArrayList<Director> doInBackground(Void... voids) {
            ArrayList<Director> lista = new ArrayList<>();
            HttpURLConnection con = null;
            BufferedReader reader = null;
            try {
                URL url = new URL(URL_DIRECTORES);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("GET");

                if (con.getResponseCode() == 200) {
                    reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);

                    JSONArray array = new JSONArray(sb.toString());

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject o = array.getJSONObject(i);
                        Director d = new Director(
                                o.getInt("id"),
                                o.getString("nombre"),
                                o.optString("nacionalidad", "")
                        );
                        lista.add(d);
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
            return lista;
        }

        @Override
        protected void onPostExecute(ArrayList<Director> result) {
            listaDirectores.clear();
            listaDirectores.addAll(result);
            adapter.notifyDataSetChanged();
        }
    }

    // POST
    private class PostDirectorTask extends AsyncTask<Director, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Director... dirs) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_DIRECTORES);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("nombre", dirs[0].getNombre());
                obj.put("nacionalidad", dirs[0].getNacionalidad());

                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(con.getOutputStream()));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                return con.getResponseCode() == 201 || con.getResponseCode() == 200;
            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(DirectoresActivity.this, ok ? "Director agregado" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetDirectoresTask().execute();
            }
        }
    }

    // PUT
    private class PutDirectorTask extends AsyncTask<Director, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Director... dirs) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_DIRECTORES + "/" + dirs[0].getId());
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("PUT");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("id", dirs[0].getId());
                obj.put("nombre", dirs[0].getNombre());
                obj.put("nacionalalidad", dirs[0].getNacionalidad());

                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(con.getOutputStream()));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                return con.getResponseCode() == 204 || con.getResponseCode() == 200;
            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(DirectoresActivity.this, ok ? "Director actualizado" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetDirectoresTask().execute();
            }
        }
    }

    // DELETE
    private class DeleteDirectorTask extends AsyncTask<Integer, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Integer... ids) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_DIRECTORES + "/" + ids[0]);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("DELETE");
                return con.getResponseCode() == 204 || con.getResponseCode() == 200;
            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(DirectoresActivity.this, ok ? "Director eliminado" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetDirectoresTask().execute();
            }
        }
    }
}
