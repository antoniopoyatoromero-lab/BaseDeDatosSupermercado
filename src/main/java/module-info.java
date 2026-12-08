module supermercado {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;
    requires java.xml.bind;

    opens supermercado to javafx.fxml;
    exports supermercado;

    opens supermercado.dataAccess to java.xml.bind;
    exports supermercado.dataAccess;

    opens supermercado.controller to javafx.fxml;
    exports supermercado.controller;

    opens supermercado.model to javafx.base;
    exports supermercado.model;

    exports supermercado.dao;
    exports supermercado.utils;
}
