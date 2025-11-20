package com.ap_consumo_api;

import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.List;

public class BoletoAdapter extends ArrayAdapter<Boleto> {

    public BoletoAdapter(Context context, List<Boleto> lista) {
        super(context, android.R.layout.simple_list_item_2, android.R.id.text1, lista);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = super.getView(position, convertView, parent);
        TextView t1 = v.findViewById(android.R.id.text1);
        TextView t2 = v.findViewById(android.R.id.text2);

        Boleto b = getItem(position);
        if (b != null) {
            t1.setText(b.getNombreCliente() + " (" + b.getCantidadSillas() + " sillas)");
            t2.setText("SalaAsignadaId: " + b.getSalaAsignadaId() + " | CI: " + b.getCarnet());
        }
        return v;
    }
}
