package com.example.conversormonetario.core;

public class Conversor {
    public double convertirPesoaDolar(double precioDolar,  double cantidad){

        return precioDolar/cantidad;
    }

    public double convertirDolaraPeso(double precioDolar, double cantidad){

        return precioDolar * cantidad;
    }
}
