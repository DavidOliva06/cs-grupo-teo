package com.rutacolca.infraestructura.autocolca;

import com.rutacolca.dominio.boleto.ResultadoValidacion;
import com.rutacolca.dominio.boleto.ValidadorBoleto;

/** Adapter hacia el contrato de AUTOCOLCA. */
public class AutocolcaAdapter implements ValidadorBoleto {
    @Override public ResultadoValidacion validar(String numeroBoleto) {
        return new ResultadoValidacion(true, "VIGENTE");
    }
}
