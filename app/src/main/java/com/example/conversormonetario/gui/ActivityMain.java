package com.example.conversormonetario.gui;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.android.volley.Request;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.conversormonetario.R;
import com.example.conversormonetario.core.Conversor;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ActivityMain extends AppCompatActivity {
  EditText txtPrecioDolar;
  EditText txtCantidad;
  EditText txtTotal;
  Button btnConDolar;
  Button btnActualizar;
  Button btnCompartirPrecioDolar;

    Conversor conversor;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        inicializarComponentes();
    }

    private void inicializarComponentes(){
        txtPrecioDolar= findViewById(R.id.txtPrecioDolar);
        txtCantidad= findViewById(R.id.txtCantidad);
        txtTotal= findViewById(R.id.txtTotal);
        btnConDolar= findViewById(R.id.btnConDolar);
        btnCompartirPrecioDolar= findViewById(R.id.btnCompartirPrecioDolar);
        conversor= new Conversor();
        btnConDolar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (camposValidos()) {
                    convertirEnPesos();
                } else {
                    // Mostrar un mensaje indicando que los campos son obligatorios
                    Snackbar.make(txtTotal, "" +
                            "Por favor, complete todos los campos", Snackbar.LENGTH_LONG).show();
                }
            }
        });
        btnCompartirPrecioDolar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                compartirPrecioDolar();
            }
        });


    }
    private boolean camposValidos() {
        // Verificar si los campos de entrada no están vacíos
        return !txtPrecioDolar.getText().toString().isEmpty() &&
                !txtCantidad.getText().toString().isEmpty();
    }
    public void convertirEnPesos(){
        double precioDolar= Double.valueOf(txtPrecioDolar.getText().toString());
        double cantidad= Double.valueOf(txtCantidad.getText().toString());
        double total= conversor.convertirDolaraPeso(precioDolar,cantidad);
        txtTotal.setText(""+ total);
        Snackbar.make(txtTotal,"Hiciste una Conversion", Snackbar.LENGTH_LONG).show();
    }
    public void convertirEnDolares(View v){
        double precioDolar= Double.valueOf(txtPrecioDolar.getText().toString());
        double cantidad= Double.valueOf(txtCantidad.getText().toString());
        double total= conversor.convertirPesoaDolar(precioDolar,cantidad);
        txtTotal.setText(""+ total);


    }
    public void consultarPrecio(View v){
        String url="https://v6.exchangerate-api.com/v6/1c88037ecc873501900449c9/latest/USD";
        RequestQueue rq = Volley.newRequestQueue(getBaseContext());
        //se usa un listener response para que no se trabe la aplicacion al hacer la peticion
        Response.Listener<String> rl = new Response.Listener<String>() {
            @Override
            public void onResponse(String response)
            {
                JsonObject json = (JsonObject) JsonParser.parseString(response);
                JsonObject con_rates = json.getAsJsonObject("conversion_rates");
                Double precioDolar = con_rates.get("MXN").getAsDouble();
                txtPrecioDolar.setText("" + precioDolar);
                Snackbar.make(txtPrecioDolar,"Precio del dolar actualizado",Snackbar.LENGTH_LONG);
            }
        };

        Response.ErrorListener rel =  new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                AlertDialog.Builder ab= new AlertDialog.Builder(ActivityMain.this);
                ab.setTitle("Error").setMessage("Error al consultar precio del dolar");
                ab.create().show();
            }
        };

        StringRequest sr = new StringRequest(Request.Method.GET,url,rl,rel);
        rq.add(sr);
    }

    private void compartirPrecioDolar(){
        String msj = "El precio del dolar el dia de hoy es : " +  txtPrecioDolar.getText().toString()
                + ". Atte:Paulina ";
        // los intents en android es cundao se intenta cambiar de pantalla
        Intent intentCompartir = new Intent();
        // accion predeterminada
        intentCompartir.setAction(Intent.ACTION_SEND);
        // los datos que se quieran compratir se ponen en los extra
        intentCompartir.putExtra(Intent.EXTRA_TEXT,msj);
        // tipo de dato que estas compartiendo
        intentCompartir.setType("text/plain");
         //nos va a disparar las vejtanitas donde los queremos compartir
        Intent intentSeleccionador = Intent.createChooser(intentCompartir, null);
        // incia la ventana donde dice que aplicacion la quieres enviar
        startActivity(intentSeleccionador);
    }

}