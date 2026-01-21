package com.example.mapa;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.mapa.R;

import java.util.ArrayList;

public class CountryAdapter extends BaseAdapter {
    private final Context context;
    private final ArrayList<Country> countries;

    public CountryAdapter(Context context, ArrayList<Country> countries) {
        this.context = context;
        this.countries = countries;
    }

    @Override
    public int getCount() {
        return countries.size();
    }

    @Override
    public Object getItem(int position) {
        return countries.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_pais, parent, false);
        }

        Country country = countries.get(position);

        ImageView imgFlag = convertView.findViewById(R.id.imgFlag);
        TextView txtName = convertView.findViewById(R.id.txtName);

        txtName.setText(country.getName());
        
        Glide.with(context)
                .load(country.getFlagUrl())
                .into(imgFlag);

        return convertView;
    }
}