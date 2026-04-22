package app.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

public class LoginController {

    @FXML
    private void ingresarUsuario(ActionEvent event) {
        navegar(event, "/app/view/usuario.fxml");
    }

    @FXML
    private void ingresarAdmin(ActionEvent event) {
        navegar(event, "/app/view/admin.fxml");
    }

    private void navegar(ActionEvent event, String fxml) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Sistema Biblioteca");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
