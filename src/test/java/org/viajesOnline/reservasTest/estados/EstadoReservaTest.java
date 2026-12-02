package org.viajesOnline.reservasTest.estados;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.viajesOnline.items.Item;
import org.viajesOnline.documento.GestorDeDocumentos;
import org.viajesOnline.reservas.Reserva;
import org.viajesOnline.reservas.ObservadorCambioEstado;
import org.viajesOnline.reservas.DetalleReserva;
import org.viajesOnline.reservas.estados.*;
import org.viajesOnline.utils.Periodo;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EstadoReservaTest {

    private Item itemMock;
    private DetalleReserva detalleReservaMock;
    private GestorDeDocumentos gestor;
    private Periodo periodo;

    @BeforeEach
    void setUp() {
        itemMock = mock(Item.class);
        detalleReservaMock = mock(DetalleReserva.class);
        gestor = mock(GestorDeDocumentos.class);


        Periodo periodo = new Periodo(LocalDate.of(2026, 6, 2)
                        , LocalDate.of(2026, 6, 4));
    }

    @Test
    void estadoPorDefecto_agregarServicio() {
        EstadoReserva estadoPorDefecto = new EstadoReserva() {};

        assertThrows(UnsupportedOperationException.class, () -> {
            estadoPorDefecto.agregarServicio(itemMock, detalleReservaMock,periodo);
        });

        verifyNoInteractions(detalleReservaMock);
        verifyNoInteractions(itemMock);
    }

    @Test
    void confirmada_agregarServicio() {
        EstadoReserva estadoConfirmada = new Confirmada();

        assertThrows(UnsupportedOperationException.class, () -> {
            estadoConfirmada.agregarServicio(itemMock, detalleReservaMock,periodo);
        });

        verifyNoInteractions(detalleReservaMock);
    }

    @Test
    void solicitudPendiente_agregarServicio() {
        EstadoReserva solicitudPendiente = new SolicitudPendiente();
        when(itemMock.estaDisponibleEn(periodo)).thenReturn(true);
        solicitudPendiente.agregarServicio(itemMock,detalleReservaMock,periodo);

        verify(detalleReservaMock, times(1)).agregarItem(itemMock, periodo);
    }

    @Test
    void solicitudPendiente_noAgregaUnServicioNoVigenteEnElPeriodo() {
        EstadoReserva solicitudPendiente = new SolicitudPendiente();
        when(itemMock.estaDisponibleEn(periodo)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> solicitudPendiente.agregarServicio(itemMock, detalleReservaMock, periodo));

        verify(detalleReservaMock, never()).agregarItem(itemMock,periodo);
    }

    @Test
    void default_siguiente() {
        EstadoReserva estado = new EstadoReserva() {};
        assertThrows(UnsupportedOperationException.class, () -> estado.siguiente(mock(Reserva.class)));
    }

    @Test
    void default_cancelar() {
        EstadoReserva estado = new EstadoReserva() {};
        Reserva contextoMock = mock(Reserva.class);
        estado.cancelar(contextoMock);

        verify(contextoMock).setEstadoActual(any(Cancelada.class));
    }

    @Test
    void default_notificar() {
        EstadoReserva estado = new EstadoReserva() {};
        Reserva contextoMock = mock(Reserva.class);
        ObservadorCambioEstado observerMock = mock(ObservadorCambioEstado.class);

        assertDoesNotThrow(() -> estado.notificar(gestor, contextoMock, observerMock));
        verifyNoInteractions(observerMock);
    }

    @Test
    void default_tasasReembolsables() {
        EstadoReserva estado = new EstadoReserva() {};
        Reserva r = mock(Reserva.class);
        assertEquals(0.0, estado.tasasReembolsables(r));
    }
}

