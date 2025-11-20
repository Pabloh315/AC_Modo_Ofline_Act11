package com.ap_consumo_api;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class PeliculaAdapter extends ArrayAdapter<Peliculas> {

    public PeliculaAdapter(Context context, List<Peliculas> peliculas) {
        super(context, 0, peliculas);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        Peliculas pelicula = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_pelicula, parent, false);
        }

        TextView tituloTextView = convertView.findViewById(R.id.tituloTextView);
        TextView detalleTextView = convertView.findViewById(R.id.detalleTextView);

        if (pelicula != null) {
            tituloTextView.setText(pelicula.getTitulo());
            String detalle = "Duración: " + pelicula.getDuracionMinutos()
                    + " min | GéneroId: " + pelicula.getGeneroId()
                    + " | DirectorId: " + pelicula.getDirectorId();
            detalleTextView.setText(detalle);
        }

        return convertView;
    }
}
