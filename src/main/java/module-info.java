module com.example.typeGame {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.typeGame to javafx.fxml;
    opens com.example.typeGame.controller to javafx.fxml;
    opens com.example.typeGame.model to javafx.fxml;
    opens com.example.typeGame.view to javafx.fxml;

    exports com.example.typeGame;
    exports com.example.typeGame.controller;
    exports com.example.typeGame.model;
    exports com.example.typeGame.view;
}
