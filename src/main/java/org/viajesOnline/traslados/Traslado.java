package org.viajesOnline.traslados;

import org.viajesOnline.reservas.Reserva;

public class Traslado {

    private Costo tipoTraslado;
    private Reserva reserva;
    private int cantPasajeros;

    public Traslado(Costo tipoTraslado, int cantPasajeros, Reserva reserva){

        this.setReserva(reserva);
        this.setTraslado(tipoTraslado);
        this.setCantPasajeros(cantPasajeros);
    }

    public void setCantPasajeros(int cantPasajeros) {this.cantPasajeros = cantPasajeros;}

    public void setReserva(Reserva reserva){this.reserva = reserva;}

    public void setTraslado(Costo tipoTraslado){this.tipoTraslado = tipoTraslado;}

    public double costoParaTipoDeTraslado(){

        return tipoTraslado.calcularCosto(this);
    }

    public float precioReserva(){return reserva.precioFinalReserva();}

    public int cantPasajeros(){return this.cantPasajeros;}

}
