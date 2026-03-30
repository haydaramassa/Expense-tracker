package com.example.expense_tracker.ui;

import com.example.expense_tracker.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class CreateCategoryController {

    @FXML
    private TextField txtCategoryName;

    @FXML
    private ColorPicker colPicker;

    @FXML
    private Button btnCreateCategory;

    @Autowired
    private AuthService authService;

    private String userEmail;

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    @FXML
    public void initialize() {
        javafx.application.Platform.runLater(() -> btnCreateCategory.requestFocus());
    }

    @FXML
    private void createCategory() {
        String categoryName = txtCategoryName.getText().trim();
        String color = colPicker.getValue().toString();

        String result = authService.createCategory(userEmail, categoryName, color);

        if (result.equals("Category created successfully")) {
            showAlert(Alert.AlertType.INFORMATION, "Success", result);

            Stage stage = (Stage) btnCreateCategory.getScene().getWindow();
            stage.close();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", result);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}