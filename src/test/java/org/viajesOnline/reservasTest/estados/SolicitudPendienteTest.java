package org.viajesOnline.reservasTest.estados;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.viajesOnline.items.Item;
import org.viajesOnline.documento.GestorDeDocumentos;
import org.viajesOnline.reservas.*;
import org.viajesOnline.reservas.estados.*;
import org.viajesOnline.utils.Periodo;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class SolicitudPendienteTest {
    private SolicitudPendiente estado;
    private Reserva reservaMock;
    private DetalleReserva detalleReservaMock;
    private GestorDeDocumentos gestor;
    private Item itemMock;
    private Periodo periodo;

    @BeforeEach
    void setUp() {
        estado = new SolicitudPendiente();
        reservaMock = mock(Reserva.class);
        detalleReservaMock = mock(DetalleReserva.class);
        gestor = mock(GestorDeDocumentos.class);
        itemMock = mock(Item.class);

        when (reservaMock.getDetalle()).thenReturn(detalleReservaMock);

        Periodo periodo = new Periodo(LocalDate.of(2026, 6, 2)
                , LocalDate.of(2026, 6, 4));
    }

    @Test
    void siguiente() {
        estado.siguiente(reservaMock);

        verify(reservaMock).setEstadoActual(any(Confirmada.class));

        verify(reservaMock).decrementarCupo();
    }

    @Test
    void agregarServicio() {
        Item itemMock = mock(Item.class);

        when(itemMock.estaDisponibleEn(periodo)).thenReturn(true);
        estado.agregarServicio(itemMock, detalleReservaMock,periodo);

        verify(detalleReservaMock).agregarItem(itemMock,periodo);
    }

    @Test
    void cancelar() {
        estado.cancelar(reservaMock);

        verify(reservaMock).setEstadoActual(any(Cancelada.class));
    }

    @Test
    void notificar() {
        ObservadorCambioEstado observadorMock = mock(ObservadorCambioEstado.class);

        estado.notificar(gestor, reservaMock, observadorMock);

        verify(observadorMock, times(1)).reservaPendiente(reservaMock);
    }

    @Test
    void solicitudPendiente_agregarServicio() {
        EstadoReserva solicitudPendiente = new SolicitudPendiente();
        when(itemMock.estaDisponibleEn(periodo)).thenReturn(true);
        solicitudPendiente.agregarServicio(itemMock,detalleReservaMock,periodo);

        verify(detalleReservaMock, times(1)).agregarItem(itemMock,periodo);
    }

    @Test
    void solicitudPendiente_noAgregaUnServicioNoVigenteEnElPeriodo() {
        EstadoReserva solicitudPendiente = new SolicitudPendiente();
        when(itemMock.estaDisponibleEn(periodo)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> solicitudPendiente.agregarServicio(itemMock, detalleReservaMock, periodo));

        verify(detalleReservaMock, never()).agregarItem(itemMock,periodo);
    }

}
