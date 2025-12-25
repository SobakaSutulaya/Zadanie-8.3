package com.example.contactsfx.service;

import com.example.contactsfx.model.Contact;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для взаимодействия с REST API контактов
 */
public class ContactService {
    
    private static final String BASE_URL = "http://localhost:8080/api/contacts";
    private final Gson gson = new Gson();

    /**
     * Получить все контакты
     */
    public List<Contact> getAllContacts() throws IOException {
        HttpURLConnection conn = createConnection(BASE_URL, "GET");
        
        if (conn.getResponseCode() == 200) {
            String response = readResponse(conn);
            Type listType = new TypeToken<ArrayList<Contact>>(){}.getType();
            return gson.fromJson(response, listType);
        }
        return new ArrayList<>();
    }

    /**
     * Создать новый контакт
     */
    public Contact createContact(Contact contact) throws IOException {
        HttpURLConnection conn = createConnection(BASE_URL, "POST");
        conn.setDoOutput(true);
        
        writeRequestBody(conn, gson.toJson(contact));
        
        int responseCode = conn.getResponseCode();
        if (responseCode == 201) {
            return gson.fromJson(readResponse(conn), Contact.class);
        } else {
            throw new IOException("Ошибка создания: " + readErrorResponse(conn));
        }
    }

    /**
     * Обновить контакт
     */
    public Contact updateContact(Contact contact) throws IOException {
        String url = BASE_URL + "/" + contact.getId();
        HttpURLConnection conn = createConnection(url, "PUT");
        conn.setDoOutput(true);
        
        writeRequestBody(conn, gson.toJson(contact));
        
        int responseCode = conn.getResponseCode();
        if (responseCode == 200) {
            return gson.fromJson(readResponse(conn), Contact.class);
        } else {
            throw new IOException("Ошибка обновления: " + readErrorResponse(conn));
        }
    }

    /**
     * Удалить контакт
     */
    public void deleteContact(Long id) throws IOException {
        String url = BASE_URL + "/" + id;
        HttpURLConnection conn = createConnection(url, "DELETE");
        
        int responseCode = conn.getResponseCode();
        if (responseCode != 204 && responseCode != 200) {
            throw new IOException("Ошибка удаления контакта");
        }
    }

    private HttpURLConnection createConnection(String urlStr, String method) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        return conn;
    }

    private void writeRequestBody(HttpURLConnection conn, String body) throws IOException {
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
    }

    private String readResponse(HttpURLConnection conn) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }

    private String readErrorResponse(HttpURLConnection conn) {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        } catch (Exception e) {
            return "Неизвестная ошибка";
        }
    }
}
