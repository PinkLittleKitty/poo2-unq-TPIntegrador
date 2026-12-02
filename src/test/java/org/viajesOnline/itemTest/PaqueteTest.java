package org.viajesOnline.itemTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.viajesOnline.items.Item;
import org.viajesOnline.items.Categoria;
import org.viajesOnline.items.Paquete;
import org.viajesOnline.items.ServicioIndividual;
import org.viajesOnline.reservas.Cupo;
import org.viajesOnline.utils.CalendarioCupos;
import org.viajesOnline.utils.Periodo;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaqueteTest {

  private CalendarioCupos calendario = mock(CalendarioCupos.class);
  private Periodo periodo = new Periodo(LocalDate.of(2026, 6, 2)
                            , LocalDate.of(2026, 6, 4));

  private Paquete paquete = new Paquete(
          "Paquete de prueba",
          "Descripción",
          calendario,
          mock(Categoria.class),
          "ProveedorA"
  );

  Item item1 = mock(Item.class);
  Item item2 = mock(Paquete.class);
  Item item3 = mock(ServicioIndividual.class);

  @BeforeEach
  void setUp() {
    when(item1.getPrecioBase()).thenReturn(10.50);
    when(item2.getPrecioBase()).thenReturn(20.00);
    when(item3.getPrecioBase()).thenReturn(4.25);
  }

  @Test
  void noTieneItems() {
    assertTrue(paquete.verItems().isEmpty());
  }

  @Test
  void agregarUno() {
    Item item = mock(Item.class);
    paquete.agregarItem(item);
    assertEquals(1, paquete.verItems().size());
    assertSame(item, paquete.verItems().getFirst());
  }

  @Test
  void modificarLaListaDevueltaNoAfectaAlPaquete() {
    paquete.agregarItem(item1);

    List<Item> items = paquete.verItems();

    assertThrows(
            UnsupportedOperationException.class,
            () -> items.remove(item1)
    );
    assertEquals(1, paquete.verItems().size());
    assertTrue(paquete.verItems().contains(item1));
  }

  @Test
  void precioBaseEsLaSumaDeLosPreciosDeLosItems() {
    paquete.agregarItem(item1);
    paquete.agregarItem(item2);
    paquete.agregarItem(item3);
    assertEquals(34.75, paquete.getPrecioBase());
  }

  @Test
  void precioFinalEsCeroCuandoNoHayItems() {
    assertEquals(0.0, paquete.precioFinal());
  }

  @Test
  void seLeAplicaUnDescuentoALaSumaDeTodos(){
    paquete.agregarItem(item1);
    paquete.agregarItem(item2);
    paquete.agregarItem(item3);
    paquete.darDescuento(10);
    assertEquals(31.275, paquete.precioFinal());
  }

  // ---------- estaDisponibleEn ----------

  @Test
  void estaDisponibleSiElPaqueteYTodosSusItemsTienenCupo() {
    paquete.agregarItem(item1);
    paquete.agregarItem(item2);
    when(calendario.estaDisponibleEn(periodo)).thenReturn(true);
    when(item1.estaDisponibleEn(periodo)).thenReturn(true);
    when(item2.estaDisponibleEn(periodo)).thenReturn(true);

    assertTrue(paquete.estaDisponibleEn(periodo));
  }

  @Test
  void noEstaDisponibleSiElCalendarioDelPaqueteNoTieneCupo() {
    paquete.agregarItem(item1);
    paquete.agregarItem(item2);
    when(calendario.estaDisponibleEn(periodo)).thenReturn(false);
    when(item1.estaDisponibleEn(periodo)).thenReturn(true);
    when(item2.estaDisponibleEn(periodo)).thenReturn(true);

    assertFalse(paquete.estaDisponibleEn(periodo));
  }

  @Test
  void noEstaDisponibleSiAlgunItemNoTieneCupo() {
    paquete.agregarItem(item1);
    paquete.agregarItem(item2);
    when(calendario.estaDisponibleEn(periodo)).thenReturn(true);
    when(item1.estaDisponibleEn(periodo)).thenReturn(true);
    when(item2.estaDisponibleEn(periodo)).thenReturn(false);

    assertFalse(paquete.estaDisponibleEn(periodo));
  }

  @Test
  void noEstaDisponibleSiElPaqueteNoTieneItems() {
    when(calendario.estaDisponibleEn(periodo)).thenReturn(true);

    assertFalse(paquete.estaDisponibleEn(periodo));
  }

  // ---------- decrementarCupo ----------

  @Test
  void decrementarCupoDecrementaElCalendarioDelPaqueteYElDeCadaItem() {
    paquete.agregarItem(item1);
    paquete.agregarItem(item2);

    paquete.decrementarCupo(periodo);

    verify(calendario).decrementarCupo(periodo);
    verify(item1).decrementarCupo(periodo);
    verify(item2).decrementarCupo(periodo);
  }

  @Test
  void decrementarCupoSinItemsSoloDecrementaElCalendarioDelPaquete() {
    paquete.decrementarCupo(periodo);

    verify(calendario).decrementarCupo(periodo);
    verifyNoInteractions(item1, item2);
  }

  @Test
  void decrementarCupoNoTocaLosItemsSiElPaqueteNoTieneCupo() {
    paquete.agregarItem(item1);
    paquete.agregarItem(item2);
    doThrow(new IllegalStateException("No hay cupo suficiente para el periodo solicitado"))
            .when(calendario).decrementarCupo(periodo);

    assertThrows(IllegalStateException.class, () -> paquete.decrementarCupo(periodo));

    verifyNoInteractions(item1, item2);
  }

  // ---------- incrementarCupo ----------

  @Test
  void incrementarCupoIncrementaElCalendarioDelPaqueteYElDeCadaItem() {
    paquete.agregarItem(item1);
    paquete.agregarItem(item2);

    paquete.incrementarCupo(periodo);

    verify(calendario).incrementarCupo(periodo);
    verify(item1).incrementarCupo(periodo);
    verify(item2).incrementarCupo(periodo);
  }

  @Test
  void incrementarCupoSinItemsSoloIncrementaElCalendarioDelPaquete() {
    paquete.incrementarCupo(periodo);

    verify(calendario).incrementarCupo(periodo);
    verifyNoInteractions(item1, item2);
  }

}