package com.rutacolca.dominio.pago;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class SelectorMetodoPago {
    private final Map<TipoPago, MetodoPago> metodos = new EnumMap<>(TipoPago.class);

    public SelectorMetodoPago(List<MetodoPago> metodos) {
        metodos.forEach(m -> this.metodos.put(m.tipo(), m));
    }

    public MetodoPago obtener(TipoPago tipo) { return metodos.get(tipo); }
}
