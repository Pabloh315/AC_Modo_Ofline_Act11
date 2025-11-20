package com.ap_consumo_api;

import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.List;

public class GeneroAdapter extends ArrayAdapter<Genero> {

    public GeneroAdapter(Context context, List<Genero> generos) {
        super(context, android.R.layout.simple_list_item_2, android.R.id.text1, generos);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = super.getView(position, convertView, parent);
        TextView text1 = v.findViewById(android.R.id.text1);
        TextView text2 = v.findViewById(android.R.id.text2);

        Genero g = getItem(position);
        if (g != null) {
            text1.setText(g.getNombre());
            text2.setText("ID: " + g.getId());
        }
        return v;
    }
}
