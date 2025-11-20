package com.ap_consumo_api;

import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.List;

public class SalaAdapter extends ArrayAdapter<Sala> {

    public SalaAdapter(Context context, List<Sala> salas) {
        super(context, android.R.layout.simple_list_item_2, android.R.id.text1, salas);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = super.getView(position, convertView, parent);
        TextView t1 = v.findViewById(android.R.id.text1);
        TextView t2 = v.findViewById(android.R.id.text2);

        Sala s = getItem(position);
        if (s != null) {
            t1.setText(s.getNombre());
            t2.setText("ID: " + s.getId() + " | Cap: " + s.getCapacidad());
        }
        return v;
    }
}
