module com.example.contactsfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    opens com.example.contactsfx to javafx.fxml;
    opens com.example.contactsfx.model to com.google.gson;
    exports com.example.contactsfx;
    exports com.example.contactsfx.model;
}
