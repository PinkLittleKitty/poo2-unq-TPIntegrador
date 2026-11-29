package org.viajesOnline.trasladoTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.viajesOnline.reservas.Reserva;
import org.viajesOnline.traslados.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class TrasladoTest {

    private Traslado traslado;

    private TrasladoVip trasladoVipMock;
    private TrasladoVip otroTrasladoVipMock;
    private Reserva reservaMock;
    private Reserva nuevaReservaMock;
    private AdaptadorTrasladoVip adaptadorTrasladoVip;

    @BeforeEach
    void setUp() {

        reservaMock = mock(Reserva.class);
        trasladoVipMock = mock(TrasladoVip.class);
        otroTrasladoVipMock = mock(TrasladoVip.class);
        adaptadorTrasladoVip = new AdaptadorTrasladoVip(trasladoVipMock);

        traslado = new Traslado(adaptadorTrasladoVip,4,reservaMock);
    }

    @Test
    void costoVipConReservaDe1000Es900() {
        when(reservaMock.precioFinalReserva()).thenReturn(1000f);

        when(trasladoVipMock.calcularCosto(1000f)).thenReturn(900f);


        assertEquals(900f, traslado.costoParaTipoDeTraslado(), 0.001f);

        verify(reservaMock).precioFinalReserva();
        verify(trasladoVipMock).calcularCosto(1000f);
    }

    @Test
    void CambioEltrasladoAlADAPTADOREnElMismoContextoTrasladoTieneUnaReservaConPrecioDe1000PCalculaYda900() {

        when(reservaMock.precioFinalReserva()).thenReturn(1000f);
        when(trasladoVipMock.calcularCosto(1000.0f)).thenReturn(900f);

        float costo = (float) traslado.costoParaTipoDeTraslado();
        assertEquals(900f, costo,0.001f);
        verify(reservaMock).precioFinalReserva();
        verify(trasladoVipMock).calcularCosto(1000f);
    }

    @Test
    void cantPasajeros() {
        assertEquals(4, traslado.cantPasajeros());
    }

}


