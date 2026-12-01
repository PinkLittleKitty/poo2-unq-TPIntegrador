package org.viajesOnline.utilsTest;
import static org.assertj.core.api.Assertions.assertThat;
import org.apache.commons.lang3.BooleanUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.viajesOnline.items.Categoria;
import org.viajesOnline.items.Item;
import org.viajesOnline.items.Paquete;
import org.viajesOnline.items.ServicioIndividual;
import org.viajesOnline.reservas.Cupo;
import org.viajesOnline.reservas.DetalleReserva;
import org.viajesOnline.reservas.Reserva;
import org.viajesOnline.utils.CalendarioCupos;
import org.viajesOnline.utils.Periodo;
import org.viajesOnline.utils.Usuario;

import java.time.LocalDate;

import static org.mockito.Mockito.mock;

import static org.junit.jupiter.api.Assertions.assertTrue;


class CalendarioCuposTest {

    private static final int CUPO_INICIAL = 10;

    private Periodo vigencia;
    private CalendarioCupos calendario;

    @BeforeEach
    void setUp() {
        vigencia = new Periodo(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10));
        calendario = new CalendarioCupos(vigencia, CUPO_INICIAL);
    }

    @Test
    void estaDisponibleEnUnPeriodoDentroDeLaVigenciaConCupo() {
        Periodo pedido = new Periodo(LocalDate.of(2026, 6, 2), LocalDate.of(2026, 6, 4));

        assertThat(calendario.estaDisponibleEn(pedido)).isTrue();
    }


}

/*
public class CalendarioCupoTest {

    private Item hotelCentral;
    private Item excursionMuseo;
    private Item packEscapadaUrbana;

    private Reserva unaReserva;
    private Usuario unUsuario;
    private DetalleReserva unDetalleReserva;

    private CalendarioCupos unCalendario;
    private Periodo unPeriodo;
    private Cupo unCupo;
    private Categoria unaCategoria;

    @BeforeEach
    void setUp(){

        int cupoInicial = 10;

       Item hotel = mock(ServicioIndividual.class);
       Item excursionMuseo = mock(ServicioIndividual.class);
       Item packEscapadaUrbana = mock(Paquete.class);

       Reserva unaReserva = mock(Reserva.class);
       Usuario unUsuario = mock(Usuario.class);
       DetalleReserva unDetalleReserva = mock(DetalleReserva.class);
       Periodo unPeriodo = mock(Periodo.class);
       Cupo unCupo = mock(Cupo.class);
       Categoria unaCategoria = mock(Categoria.class);

       CalendarioCupos unCalendario = new CalendarioCupos(unPeriodo,cupoInicial);



       Item item = new ServicioIndividual("Hotel"
                    ,"Descripción"
                    ,unCalendario
                    ,123
                    ,"ProveedorA"
                    ,150
                    ,unaCategoria);

        Periodo periodoVigente = new Periodo(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10));

    }

    @Test
    void ejemplo(){

    }

}
*/