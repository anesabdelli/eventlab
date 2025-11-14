module com.eventlab {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens com.eventlab to javafx.fxml;
    exports com.eventlab;
    exports com.eventlab.controller;
    opens com.eventlab.controller to javafx.fxml;
}