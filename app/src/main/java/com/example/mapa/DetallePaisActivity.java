package com.example.mapa;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.mapa.WebServices.Asynchtask;
import com.example.mapa.WebServices.WebService;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PolylineOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class DetallePaisActivity extends AppCompatActivity implements OnMapReadyCallback, Asynchtask {

    private GoogleMap mMap;
    private String countryName, alpha2Code;
    private TextView txtCapital, txtIso2, txtIsoNum, txtIso3, txtFips, txtTel, txtCenter, txtRectangle;
    private ImageView imgBandera;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_pais);

        countryName = getIntent().getStringExtra("name");
        alpha2Code = getIntent().getStringExtra("alpha2Code");

        ((TextView) findViewById(R.id.txtDetalleNombre)).setText(countryName);
        imgBandera = findViewById(R.id.imgDetalleBandera);
        txtCapital = findViewById(R.id.txtDetalleCapital);
        txtIso2 = findViewById(R.id.txtDetalleIso2);
        txtIsoNum = findViewById(R.id.txtDetalleIsoNum);
        txtIso3 = findViewById(R.id.txtDetalleIso3);
        txtFips = findViewById(R.id.txtDetalleFips);
        txtTel = findViewById(R.id.txtDetalleTel);
        txtCenter = findViewById(R.id.txtDetalleCenter);
        txtRectangle = findViewById(R.id.txtDetalleRectangle);

        Glide.with(this)
                .load("http://www.geognos.com/api/en/countries/flag/" + alpha2Code + ".png")
                .into(imgBandera);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapDetalle);
        mapFragment.getMapAsync(this);

        Map<String, String> datos = new HashMap<>();
        WebService ws = new WebService(
                "http://www.geognos.com/api/en/countries/info/" + alpha2Code + ".json",
                datos, this, this);
        ws.execute("GET");
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
    }

    @Override
    public void processFinish(String result) throws JSONException {
        if (result.startsWith("ERROR")) {
            Toast.makeText(this, "Error al cargar detalles", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject json = new JSONObject(result);
        JSONObject results = json.getJSONObject("Results");
        
        String capital = results.getJSONObject("Capital").getString("Name");
        String telPrefix = results.getString("TelPref");
        
        JSONObject countryCodes = results.getJSONObject("CountryCodes");
        String iso2 = countryCodes.getString("iso2");
        String iso3 = countryCodes.getString("iso3");
        String isoN = countryCodes.getString("isoN");
        String fips = countryCodes.getString("fips");

        JSONArray center = results.getJSONArray("GeoPt");
        double lat = center.getDouble(0);
        double lng = center.getDouble(1);

        JSONObject rect = results.getJSONObject("GeoRectangle");
        double west = rect.getDouble("West");
        double east = rect.getDouble("East");
        double north = rect.getDouble("North");
        double south = rect.getDouble("South");

        txtCapital.setText(capital);
        txtIso2.setText(iso2);
        txtIsoNum.setText(isoN);
        txtIso3.setText(iso3);
        txtFips.setText(fips);
        txtTel.setText(telPrefix);
        txtCenter.setText(lat + " " + lng);
        txtRectangle.setText(west + " " + north + " " + east + " " + south);

        if (mMap != null) {
            LatLng location = new LatLng(lat, lng);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 2));
            
            PolylineOptions rectangle = new PolylineOptions()
                    .add(new LatLng(north, west))
                    .add(new LatLng(north, east))
                    .add(new LatLng(south, east))
                    .add(new LatLng(south, west))
                    .add(new LatLng(north, west))
                    .width(5)
                    .color(Color.BLUE);
            mMap.addPolyline(rectangle);
        }
    }
}