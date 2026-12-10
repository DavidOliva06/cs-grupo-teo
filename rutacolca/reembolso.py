"""HU-RC-21 · Calcular el reembolso por cancelación (ver specs/hu-rc-21/spec.md)."""
from decimal import ROUND_HALF_UP, Decimal, InvalidOperation

from rutacolca import politica

CENTIMO = Decimal("0.01")
MONTO_MAXIMO = Decimal("10000")  # spec HU-RC-21: montos > 10 000 se rechazan


def _a_decimal(valor, nombre):
    """Convierte un número o texto a Decimal sin pasar por float; rechaza lo que no sea un número finito."""
    try:
        numero = Decimal(str(valor))
    except InvalidOperation:
        raise ValueError(f"{nombre} no es un número: {valor!r}") from None
    if not numero.is_finite():
        raise ValueError(f"{nombre} no es un número finito: {valor!r}")
    return numero


def _validar(monto, horas, motivo):
    if monto <= 0 or monto > MONTO_MAXIMO:
        raise ValueError(f"el monto debe ser mayor que 0 y como máximo {MONTO_MAXIMO}: {monto}")
    if horas < 0:
        raise ValueError(f"las horas de anticipación no pueden ser negativas: {horas}")
    if motivo not in politica.MOTIVOS:
        raise ValueError(f"motivo desconocido: {motivo!r}; se esperaba uno de {politica.MOTIVOS}")


def _porcentaje(horas, motivo):
    if motivo != "cliente":  # clima u operador: se devuelve todo
        return 100
    if horas >= 72:
        return 100
    if horas >= 24:
        return 50
    return 0


def calcular_reembolso(monto_pagado, horas_antes, motivo):
    """Devuelve el monto a reembolsar, su porcentaje y si debe derivarse a un supervisor.

    Lanza ValueError si el monto, las horas o el motivo no cumplen la especificación.
    """
    monto = _a_decimal(monto_pagado, "monto_pagado")
    horas = _a_decimal(horas_antes, "horas_antes")
    _validar(monto, horas, motivo)
    porcentaje = _porcentaje(horas, motivo)
    reembolso = (monto * porcentaje / 100).quantize(CENTIMO, rounding=ROUND_HALF_UP)
    return {"monto": reembolso, "porcentaje": porcentaje,
            "requiere_supervisor": reembolso > politica.LIMITE_AGENTE}
