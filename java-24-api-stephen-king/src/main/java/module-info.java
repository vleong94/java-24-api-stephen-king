module app.stephenking {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires java.logging;

    opens app.model to com.fasterxml.jackson.databind, javafx.base;
    opens app.controller to javafx.fxml;

    exports app;
    exports app.model;
    exports app.controller;
    exports app.core;
    exports app.service;
}