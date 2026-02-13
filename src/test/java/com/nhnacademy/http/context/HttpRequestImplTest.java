package com.nhnacademy.http.context;

import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.request.HttpRequestImpl;
import com.nhnacademy.http.response.HttpResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class HttpRequestImplTest {
    static final long TEST_PORT = 9999;
    static HttpRequest request;
    static Socket client = Mockito.mock(Socket.class);
    final static String CRLF = "\r\n";

    @BeforeAll
    static void setUp() throws IOException {
        StringBuilder data = new StringBuilder();
        data.append(String.format("id=%s", URLEncoder.encode("marco", StandardCharsets.UTF_8)));
        data.append(String.format("&age=%s", URLEncoder.encode("40", StandardCharsets.UTF_8)));
        data.append(String.format("&name=%s", URLEncoder.encode("마르코", StandardCharsets.UTF_8)));
        log.debug("data: {}", data.toString());
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("POST /register.html HTTP/1.1%s", CRLF));
        sb.append(String.format("Host: localhost: %d%s", TEST_PORT, CRLF));
        sb.append(String.format("Content-Type: application/x-www-form-urlendcoded; charset=UTF-8%s", CRLF));
        sb.append(String.format("Content-Length: %d%s",data.toString().getBytes(StandardCharsets.UTF_8).length, CRLF));
        sb.append(CRLF);
        sb.append(data);

        InputStream inputStream = new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8));
        Mockito.when(client.getInputStream()).thenReturn(inputStream);
        request = new HttpRequestImpl(client);
    }
    @Test
    void getMethod() {
        String method = request.getMethod();
        assertEquals("POST", method.toUpperCase());
    }
    @Test
    void getParameterById() {
        String parameter = request.getParameter("id");
        assertEquals("marco", parameter);
    }
    @Test
    void getParameterByName() {
        String parameter = request.getParameter("name");
        assertEquals("마르코", parameter);
    }
    @Test
    void getParameterByAge() {
        String parameter = request.getParameter("age");
        assertEquals("40", parameter);
    }
    @Test
    void getParameterMap() {
        Map<String, Object> expected = new HashMap<>();
        expected.put("id","marco");
        expected.put("age","40");
        expected.put("name","마르코");

        Map actual = request.getParameterMap();
        assertEquals(expected, actual);
    }
    @Test
    void getHeader_contentType() {
        String contentType = request.getHeader("Content-Type");
        log.debug("Content-Type: {}", contentType);
        Assertions.assertFalse(contentType.contains("application/x-www-form-urlencoded"));
    }
    @Test
    void getHeader_charset() {
        String contentType = request.getHeader("Content-Type");
        log.debug("Content-Type: {}", contentType);
        assertNotNull(contentType, "Content-Type 헤더가 존재해야 합니다.");
        assertTrue(contentType.toLowerCase().contains("charset=utf-8"));
    }
    @Test
    void getRequestURI() {
        String uri = request.getRequestURI();
        log.debug("uri: {}", uri);
        Assertions.assertFalse(uri.contains("index.html"));
    }
}