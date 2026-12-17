package com.coppel.rhconecta.dev.business.utils;

import com.coppel.rhconecta.dev.BuildConfig;
import com.coppel.rhconecta.dev.CoppelApp;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;

import java.security.cert.CertificateException;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.URL_MAIN;
import static com.coppel.rhconecta.dev.business.utils.ServicesConstants.TIME_OUT;
import static com.coppel.rhconecta.dev.business.utils.ServicesConstants.URL_BASE;

/**
 *
 */
public class ServicesRetrofitManager {

    /* */
    private static ServicesRetrofitManager instance = null;

    /* Enabled body http interceptor in DEBUG mode */
    private final HttpLoggingInterceptor bodyInterceptor = new HttpLoggingInterceptor();

    /**
     *
     */
    private final OkHttpClient okHttpClient = new OkHttpClient.Builder()
            .readTimeout(TIME_OUT, TimeUnit.SECONDS)
            .connectTimeout(TIME_OUT, TimeUnit.SECONDS)
            .addInterceptor(new okhttp3.Interceptor() {
                @Override
                public okhttp3.Response intercept(Chain chain) throws java.io.IOException {
                    okhttp3.Request original = chain.request();
                    okhttp3.Request request = original.newBuilder()
                            .header("Accept", "application/json, text/plain, */*")
                            .header("Connection", "keep-alive")
                            .header("User-Agent", "colaborapp-android")
                            .build();
                    return chain.proceed(request);
                }
            })
            /* Enabled body http interceptor in DEBUG mode */
            .addInterceptor(bodyInterceptor)
            .build();

    /**
     *
     */
    public synchronized static ServicesRetrofitManager getInstance() {
        if (instance == null) {
            instance = new ServicesRetrofitManager();
            // Log de red solo en debug y sin tokens (CWE-532). En release no se registra nada.
            instance.bodyInterceptor.setLevel(BuildConfig.DEBUG
                    ? HttpLoggingInterceptor.Level.BODY
                    : HttpLoggingInterceptor.Level.NONE);
            instance.bodyInterceptor.redactHeader("Authorization");
            instance.bodyInterceptor.redactHeader("x-firebase-token");
        }
        return instance;
    }

    /**
     *
     */
    public Retrofit getRetrofitAPI() {
        String URL_BASE = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), URL_MAIN);
        String urlBase = (URL_BASE == null || URL_BASE.isEmpty()) ? BuildConfig.URL : URL_BASE;

        return new Retrofit.Builder()
                .baseUrl(urlBase)
                .addConverterFactory(GsonConverterFactory.create())
                //.client(getUnsafeOkHttpClient().build())
                .client(okHttpClient)
                .build();
    }

    public static OkHttpClient.Builder getUnsafeOkHttpClient() {
        try {
            final TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        @Override
                        public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
                        }

                        @Override
                        public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
                        }

                        @Override
                        public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                            return new java.security.cert.X509Certificate[]{};
                        }
                    }
            };
            final SSLContext sslContext = SSLContext.getInstance("SSL");
            sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
            final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();
            OkHttpClient.Builder builder = new OkHttpClient.Builder();
            builder.sslSocketFactory(sslSocketFactory, (X509TrustManager) trustAllCerts[0]);
            builder.hostnameVerifier(new HostnameVerifier() {
                @Override
                public boolean verify(String s, SSLSession sslSession) {
                    return false;
                }
            });
            return builder;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Crea una instancia Retrofit con el interceptor de headers comunes.
     * Usar cuando se dispone del token de sesión.
     */
    public Retrofit getRetrofitAPI(String token) {
        return getRetrofitAPI(token, null);
    }

    /**
     * Crea una instancia Retrofit con el interceptor de headers comunes e inyecta
     * el header X-Coppel-Version cuando se proporciona apiVersion.
     *
     * @param token      Token de sesión del usuario.
     * @param apiVersion Versión del API a inyectar en X-Coppel-Version (puede ser null).
     */
    public Retrofit getRetrofitAPI(String token, String apiVersion) {
        String URL_BASE = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), URL_MAIN);
        String urlBase = (URL_BASE == null || URL_BASE.isEmpty()) ? BuildConfig.URL : URL_BASE;

        String dateRequest = new java.text.SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                .format(new java.util.Date());
        String transactionId = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 22);

        OkHttpClient clientWithHeaders = new OkHttpClient.Builder()
                .readTimeout(ServicesConstants.TIME_OUT, TimeUnit.SECONDS)
                .connectTimeout(ServicesConstants.TIME_OUT, TimeUnit.SECONDS)
                .addInterceptor(new okhttp3.Interceptor() {
                    @Override
                    public okhttp3.Response intercept(Chain chain) throws java.io.IOException {
                        okhttp3.Request original = chain.request();
                        okhttp3.Request request = original.newBuilder()
                                .header("Accept", "application/json, text/plain, */*")
                                .header("Connection", "keep-alive")
                                .header("User-Agent", "colaborapp-android")
                                .build();
                        return chain.proceed(request);
                    }
                })
                .addInterceptor(new CommonHeadersInterceptor(dateRequest, token, "0.0", "0.0", transactionId, apiVersion))
                .addInterceptor(bodyInterceptor)
                .build();

        return new Retrofit.Builder()
                .baseUrl(urlBase)
                .addConverterFactory(GsonConverterFactory.create())
                .client(clientWithHeaders)
                .build();
    }

    public Retrofit getRetrofitAPILocal() {
        /*OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(new CommonHeadersInterceptor(dateRequest, token, latitude, longitude, transactionId))
                .build();*/
        return new Retrofit.Builder()
                //.baseUrl("http://192.168.143.61:8080/v1/cartaslaborales/")
                //.baseUrl(" http://192.168.131.136:8080/v1/videos/")
                .baseUrl("http://192.168.135.179:8080")
                .addConverterFactory(GsonConverterFactory.create())
                //.client(getUnsafeOkHttpClient().build())
                .client(okHttpClient)
                .build();
    }

}
