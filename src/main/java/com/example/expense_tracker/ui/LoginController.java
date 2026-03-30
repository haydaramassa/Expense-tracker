package com.example.expense_tracker.ui;

import com.example.expense_tracker.FxApp;
import com.example.expense_tracker.repository.UserRepository;
import com.example.expense_tracker.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.io.IOException;

@Controller
public class LoginController {

    @FXML private Button btnLogin;
    @FXML private Button btnTogglePassword;
    @FXML private AnchorPane formPane;
    @FXML private Hyperlink hlRegister;
    @FXML private Hyperlink hlForgotPassword;
    @FXML private PasswordField pwdPassword;
    @FXML private TextField txtPasswordVisible;
    @FXML private TextField txtUsername;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    private boolean isPasswordVisible = false;

    @FXML
    public void initialize() {
        txtPasswordVisible.setVisible(false);
        txtPasswordVisible.setManaged(false);

        pwdPassword.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!txtPasswordVisible.getText().equals(newVal)) {
                txtPasswordVisible.setText(newVal);
            }
        });

        txtPasswordVisible.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!pwdPassword.getText().equals(newVal)) {
                pwdPassword.setText(newVal);
            }
        });
    }

    @FXML
    public void loginBtn() throws IOException {
        String email = txtUsername.getText().trim();
        String password = isPasswordVisible ? txtPasswordVisible.getText() : pwdPassword.getText();

        String result = authService.login(email, password);

        if (result.equals("Login successful")) {
            showAlert(Alert.AlertType.INFORMATION, "Success", result);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Dashboard.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            AnchorPane root = loader.load();

            DashboardController controller = loader.getController();
            controller.setUserEmail(email);

            javafx.stage.Stage stage = (javafx.stage.Stage) txtUsername.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } else {
            showAlert(Alert.AlertType.ERROR, "Error", result);
        }
    }

    @FXML
    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            pwdPassword.setText(txtPasswordVisible.getText());

            pwdPassword.setVisible(true);
            pwdPassword.setManaged(true);

            txtPasswordVisible.setVisible(false);
            txtPasswordVisible.setManaged(false);

            btnTogglePassword.setText("SHOW");
            isPasswordVisible = false;
        } else {
            txtPasswordVisible.setText(pwdPassword.getText());

            txtPasswordVisible.setVisible(true);
            txtPasswordVisible.setManaged(true);

            pwdPassword.setVisible(false);
            pwdPassword.setManaged(false);

            btnTogglePassword.setText("HIDE");
            isPasswordVisible = true;
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void openRegisterPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Registration.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            AnchorPane root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) hlRegister.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openResetPasswordPage() {
        try {
            String email = txtUsername.getText().trim();

            if (email.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Error", "Please enter your email");
                return;
            }

            if (userRepository.findByEmail(email).isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Error", "Email not found");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ResetPassword.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            AnchorPane root = loader.load();

            ResetPasswordController controller = loader.getController();
            controller.setUserEmail(email);

            javafx.stage.Stage stage = (javafx.stage.Stage) txtUsername.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}