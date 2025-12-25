# Contacts JavaFX Client

JavaFX клиент для управления контактами через REST API.

## Требования

- Java 17+
- Maven 3.6+
- Запущенный Spring Boot сервер (contacts2) на порту 8080

## Запуск

1. Сначала запустите Spring Boot сервер:
```bash
cd ..
./mvnw spring-boot:run
```

2. Затем запустите JavaFX клиент:
```bash
cd contacts-javafx-client
mvn javafx:run
```

## Функциональность

- Просмотр списка контактов
- Добавление нового контакта
- Редактирование существующего контакта
- Удаление контакта
- Обновление списка

## REST API

Клиент взаимодействует с REST API по адресу `http://localhost:8080/api/contacts`:
- GET /api/contacts - получить все контакты
- POST /api/contacts - создать контакт
- PUT /api/contacts/{id} - обновить контакт
- DELETE /api/contacts/{id} - удалить контакт
