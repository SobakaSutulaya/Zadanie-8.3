package com.example.contactsfx;

import com.example.contactsfx.model.Contact;
import com.example.contactsfx.service.ContactService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * JavaFX приложение для управления контактами через REST API
 */
public class ContactsApp extends Application {

    private final ContactService contactService = new ContactService();
    private final ObservableList<Contact> contactList = FXCollections.observableArrayList();
    private TableView<Contact> tableView;
    private TextField nameField, phoneField, emailField;
    private Button saveBtn, deleteBtn, clearBtn;
    private Contact selectedContact = null;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Управление контактами");

        // Таблица контактов
        tableView = createTableView();

        // Форма редактирования
        VBox formBox = createForm();

        // Основной layout
        BorderPane root = new BorderPane();
        root.setCenter(tableView);
        root.setRight(formBox);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 800, 500);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Загрузка данных
        loadContacts();
    }

    private TableView<Contact> createTableView() {
        TableView<Contact> table = new TableView<>();
        table.setItems(contactList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Contact, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setMaxWidth(60);

        TableColumn<Contact, String> nameCol = new TableColumn<>("Имя");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Contact, String> phoneCol = new TableColumn<>("Телефон");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Contact, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        table.getColumns().addAll(idCol, nameCol, phoneCol, emailCol);

        // Обработка выбора строки
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedContact = newVal;
                nameField.setText(newVal.getName());
                phoneField.setText(newVal.getPhone());
                emailField.setText(newVal.getEmail());
                saveBtn.setText("Обновить");
                deleteBtn.setDisable(false);
            }
        });

        return table;
    }

    private VBox createForm() {
        VBox form = new VBox(10);
        form.setPadding(new Insets(10));
        form.setAlignment(Pos.TOP_CENTER);
        form.setPrefWidth(250);
        form.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #ddd; -fx-border-radius: 5;");

        Label titleLabel = new Label("Редактирование");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        nameField = new TextField();
        nameField.setPromptText("Имя");

        phoneField = new TextField();
        phoneField.setPromptText("Телефон");

        emailField = new TextField();
        emailField.setPromptText("Email");

        saveBtn = new Button("Добавить");
        saveBtn.setPrefWidth(200);
        saveBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        saveBtn.setOnAction(e -> saveContact());

        deleteBtn = new Button("Удалить");
        deleteBtn.setPrefWidth(200);
        deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        deleteBtn.setDisable(true);
        deleteBtn.setOnAction(e -> deleteContact());

        clearBtn = new Button("Очистить");
        clearBtn.setPrefWidth(200);
        clearBtn.setOnAction(e -> clearForm());

        Button refreshBtn = new Button("Обновить список");
        refreshBtn.setPrefWidth(200);
        refreshBtn.setOnAction(e -> loadContacts());

        form.getChildren().addAll(
                titleLabel,
                new Label("Имя:"), nameField,
                new Label("Телефон:"), phoneField,
                new Label("Email:"), emailField,
                new Separator(),
                saveBtn, deleteBtn, clearBtn,
                new Separator(),
                refreshBtn
        );

        return form;
    }

    private void loadContacts() {
        new Thread(() -> {
            try {
                var contacts = contactService.getAllContacts();
                Platform.runLater(() -> {
                    contactList.clear();
                    contactList.addAll(contacts);
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Ошибка загрузки", e.getMessage()));
            }
        }).start();
    }

    private void saveContact() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            showError("Ошибка", "Все поля обязательны для заполнения");
            return;
        }

        new Thread(() -> {
            try {
                if (selectedContact == null) {
                    // Создание нового контакта
                    Contact newContact = new Contact(name, phone, email);
                    contactService.createContact(newContact);
                } else {
                    // Обновление существующего
                    selectedContact.setName(name);
                    selectedContact.setPhone(phone);
                    selectedContact.setEmail(email);
                    contactService.updateContact(selectedContact);
                }
                Platform.runLater(() -> {
                    loadContacts();
                    clearForm();
                    showInfo("Успех", "Контакт сохранён");
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Ошибка сохранения", e.getMessage()));
            }
        }).start();
    }

    private void deleteContact() {
        if (selectedContact == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить контакт?");
        confirm.setContentText("Вы уверены, что хотите удалить " + selectedContact.getName() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        contactService.deleteContact(selectedContact.getId());
                        Platform.runLater(() -> {
                            loadContacts();
                            clearForm();
                            showInfo("Успех", "Контакт удалён");
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> showError("Ошибка удаления", e.getMessage()));
                    }
                }).start();
            }
        });
    }

    private void clearForm() {
        selectedContact = null;
        nameField.clear();
        phoneField.clear();
        emailField.clear();
        saveBtn.setText("Добавить");
        deleteBtn.setDisable(true);
        tableView.getSelectionModel().clearSelection();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
