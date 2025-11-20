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
public class BoletosActivity extends AppCompatActivity {

    private static final String URL_BOLETOS = ApiConfig.BASE_URL + "Boletos";
    private static final String URL_SALAS_ASIG = ApiConfig.BASE_URL + "SalasAsignadas";

    private EditText edtBolId, edtBolNombre, edtBolCarnet, edtBolCantidad;
    private Spinner spSalaAsignada;
    private Button btnBolGuardar, btnBolActualizar, btnBolEliminar, btnBolLimpiar;
    private ListView listBoletos;

    private ArrayList<Boleto> listaBoletos = new ArrayList<>();
    private BoletoAdapter adapter;

    private ArrayList<SalaAsignada> listaSalasAsignadas = new ArrayList<>();
    private ArrayAdapter<SalaAsignada> salasAsignadasAdapter;

    private Boleto boletoSeleccionado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_boletos);

        inicializarControles();

        adapter = new BoletoAdapter(this, listaBoletos);
        listBoletos.setAdapter(adapter);

        salasAsignadasAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaSalasAsignadas);
        salasAsignadasAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSalaAsignada.setAdapter(salasAsignadasAdapter);

        configurarEventos();

        new GetSalasAsignadasTask().execute();
        new GetBoletosTask().execute();
    }

    private void inicializarControles() {
        edtBolId = findViewById(R.id.edtBolId);
        edtBolNombre = findViewById(R.id.edtBolNombre);
        edtBolCarnet = findViewById(R.id.edtBolCarnet);
        edtBolCantidad = findViewById(R.id.edtBolCantidad);

        spSalaAsignada = findViewById(R.id.spSalaAsignadaBoleto);

        btnBolGuardar = findViewById(R.id.btnBolGuardar);
        btnBolActualizar = findViewById(R.id.btnBolActualizar);
        btnBolEliminar = findViewById(R.id.btnBolEliminar);
        btnBolLimpiar = findViewById(R.id.btnBolLimpiar);

        listBoletos = findViewById(R.id.listBoletos);
    }

    private void configurarEventos() {

        btnBolGuardar.setOnClickListener(v -> {
            Boleto b = obtenerFormulario(false);
            if (b != null) new PostBoletoTask().execute(b);
        });

        btnBolActualizar.setOnClickListener(v -> {
            Boleto b = obtenerFormulario(true);
            if (b != null) new PutBoletoTask().execute(b);
        });

        btnBolEliminar.setOnClickListener(v -> {
            if (boletoSeleccionado == null) {
                Toast.makeText(this, "Seleccione un boleto", Toast.LENGTH_SHORT).show();
                return;
            }
            new DeleteBoletoTask().execute(boletoSeleccionado.getId());
        });

        btnBolLimpiar.setOnClickListener(v -> limpiar());

        listBoletos.setOnItemClickListener((a, v, pos, id) -> {
            boletoSeleccionado = listaBoletos.get(pos);
            mostrarEnFormulario(boletoSeleccionado);
        });
    }

    private Boleto obtenerFormulario(boolean requireId) {
        try {
            int id = 0;
            if (requireId) {
                if (edtBolId.getText().toString().trim().isEmpty()) {
                    Toast.makeText(this, "ID requerido", Toast.LENGTH_SHORT).show();
                    return null;
                }
                id = Integer.parseInt(edtBolId.getText().toString().trim());
            }

            String nombre = edtBolNombre.getText().toString().trim();
            String carnet = edtBolCarnet.getText().toString().trim();
            String cantidadStr = edtBolCantidad.getText().toString().trim();

            SalaAsignada sa = (SalaAsignada) spSalaAsignada.getSelectedItem();

            if (nombre.isEmpty() || carnet.isEmpty() || cantidadStr.isEmpty() || sa == null) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
                return null;
            }

            Boleto b = new Boleto();
            b.setId(id);
            b.setNombreCliente(nombre);
            b.setCarnet(carnet);
            b.setCantidadSillas(Integer.parseInt(cantidadStr));
            b.setSalaAsignadaId(sa.getId());

            return b;

        } catch (Exception e) {
            Toast.makeText(this, "Datos inválidos", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void mostrarEnFormulario(Boleto b) {
        edtBolId.setText(String.valueOf(b.getId()));
        edtBolNombre.setText(b.getNombreCliente());
        edtBolCarnet.setText(b.getCarnet());
        edtBolCantidad.setText(String.valueOf(b.getCantidadSillas()));

        for (int i = 0; i < listaSalasAsignadas.size(); i++) {
            if (listaSalasAsignadas.get(i).getId() == b.getSalaAsignadaId()) {
                spSalaAsignada.setSelection(i);
                break;
            }
        }
    }

    private void limpiar() {
        edtBolId.setText("");
        edtBolNombre.setText("");
        edtBolCarnet.setText("");
        edtBolCantidad.setText("");
        boletoSeleccionado = null;
    }

    // ========================= GET SALAS ASIGNADAS =========================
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

            return lista;
        }

        @Override
        protected void onPostExecute(ArrayList<SalaAsignada> salasAsignadas) {
            listaSalasAsignadas.clear();
            listaSalasAsignadas.addAll(salasAsignadas);
            salasAsignadasAdapter.notifyDataSetChanged();
        }
    }

    // ========================= GET BOLETOS =========================
    private class GetBoletosTask extends AsyncTask<Void, Void, ArrayList<Boleto>> {
        @Override
        protected ArrayList<Boleto> doInBackground(Void... voids) {
            ArrayList<Boleto> lista = new ArrayList<>();
            HttpURLConnection con = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(URL_BOLETOS);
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

                        Boleto b = new Boleto();
                        b.setId(o.getInt("id"));
                        b.setNombreCliente(o.getString("nombreCliente"));
                        b.setCarnet(o.getString("carnet"));
                        b.setCantidadSillas(o.getInt("cantidadSillas"));
                        b.setSalaAsignadaId(o.getInt("salaAsignadaId"));

                        lista.add(b);
                    }
                }

            } catch (Exception e) { e.printStackTrace(); }

            return lista;
        }

        @Override
        protected void onPostExecute(ArrayList<Boleto> boletos) {
            listaBoletos.clear();
            listaBoletos.addAll(boletos);
            adapter.notifyDataSetChanged();
        }
    }

    // ========================= POST =========================
    private class PostBoletoTask extends AsyncTask<Boleto, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Boleto... bol) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_BOLETOS);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("nombreCliente", bol[0].getNombreCliente());
                obj.put("carnet", bol[0].getCarnet());
                obj.put("cantidadSillas", bol[0].getCantidadSillas());
                obj.put("salaAsignadaId", bol[0].getSalaAsignadaId());

                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(con.getOutputStream()));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                return con.getResponseCode() == 201 || con.getResponseCode() == 200;

            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(BoletosActivity.this, ok ? "Boleto registrado" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetBoletosTask().execute();
            }
        }
    }

    // ========================= PUT =========================
    private class PutBoletoTask extends AsyncTask<Boleto, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Boleto... bol) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_BOLETOS + "/" + bol[0].getId());
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("PUT");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("id", bol[0].getId());
                obj.put("nombreCliente", bol[0].getNombreCliente());
                obj.put("carnet", bol[0].getCarnet());
                obj.put("cantidadSillas", bol[0].getCantidadSillas());
                obj.put("salaAsignadaId", bol[0].getSalaAsignadaId());

                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(con.getOutputStream()));
                bw.write(obj.toString());
                bw.flush();
                bw.close();

                return con.getResponseCode() == 200 || con.getResponseCode() == 204;

            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(BoletosActivity.this, ok ? "Boleto actualizado" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetBoletosTask().execute();
            }
        }
    }

    // ========================= DELETE =========================
    private class DeleteBoletoTask extends AsyncTask<Integer, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Integer... ids) {
            HttpURLConnection con = null;
            try {
                URL url = new URL(URL_BOLETOS + "/" + ids[0]);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("DELETE");
                return con.getResponseCode() == 200 || con.getResponseCode() == 204;
            } catch (Exception e) { e.printStackTrace(); return false; }
        }

        @Override
        protected void onPostExecute(Boolean ok) {
            Toast.makeText(BoletosActivity.this, ok ? "Boleto eliminado" : "Error", Toast.LENGTH_SHORT).show();
            if (ok) {
                limpiar();
                new GetBoletosTask().execute();
            }
        }
    }
}
