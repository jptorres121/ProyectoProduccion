module app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires mysql.connector.j;

    opens app.controllers to javafx.fxml;
    opens app.models      to javafx.base;
    exports app;
}
