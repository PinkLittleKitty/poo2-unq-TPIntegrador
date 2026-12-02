package org.viajesOnline.utilsTest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.viajesOnline.reservas.Cupo;
import org.viajesOnline.utils.CalendarioCupos;
import org.viajesOnline.utils.Periodo;
import java.time.LocalDate;
import java.util.Map;

class CalendarioCuposTest {

    private static final int CUPO_INICIAL = 10;

    private Periodo vigencia;
    private CalendarioCupos calendario;

    // ---------- constructor / getters simples ----------
    private static LocalDate junio(int dia) {
        return LocalDate.of(2026, 6, dia);
    }

    private static Periodo periodo(int diaInicio, int diaFin) {
        return new Periodo(junio(diaInicio), junio(diaFin));
    }

    private void agotar(Periodo periodo) {
        for (int i = 0; i < CUPO_INICIAL; i++) {
            calendario.decrementarCupo(periodo);
        }
    }

    @BeforeEach
    void setUp() {
        vigencia = new Periodo(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10));
        calendario = new CalendarioCupos(vigencia, CUPO_INICIAL);

    }

    // ---------- validaciones del constructor (asumen las validaciones sugeridas) ----------

    @Test
    void noSePuedeCrearUnCalendarioSinPeriodo() {
        assertThatThrownBy(() -> new CalendarioCupos(null, CUPO_INICIAL))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void noSePuedeCrearUnCalendarioConCupoInicialNegativo() {
        assertThatThrownBy(() -> new CalendarioCupos(vigencia, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void elConstructorCreaUnCupoPorCadaDiaDeLaVigencia() {
        assertThat(calendario.getCuposPorDia()).hasSize(10);
        assertThat(calendario.getCuposPorDia().keySet())
                .containsExactlyInAnyOrderElementsOf(vigencia.fechas());
    }

    @Test
    void todosLosDiasArrancanConElCupoInicial() {
        assertThat(calendario.getCuposPorDia().values())
                .allSatisfy(cupo -> assertThat(cupo.getCupoDisponible()).isEqualTo(CUPO_INICIAL));
    }

    @Test
    void getPeriodoVigenciaDevuelveElPeriodoDeCreacion() {
        assertThat(calendario.getPeriodoVigencia()).isEqualTo(vigencia);
    }

    @Test
    void getCupoPorDiaInicialDevuelveElValorDeCreacion() {
        assertThat(calendario.getCupoPorDiaInicial()).isEqualTo(CUPO_INICIAL);
    }

    // ---------- estaDisponibleEn ----------

    @Test
    void estaDisponibleEnLanzaExcepcionSiElPeriodoEsNulo() {
        assertThatThrownBy(() -> calendario.estaDisponibleEn(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("El período no puede ser nulo.");
    }

    @Test
    void estaDisponibleEnUnPeriodoDeUnSoloDiaEnElPrimerDiaDeLaVigencia() {
        assertThat(calendario.estaDisponibleEn(periodo(1, 1))).isTrue();
    }

    @Test
    void estaDisponibleEnUnPeriodoDeUnSoloDiaEnElUltimoDiaDeLaVigencia() {
        assertThat(calendario.estaDisponibleEn(periodo(10, 10))).isTrue();
    }

    @Test
    void noEstaDisponibleEnElDiaInmediatamenteAnteriorALaVigencia() {
        Periodo pedido = new Periodo(LocalDate.of(2026, 5, 31), LocalDate.of(2026, 5, 31));

        assertThat(calendario.estaDisponibleEn(pedido)).isFalse();
    }

    @Test
    void noEstaDisponibleEnElDiaInmediatamentePosteriorALaVigencia() {
        Periodo pedido = new Periodo(LocalDate.of(2026, 6, 11), LocalDate.of(2026, 6, 11));

        assertThat(calendario.estaDisponibleEn(pedido)).isFalse();
    }

    @Test
    void estaDisponibleEnRechazaSinRecorrerLasFechasSiLaVigenciaNoContieneElPeriodo() {
        Periodo vigenciaMock = mock(Periodo.class);
        Periodo pedido = mock(Periodo.class);
        when(vigenciaMock.contiene(pedido)).thenReturn(false);
        CalendarioCupos otroCalendario = new CalendarioCupos(vigenciaMock, CUPO_INICIAL);

        assertThat(otroCalendario.estaDisponibleEn(pedido)).isFalse();

        verify(pedido, never()).fechas();
    }

    // ---------- decrementarCupo ----------

    @Test
    void decrementarCupoBajaEnUnoCadaDiaDelPeriodo() {
        calendario.decrementarCupo(periodo(2, 4));

        assertThat(calendario.getCuposPorDia(periodo(2, 4)).values())
                .allSatisfy(cupo -> assertThat(cupo.getCupoDisponible()).isEqualTo(CUPO_INICIAL - 1));
    }

    @Test
    void decrementarCupoNoAfectaLosDiasFueraDelPeriodo() {
        calendario.decrementarCupo(periodo(2, 4));

        assertThat(calendario.getCupoDelDia(junio(1)).getCupoDisponible()).isEqualTo(CUPO_INICIAL);
        assertThat(calendario.getCupoDelDia(junio(5)).getCupoDisponible()).isEqualTo(CUPO_INICIAL);
    }

    @Test
    void decrementarCupoVariasVecesAcumulaLaBaja() {
        calendario.decrementarCupo(periodo(2, 3));
        calendario.decrementarCupo(periodo(3, 4));

        assertThat(calendario.getCupoDelDia(junio(2)).getCupoDisponible()).isEqualTo(CUPO_INICIAL - 1);
        assertThat(calendario.getCupoDelDia(junio(3)).getCupoDisponible()).isEqualTo(CUPO_INICIAL - 2);
        assertThat(calendario.getCupoDelDia(junio(4)).getCupoDisponible()).isEqualTo(CUPO_INICIAL - 1);
    }

    @Test
    void decrementarCupoLanzaExcepcionSiUnDiaNoTieneCupo() {
        agotar(periodo(3, 3));

        assertThatThrownBy(() -> calendario.decrementarCupo(periodo(2, 4)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No hay cupo suficiente para el periodo solicitado");
    }

    @Test
    void decrementarCupoFallidoNoModificaNingunDia() {
        agotar(periodo(3, 3));

        assertThatThrownBy(() -> calendario.decrementarCupo(periodo(2, 4)))
                .isInstanceOf(IllegalStateException.class);

        assertThat(calendario.getCupoDelDia(junio(2)).getCupoDisponible()).isEqualTo(CUPO_INICIAL);
        assertThat(calendario.getCupoDelDia(junio(4)).getCupoDisponible()).isEqualTo(CUPO_INICIAL);
    }

    // ---------- incrementarCupo ----------

    @Test
    void incrementarCupoDevuelveElCupoQueSeHabiaDecrementado() {
        calendario.decrementarCupo(periodo(2, 4));

        calendario.incrementarCupo(periodo(2, 4));

        assertThat(calendario.getCuposPorDia(periodo(2, 4)).values())
                .allSatisfy(cupo -> assertThat(cupo.getCupoDisponible()).isEqualTo(CUPO_INICIAL));
    }

    @Test
    void incrementarCupoNoAfectaLosDiasFueraDelPeriodo() {
        calendario.decrementarCupo(periodo(1, 5));

        calendario.incrementarCupo(periodo(2, 3));

        assertThat(calendario.getCupoDelDia(junio(1)).getCupoDisponible()).isEqualTo(CUPO_INICIAL - 1);
        assertThat(calendario.getCupoDelDia(junio(4)).getCupoDisponible()).isEqualTo(CUPO_INICIAL - 1);
    }

    @Test
    void incrementarCupoIgnoraLosDiasFueraDeLaVigencia() {

        //porque calendario tiene vigencia y vigencia es del 6 al 10
        calendario.decrementarCupo(periodo(1, 2));
        Periodo pedido = new Periodo(LocalDate.of(2026, 5, 31), junio(2));

        calendario.incrementarCupo(pedido);

        assertThat(calendario.getCupoDelDia(junio(1)).getCupoDisponible()).isEqualTo(CUPO_INICIAL);
        assertThat(calendario.getCupoDelDia(junio(2)).getCupoDisponible()).isEqualTo(CUPO_INICIAL);
        assertThat(calendario.getCuposPorDia()).hasSize(10);
    }

     // ---------- getCuposPorDia() ----------

    @Test
    void getCuposPorDiaDevuelveTodosLosDiasDeLaVigencia() {
        assertThat(calendario.getCuposPorDia()).hasSize(10)
                .containsKeys(junio(1), junio(10));
    }

    @Test
    void getCuposPorDiaDevuelveUnMapaNoModificable() {
        Map<LocalDate, Cupo> cupos = calendario.getCuposPorDia();

        assertThatThrownBy(() -> cupos.remove(junio(1)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    // ---------- getCupoDelDia ----------

    @Test
    void getCupoDelDiaDevuelveElCupoInicialDeUnDiaVigente() {
        assertThat(calendario.getCupoDelDia(junio(5)).getCupoDisponible()).isEqualTo(CUPO_INICIAL);
    }

    @Test
    void getCupoDelDiaReflejaLosDecrementos() {
        calendario.decrementarCupo(periodo(5, 5));

        assertThat(calendario.getCupoDelDia(junio(5)).getCupoDisponible()).isEqualTo(CUPO_INICIAL - 1);
    }

    @Test
    void getCupoDelDiaFueraDeVigenciaDevuelveCupoVacio() {
        assertThat(calendario.getCupoDelDia(LocalDate.of(2026, 7, 1)).getCupoDisponible()).isZero();
    }

    // ---------- getCupoEn (asume la versión corregida: cuello de botella) ----------

    @Test
    void getCupoEnDevuelveElCupoDelPeriodoCuandoTodosLosDiasSonIguales() {
        assertThat(calendario.getCupoEn(periodo(2, 4)).getCupoDisponible()).isEqualTo(CUPO_INICIAL);
    }

    @Test
    void getCupoEnDevuelveElDiaConMenosDisponibilidad() {
        calendario.decrementarCupo(periodo(3, 3));
        calendario.decrementarCupo(periodo(3, 3));
        calendario.decrementarCupo(periodo(3, 3));

        assertThat(calendario.getCupoEn(periodo(2, 4)).getCupoDisponible()).isEqualTo(CUPO_INICIAL - 3);
    }

    @Test
    void getCupoEnNoConsideraElPrimerDiaUnicamente() {
        calendario.decrementarCupo(periodo(4, 4));

        assertThat(calendario.getCupoEn(periodo(2, 4)).getCupoDisponible()).isEqualTo(CUPO_INICIAL - 1);
    }

    @Test
    void getCupoEnUnPeriodoFueraDeVigenciaDevuelveCupoVacio() {
        Periodo pedido = new Periodo(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 3));

        assertThat(calendario.getCupoEn(pedido).getCupoDisponible()).isZero();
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
