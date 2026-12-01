package org.viajesOnline.reservas.estados;

import org.viajesOnline.items.Item;
import org.viajesOnline.documento.GestorDeDocumentos;
import org.viajesOnline.reservas.DetalleReserva;
import org.viajesOnline.reservas.Reserva;
import org.viajesOnline.reservas.ObservadorCambioEstado;
import org.viajesOnline.utils.Periodo;

public class SolicitudPendiente extends EstadoReserva {
    @Override
    public void siguiente(Reserva r) {
        r.decrementarCupo();
        Confirmada confirmada = new Confirmada();
        r.setEstadoActual(confirmada);
    }

    @Override
    public void agregarServicio(Item servicio, DetalleReserva detalleReserva, Periodo periodo) {
        if (!servicio.estaVigenteEn(periodo)) {
            throw new IllegalArgumentException("El servicio no está vigente en el período de la reserva.");
        }
        detalleReserva.agregarItem(servicio);
    }

    @Override
    public void notificar(GestorDeDocumentos gestor, Reserva reserva, ObservadorCambioEstado observador) {
        observador.reservaPendiente(reserva);
    }
}
