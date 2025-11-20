package com.ap_consumo_api;

import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.List;

public class SalaAsignadaAdapter extends ArrayAdapter<SalaAsignada> {

    public SalaAsignadaAdapter(Context context, List<SalaAsignada> lista) {
        super(context, android.R.layout.simple_list_item_2, android.R.id.text1, lista);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = super.getView(position, convertView, parent);
        TextView t1 = v.findViewById(android.R.id.text1);
        TextView t2 = v.findViewById(android.R.id.text2);

        SalaAsignada sa = getItem(position);
        if (sa != null) {
            t1.setText("SalaAsignada #" + sa.getId());
            t2.setText("PeliId: " + sa.getPeliculaId() +
                    " | SalaId: " + sa.getSalaId() +
                    " | " + sa.getHorario());
        }
        return v;
    }
}
