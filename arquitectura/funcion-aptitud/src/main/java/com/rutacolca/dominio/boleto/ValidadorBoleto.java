package com.rutacolca.dominio.boleto;

/** Puerto (Target del Adapter) para validar el boleto turístico. */
public interface ValidadorBoleto {
    ResultadoValidacion validar(String numeroBoleto);
}
