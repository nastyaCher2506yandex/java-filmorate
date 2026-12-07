package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class FilmorateApplicationRequestTest {

    @Autowired
    private TestRestTemplate restTemplate;

    HttpHeaders headers;

    @BeforeEach
    void setUpSetting() {
        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
    }

    //проверка контроллеров на пустой запрос
    @Test
    void server_reacts_to_empty_request_with_400_film() {
        // Отправляем пустой JSON {}
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/films",
                new HttpEntity<>("{}", headers),
                String.class
        );

        // Проверяем, что сервер реально вернул статус 500
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    //проверка контроллеров на корректный запрос
    @Test
    void server_reacts_to_valid_request_with_200_film() {

        String validJson = "{" +
                "\"name\": \"n4PwgHhxBajMAYN\"," +
                "\"description\": \"oyBQ8iwcenfHIb19EaQ8EYsxL5NtmsKrV2Ifu37zJOUQCIz4Wl\"," +
                "\"releaseDate\": \"1997-10-21\"," +
                "\"duration\": 127," +
                "\"mpa\": {" +
                "\"id\": 2" +
                "}," +
                "\"genres\": [{" +
                "\"id\": 1" +
                "}] " +
                "}";

        //отправляем правильный json
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/films",
                new HttpEntity<>(validJson, headers),
                String.class
        );

        // Проверяем, что сервер реально вернул статус 200
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    //проверка контроллеров на пустой запрос
    @Test
    void server_reacts_to_empty_request_with_400_user() {
        // Отправляем пустой JSON {}
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/users",
                new HttpEntity<>("{}", headers),
                String.class
        );

        // Проверяем, что сервер реально вернул статус 500
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    //проверка контроллеров на корректный запрос
    @Test
    void server_reacts_to_valid_request_with_200_user() {
        String validJson = "{\"login\":\"dolore\",\"name\":\"Nick Name\",\"email\":\"mail@mail.ru\",\"birthday\":\"1946-08-20\"}";

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/users",
                new HttpEntity<>(validJson, headers),
                String.class
        );

        // Проверяем, что сервер реально вернул статус 200
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    //проверим работу аннотацию для email @Email и @Valid
    @Test
    void server_reacts_to_incorrect_emai_with_400_user() {
        String incorrectEmail = "{\"login\":\"dolore\",\"name\":\"Nick Name\",\"email\":\"это-неправильный?эмейл@\",\"birthday\":\"1946-08-20\"}";

        //отправляем запрос с неверным email
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/users",
                new HttpEntity<>(incorrectEmail, headers),
                String.class
        );

        // Проверяем, что сервер реально вернул статус 400, так @Valid автоматически возращает
        //ошибку некорректных данных
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        incorrectEmail = "{\"login\":\"dolore\",\"name\":\"Nick Name\",\"email\":\"это-неправильный?эмейл\",\"birthday\":\"1946-08-20\"}";

        //отправляем запрос с неверным email
        ResponseEntity<String> response1 = restTemplate.postForEntity(
                "/users",
                new HttpEntity<>(incorrectEmail, headers),
                String.class
        );

        // Проверяем, что сервер реально вернул статус 400, так @Valid автоматически возращает
        //ошибку некорректных данных
        assertEquals(HttpStatus.BAD_REQUEST, response1.getStatusCode());
    }
}
