
package com.example.preciosluz;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView txtFecha;
    private ListView listPrecios;
    private DatabaseHelper databaseHelper;
    private PrecioLuzService servicio;

    private final String PREFS = "PreferenciasPrecios";
    private final String ULTIMA_FECHA = "ultimaFecha";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtFecha = findViewById(R.id.txtFecha);
        listPrecios = findViewById(R.id.listPrecios);

        databaseHelper = new DatabaseHelper(this);
        servicio = RetrofitClient.getClient().create(PrecioLuzService.class);

        comprobarPrecios();
    }

    private void comprobarPrecios() {

        String hoy = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.getDefault()
        ).format(new Date());

        SharedPreferences preferencias =
                getSharedPreferences(PREFS, MODE_PRIVATE);

        String ultimaFecha = preferencias.getString(ULTIMA_FECHA, "");

        if (hoy.equals(ultimaFecha)) {
            mostrarPrecios(hoy);
        } else {
            descargarPrecios(hoy);
        }
    }

    private void descargarPrecios(String hoy) {

        txtFecha.setText("Consultando precios...");

        String inicio = hoy + "T00:00:00+01:00";
        String fin = hoy + "T23:59:59+01:00";

        servicio.getPrecios(inicio, fin, 8741).enqueue(
                new Callback<PrecioLuzResponse>() {

                    @Override
                    public void onResponse(
                            Call<PrecioLuzResponse> call,
                            Response<PrecioLuzResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().getIndicator() != null
                                && response.body().getIndicator().getValues() != null) {

                            ArrayList<PrecioLuz> precios = new ArrayList<>();

                            for (PrecioLuzResponse.Valor valor :
                                    response.body().getIndicator().getValues()) {

                                if (valor.getGeo_id() == 8741) {

                                    String fechaHora = valor.getDatetime();
                                    String fecha = fechaHora.substring(0, 10);
                                    String hora = fechaHora.substring(11, 16);

                                    precios.add(new PrecioLuz(
                                            fecha,
                                            hora,
                                            valor.getValue()
                                    ));
                                }
                            }

                            if (!precios.isEmpty()) {
                                databaseHelper.guardarPrecios(precios);

                                getSharedPreferences(PREFS, MODE_PRIVATE)
                                        .edit()
                                        .putString(ULTIMA_FECHA, hoy)
                                        .apply();

                                mostrarPrecios(hoy);
                            } else {
                                txtFecha.setText("La API no ha devuelto precios.");
                            }

                        } else {
                            txtFecha.setText(
                                    "Error al consultar la API: " + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PrecioLuzResponse> call,
                            Throwable t) {

                        txtFecha.setText("Error de conexión: " + t.getMessage());
                    }
                });
    }

    private void mostrarPrecios(String fecha) {

        ArrayList<PrecioLuz> precios =
                databaseHelper.obtenerPrecios(fecha);

        ArrayList<String> lista = new ArrayList<>();

        for (PrecioLuz precio : precios) {
            lista.add(
                    precio.getHora() + "  -  "
                            + precio.getPrecio() + " €/MWh"
            );
        }

        txtFecha.setText("Precios de la luz: " + fecha);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                lista
        );

        listPrecios.setAdapter(adapter);
    }
}
