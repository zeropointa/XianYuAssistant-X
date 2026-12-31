/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  okhttp3.ConnectionPool
 *  okhttp3.FormBody
 *  okhttp3.FormBody$Builder
 *  okhttp3.Headers
 *  okhttp3.Headers$Builder
 *  okhttp3.HttpUrl
 *  okhttp3.OkHttpClient
 *  okhttp3.OkHttpClient$Builder
 *  okhttp3.Request
 *  okhttp3.Request$Builder
 *  okhttp3.RequestBody
 *  okhttp3.Response
 *  org.springframework.http.HttpHeaders
 */
package com.feijimiao.xianyuassistant.utils;

import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.ConnectionPool;
import okhttp3.FormBody;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.http.HttpHeaders;

public final class HttpClientUtils {
    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder().connectTimeout(15L, TimeUnit.SECONDS).readTimeout(30L, TimeUnit.SECONDS).writeTimeout(15L, TimeUnit.SECONDS).connectionPool(new ConnectionPool(16, 5L, TimeUnit.MINUTES)).followRedirects(false).followSslRedirects(false).build();

    private HttpClientUtils() {
    }

    public static String post(String url, Map<String, String> headers, Map<String, String> body) {
        String string;
        block9: {
            HttpUrl validatedUrl = HttpClientUtils.validateUrl(url);
            if (validatedUrl == null) {
                return null;
            }
            Request request = new Request.Builder().url(validatedUrl).headers(HttpClientUtils.buildHeaders(headers)).post((RequestBody)HttpClientUtils.buildForm(body)).build();
            Response response = HTTP_CLIENT.newCall(request).execute();
            try {
                String string2 = string = response.body() == null ? null : response.body().string();
                if (response == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (response != null) {
                        try {
                            response.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception e) {
                    return null;
                }
            }
            response.close();
        }
        return string;
    }

    public static HttpResponseResult postWithHeaders(String url, Map<String, String> headers, Map<String, String> body) {
        HttpResponseResult httpResponseResult;
        block9: {
            HttpUrl validatedUrl = HttpClientUtils.validateUrl(url);
            if (validatedUrl == null) {
                return null;
            }
            Request request = new Request.Builder().url(validatedUrl).headers(HttpClientUtils.buildHeaders(headers)).post((RequestBody)HttpClientUtils.buildForm(body)).build();
            Response response = HTTP_CLIENT.newCall(request).execute();
            try {
                HttpResponseResult result = new HttpResponseResult();
                result.setBody(response.body() == null ? null : response.body().string());
                result.setStatusCode(response.code());
                result.setHeaders(HttpClientUtils.toSpringHeaders(response.headers()));
                httpResponseResult = result;
                if (response == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (response != null) {
                        try {
                            response.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception e) {
                    return null;
                }
            }
            response.close();
        }
        return httpResponseResult;
    }

    public static String get(String url, Map<String, String> headers) {
        String string;
        block9: {
            HttpUrl validatedUrl = HttpClientUtils.validateUrl(url);
            if (validatedUrl == null) {
                return null;
            }
            Request request = new Request.Builder().url(validatedUrl).headers(HttpClientUtils.buildHeaders(headers)).get().build();
            Response response = HTTP_CLIENT.newCall(request).execute();
            try {
                String string2 = string = response.body() == null ? null : response.body().string();
                if (response == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (response != null) {
                        try {
                            response.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception e) {
                    return null;
                }
            }
            response.close();
        }
        return string;
    }

    static HttpUrl validateUrl(String value) {
        if (value == null) {
            return null;
        }
        try {
            URI uri = URI.create(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null || !HttpClientUtils.isTrustedHost(uri.getHost())) {
                return null;
            }
            return HttpUrl.get((URL)uri.toURL());
        }
        catch (Exception e) {
            return null;
        }
    }

    private static boolean isTrustedHost(String host) {
        String normalized = host.toLowerCase(Locale.ROOT);
        return normalized.equals("goofish.com") || normalized.endsWith(".goofish.com") || normalized.equals("taobao.com") || normalized.endsWith(".taobao.com");
    }

    static HttpHeaders toSpringHeaders(Headers headers) {
        HttpHeaders responseHeaders = new HttpHeaders();
        headers.toMultimap().forEach((name, values) -> responseHeaders.put(name, List.copyOf(values)));
        return responseHeaders;
    }

    static OkHttpClient sharedClient() {
        return HTTP_CLIENT;
    }

    private static Headers buildHeaders(Map<String, String> headers) {
        Headers.Builder builder = new Headers.Builder();
        if (headers != null) {
            headers.forEach((name, value) -> {
                if (name != null && value != null) {
                    builder.add(name, value);
                }
            });
        }
        return builder.build();
    }

    private static FormBody buildForm(Map<String, String> fields) {
        FormBody.Builder builder = new FormBody.Builder();
        if (fields != null) {
            fields.forEach((name, value) -> {
                if (name != null && value != null) {
                    builder.add(name, value);
                }
            });
        }
        return builder.build();
    }

    public static class HttpResponseResult {
        private String body;
        private int statusCode;
        private HttpHeaders headers;

        public String getBody() {
            return this.body;
        }

        public void setBody(String body) {
            this.body = body;
        }

        public int getStatusCode() {
            return this.statusCode;
        }

        public void setStatusCode(int statusCode) {
            this.statusCode = statusCode;
        }

        public HttpHeaders getHeaders() {
            return this.headers;
        }

        public void setHeaders(HttpHeaders headers) {
            this.headers = headers;
        }

        public List<String> getHeaderValues(String headerName) {
            if (this.headers == null) {
                return List.of();
            }
            List values = this.headers.get((Object)headerName);
            return values == null ? List.of() : values;
        }
    }
}

