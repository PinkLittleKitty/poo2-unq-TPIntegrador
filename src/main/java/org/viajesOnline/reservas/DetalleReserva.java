package org.viajesOnline.reservas;

import org.viajesOnline.items.Item;
import org.viajesOnline.utils.Periodo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DetalleReserva {

    private String codTrans;

    /// TO DO AL SER UNA LISTA DE SERVICIOS Y PAQUETES NO DEBERIA DE SER ITEMS EL NOMBRE?
    private Map<Item,Periodo> items = new HashMap<>();

    public List<Item> getItems() {
        List<Item> temp = new ArrayList<>(items.keySet());
        return List.copyOf(temp); }

    public int cantItems() { return items.size(); }

    public void agregarItem(Item s, Periodo p) {
        items.put(s,p);
    }

    public void eliminarItem(Item s) {
        items.remove(s);
    }

    public void decrementarCupo() {
        for (Item s: items.keySet()) {
            s.decrementarCupo(items.get(s));
        }
    }

    public void incrementarCupo() {
        for (Item s: items.keySet()) {
            s.incrementarCupo(items.get(s));
        }
    }

    public double precioTotalItems() {
        return items.keySet().stream().mapToDouble(Item::precioFinal).sum();
    }
}
