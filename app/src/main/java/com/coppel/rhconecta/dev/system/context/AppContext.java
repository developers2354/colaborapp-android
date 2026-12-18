package com.coppel.rhconecta.dev.system.context;

import android.content.Context;

import com.coppel.rhconecta.dev.CoppelApp;

/**
 * Acceso estático al contexto de la aplicación.
 *
 * <p>Reemplaza el import accidental de {@code io.realm.internal.SyncObjectServerFacade.getApplicationContext},
 * clase interna de Realm Sync que dejó de existir al desactivar Sync (remediación SCA de bson, 2026-12-17).
 */
public final class AppContext {

    private AppContext() { }

    public static Context getApplicationContext() {
        Context context = CoppelApp.getContext();
        return context != null ? context.getApplicationContext() : null;
    }
}
