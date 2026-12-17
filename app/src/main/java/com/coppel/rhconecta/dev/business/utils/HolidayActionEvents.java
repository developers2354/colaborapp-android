package com.coppel.rhconecta.dev.business.utils;

import android.os.SystemClock;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/**
 * Aviso de que una accion de vacaciones (autorizar, rechazar o autorizacion automatica al agendar)
 * termino en Oracle DESPUES de que la pantalla dejo de esperar (tiempo limite de la espera visible).
 *
 * Las pantallas lo observan con su ciclo de vida: si el usuario sigue en ellas se recargan solas;
 * si ya salio, no pasa nada (LiveData no entrega eventos a vistas destruidas).
 * El valor es el momento (elapsedRealtime) en que termino; cada pantalla ignora los avisos
 * anteriores a que empezara a observar.
 */
public final class HolidayActionEvents {

    private static final MutableLiveData<Long> COMPLETED = new MutableLiveData<>();

    private HolidayActionEvents() {
    }

    public static LiveData<Long> completed() {
        return COMPLETED;
    }

    public static void notifyCompleted() {
        COMPLETED.postValue(SystemClock.elapsedRealtime());
    }
}
