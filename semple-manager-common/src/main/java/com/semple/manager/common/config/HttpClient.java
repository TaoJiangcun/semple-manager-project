package com.semple.manager.common.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.http.*;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.conn.ConnectionKeepAliveStrategy;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicHeaderElementIterator;
import org.apache.http.protocol.HTTP;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.SSLException;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

/**
 * @className：HttpClient
 * @description：注入连接池等，用于在service层获取httpclient
 * @author：wh02076_Roy
 * @createDate：2019-10-29 19:18
 */
@Configuration
@Slf4j
public class HttpClient {

    @Value("${http.maxTotal}")
    private Integer maxTotal;

    @Value("${http.defaultMaxPerRoute}")
    private Integer defaultMaxPerRoute;

    @Value("${http.connectTimeout}")
    private Integer connectTimeout;

    @Value("${http.connectionRequestTimeout}")
    private Integer connectionRequestTimeout;

    @Value("${http.socketTimeout}")
    private Integer socketTimeout;

    @Value("${http.staleConnectionCheckEnabled}")
    private boolean staleConnectionCheckEnabled;

    //重试次数
    private static int MAX_FAIL_RETRY_COUNT = 3;

    /**
     * @description:首先实例化一个连接池管理器，设置最大连接数、并发连接数
     * @参数
     * @return  org.apache.http.fallback.conn.PoolingHttpClientConnectionManager
     * @author：wh02076_Roy
     * @createDate：2019-10-29 19:21
    */
    @Bean(name = "httpClientConnectionManager")
    public PoolingHttpClientConnectionManager getHttpClientConnectionManager(){
        PoolingHttpClientConnectionManager httpClientConnectionManager = new PoolingHttpClientConnectionManager();
        /** 最大连接数 */
        httpClientConnectionManager.setMaxTotal(maxTotal);
        /** 并发数 */
        httpClientConnectionManager.setDefaultMaxPerRoute(defaultMaxPerRoute);
        return httpClientConnectionManager;
    }




    /**
     * @description:
     * 实例化连接池，设置连接池管理器。
     * 这里需要以参数形式注入上面实例化的连接池管理器
     * @参数
     * @param httpClientConnectionManager
     * @return  org.apache.http.fallback.client.HttpClientBuilder
     * @author：wh02076_Roy
     * @createDate：2019-10-29 19:21
    */
    @Bean(name = "httpClientBuilder")
    public HttpClientBuilder getHttpClientBuilder(
            @Qualifier("httpClientConnectionManager")PoolingHttpClientConnectionManager httpClientConnectionManager){

        /** HttpClientBuilder中的构造方法被protected修饰，所以这里不能直接使用new来实例化一个HttpClientBuilder，可以使用HttpClientBuilder提供的静态方法create()来获取HttpClientBuilder对象 */
        HttpClientBuilder httpClientBuilder = HttpClientBuilder.create();
        ConnectionKeepAliveStrategy myStrategy= ka();
        httpClientBuilder
                .setConnectionManager(httpClientConnectionManager)
                .setKeepAliveStrategy(myStrategy)
                .setRetryHandler(new MyRetryHandler());
        return httpClientBuilder;
    }

    /**
     * @description:注入连接池，用于获取httpClient
     * @参数
     * @param httpClientBuilder
     * @return  org.apache.http.fallback.client.CloseableHttpClient
     * @author：wh02076_Roy
     * @createDate：2019-10-29 19:22
    */
    @Bean
    public CloseableHttpClient getCloseableHttpClient(@Qualifier("httpClientBuilder") HttpClientBuilder httpClientBuilder){
        return httpClientBuilder.build();
    }


    /**
     * @description:
     * * Builder是RequestConfig的一个内部类
     * 通过RequestConfig的custom方法来获取到一个Builder对象
     * 设置builder的连接信息
     * 这里还可以设置proxy，cookieSpec等属性。有需要的话可以在此设置
     * @参数
     * @return  org.apache.http.client.config.RequestConfig.Builder
     * @author：wh02076_Roy
     * @createDate：2019-10-29 19:22
    */
    @Bean(name = "builder")
    public RequestConfig.Builder getBuilder(){
        RequestConfig.Builder builder = RequestConfig.custom();
        return builder.setConnectTimeout(connectTimeout)
                .setConnectionRequestTimeout(connectionRequestTimeout)
                .setSocketTimeout(socketTimeout)
                .setStaleConnectionCheckEnabled(staleConnectionCheckEnabled);
    }

    /**
     * @description:使用builder构建一个RequestConfig对象
     * @参数
     * @param builder
     * @return  org.apache.http.client.config.RequestConfig
     * @author：wh02076_Roy
     * @createDate：2019-10-29 19:22
    */
    @Bean
    public RequestConfig getRequestConfig(@Qualifier("builder") RequestConfig.Builder builder){
        return builder.build();
    }


    /**
     *
     * 描述 ////增加策略KeepAliveStrategy
     * @Param []
     * @return org.apache.http.conn.ConnectionKeepAliveStrategy
      * 作者  frank
      * 日期 2021/5/11 13:57
     **/
    private  ConnectionKeepAliveStrategy ka(){
        ConnectionKeepAliveStrategy myStrategy = new ConnectionKeepAliveStrategy() {
            @Override
            public long getKeepAliveDuration(HttpResponse response, HttpContext context) {
                Args.notNull(response, "HTTP response");
                final HeaderElementIterator it = new BasicHeaderElementIterator(
                        response.headerIterator(HTTP.CONN_KEEP_ALIVE));
                while (it.hasNext()) {
                    final HeaderElement he = it.nextElement();
                    final String param = he.getName();
                    final String value = he.getValue();
                    if (value != null && param.equalsIgnoreCase("timeout")) {
                        try {
                            return Long.parseLong(value) * 1000;
                        } catch (final NumberFormatException ignore) {
                        }
                    }
                }
                //如果没有约定，则默认定义时长为60s
                return 20 * 1000;
            }
        };
       return myStrategy;
    }


    /**
     * 请求重试处理器
     */
    private static class MyRetryHandler implements HttpRequestRetryHandler {

        @Override
        public boolean retryRequest(IOException exception, int executionCount, HttpContext context) {

            HttpClientContext clientContext = HttpClientContext.adapt(context);
            HttpRequest request = clientContext.getRequest();
            String uri = request.getRequestLine().getUri();

            if (executionCount >= MAX_FAIL_RETRY_COUNT) {
                log.warn("{0}-{1}重试次数大于等于3次", uri, executionCount);
                return false;
            }

            boolean idempotent = !(request instanceof HttpEntityEnclosingRequest);
            if (idempotent) {
                // 如果请求被认为是幂等的，则重试
                log.warn("幂等接口重试：{0},次数：{1}", uri, executionCount);
                return false;
            }

            //NoHttpResponseException 重试
            if (exception instanceof NoHttpResponseException) {
                log.warn("NoHttpResponseException 异常重试，接口：{0},次数：{1} ", uri, executionCount);
                return false;
            }

            //连接超时重试
            if (exception instanceof ConnectTimeoutException) {
                log.warn("ConnectTimeoutException异常重试 ，接口：{0},次数：{1} ", uri, executionCount);
                return false;
            }

            // 响应超时不重试，避免造成业务数据不一致
            if (exception instanceof SocketTimeoutException) {
                return false;
            }

            if (exception instanceof InterruptedIOException) {
                // 超时
                return false;
            }
            if (exception instanceof UnknownHostException) {
                // 未知主机
                return false;
            }

            if (exception instanceof SSLException) {
                // SSL handshake exception
                return false;
            }

            return false;
        }
    }

}
