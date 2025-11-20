package com.ap_consumo_api;

import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.List;

public class DirectorAdapter extends ArrayAdapter<Director> {

    public DirectorAdapter(Context context, List<Director> lista) {
        super(context, android.R.layout.simple_list_item_2, android.R.id.text1, lista);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = super.getView(position, convertView, parent);
        TextView t1 = v.findViewById(android.R.id.text1);
        TextView t2 = v.findViewById(android.R.id.text2);

        Director d = getItem(position);
        if (d != null) {
            t1.setText(d.getNombre());
            t2.setText("ID: " + d.getId() + " | " + d.getNacionalidad());
        }

        return v;
    }
}
