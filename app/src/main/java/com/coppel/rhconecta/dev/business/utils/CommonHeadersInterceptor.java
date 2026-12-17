package com.coppel.rhconecta.dev.business.utils;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Interceptor OkHttp que inyecta automáticamente los headers comunes
 * en todas las peticiones HTTP:
 *   - Authorization
 *   - X-Coppel-Date-Request
 *   - X-Coppel-Latitude
 *   - X-Coppel-Longitude
 *   - X-Coppel-TransactionId
 *   - X-Coppel-Version (opcional, solo si se proporciona)
 */
public class CommonHeadersInterceptor implements Interceptor {

    private final String dateRequest;
    private final String token;
    private final String latitude;
    private final String longitude;
    private final String transactionId;
    private final String apiVersion;

    public CommonHeadersInterceptor(String dateRequest, String token,
                                    String latitude, String longitude,
                                    String transactionId) {
        this.dateRequest   = dateRequest;
        this.token         = token;
        this.latitude      = latitude;
        this.longitude     = longitude;
        this.transactionId = transactionId;
        this.apiVersion    = null;
    }

    public CommonHeadersInterceptor(String dateRequest, String token,
                                    String latitude, String longitude,
                                    String transactionId, String apiVersion) {
        this.dateRequest   = dateRequest;
        this.token         = token;
        this.latitude      = latitude;
        this.longitude     = longitude;
        this.transactionId = transactionId;
        this.apiVersion    = apiVersion;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        Request.Builder builder = original.newBuilder()
                .header("Authorization",          token         != null ? token         : "")
                .header("X-Coppel-Date-Request",  dateRequest   != null ? dateRequest   : "")
                .header("X-Coppel-Latitude",      latitude      != null ? latitude      : "")
                .header("X-Coppel-Longitude",     longitude     != null ? longitude     : "")
                .header("X-Coppel-TransactionId", transactionId != null ? transactionId : "");
        if (apiVersion != null && !apiVersion.isEmpty()) {
            builder.header("X-Coppel-Version", apiVersion);
        }
        return chain.proceed(builder.build());
    }
}
