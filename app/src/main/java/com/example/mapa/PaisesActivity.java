package com.example.mapa;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mapa.WebServices.Asynchtask;
import com.example.mapa.WebServices.WebService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PaisesActivity extends AppCompatActivity implements Asynchtask {

    GridView gridPaises;
    ArrayList<Country> listaPaises = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.paises);

        gridPaises = findViewById(R.id.gridPaises);

        Map<String, String> datos = new HashMap<String, String>();
        WebService ws = new WebService(
                "https://api.countrylayer.com/v2/all?access_key=64f2f4442da2ba7d2200476f5052d3fd",
                datos, PaisesActivity.this, PaisesActivity.this);
        ws.execute("GET");

        gridPaises.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Country selected = listaPaises.get(position);
                Intent intent = new Intent(PaisesActivity.this, DetallePaisActivity.class);
                intent.putExtra("name", selected.getName());
                intent.putExtra("alpha2Code", selected.getAlpha2Code());
                startActivity(intent);
            }
        });
    }

    @Override
    public void processFinish(String result) throws JSONException {
        if (result.startsWith("ERROR")) {
            Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONArray jsonArray = new JSONArray(result);
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject obj = jsonArray.getJSONObject(i);
            String name = obj.getString("name");
            String alpha2Code = obj.getString("alpha2Code");
            listaPaises.add(new Country(name, alpha2Code));
        }

        CountryAdapter adapter = new CountryAdapter(this, listaPaises);
        gridPaises.setAdapter(adapter);
    }
}