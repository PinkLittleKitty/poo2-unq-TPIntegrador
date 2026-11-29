package org.viajesOnline.traslados;

public class TrasladoStandard implements Costo {

    private PlataformaTransporte plataforma;
    private DireccionMock direccionDestino;


    public TrasladoStandard(PlataformaTransporte plataforma, DireccionMock direccionDestino) {

        this.plataforma = plataforma;
        this.direccionDestino = direccionDestino;
    }

    @Override
    public float calcularCosto(Traslado c) {

        return plataforma.estimarTraslado(c.cantPasajeros(),direccionDestino);
    }

}
