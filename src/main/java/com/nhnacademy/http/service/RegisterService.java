package com.nhnacademy.http.service;

import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.response.HttpResponse;
import com.nhnacademy.http.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
public class RegisterService implements HttpService {
    private static final String CRLF = "\r\n";

    @Override
    public void doGet(HttpRequest httpRequest, HttpResponse httpResponse) {
        try {
            String responseBody = ResponseUtils.tryGetBodyFromFile(httpRequest.getRequestURI());
            String responseHeader = ResponseUtils.createResponseHeader(200, "UTF-8", responseBody.length());

            try (PrintWriter bufferedWriter = httpResponse.getWriter()) {
                bufferedWriter.write(responseHeader);
                bufferedWriter.write(responseBody);
                bufferedWriter.flush();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void doPost(HttpRequest httpRequest, HttpResponse httpResponse) {
        String userId = httpRequest.getParameter("userId");
        if (userId == null) userId = "";

        String location = "http://localhost:8080/index.html?userId=" + userId;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("HTTP/1.1 301 Moved Permanently%s",CRLF));
        sb.append("Location: ").append(location).append(CRLF);
        sb.append(String.format("Connection: Closed%s",CRLF));
        sb.append(String.format("Content-Length: %d%s%s",sb.toString().length(),CRLF,CRLF));


        try (PrintWriter bufferedWriter = httpResponse.getWriter()) {
            bufferedWriter.write(sb.toString());
            bufferedWriter.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
