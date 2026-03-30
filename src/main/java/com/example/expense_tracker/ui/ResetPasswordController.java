package com.example.expense_tracker.ui;

import com.example.expense_tracker.FxApp;
import com.example.expense_tracker.service.AuthService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.AnchorPane;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class ResetPasswordController {

    @FXML
    private Hyperlink resetBackToLoginLink;

    @FXML
    private Button resetChangePasswordBtn;

    @FXML
    private PasswordField resetConfirmPasswordField;

    @FXML
    private TextField resetConfirmPasswordTextField;

    @FXML
    private PasswordField resetPasswordField;

    @FXML
    private Label resetPasswordMatchLabel;

    @FXML
    private Label resetPasswordRulesLabel;

    @FXML
    private ProgressBar resetPasswordStrengthBar;

    @FXML
    private Label resetPasswordStrengthValueLabel;

    @FXML
    private TextField resetPasswordTextField;

    @FXML
    private Button resetToggleConfirmPasswordBtn;

    @FXML
    private Button resetTogglePasswordBtn;

    @Autowired
    private AuthService authService;

    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;
    private String userEmail;

    private static final String PASSWORD_REGEX =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&+\\-_#/\\\\.,])[A-Za-z\\d@$!%*?&+\\-_#/\\\\.,]{8,}$";
    private static final String SPECIAL_CHAR_REGEX = ".*[@$!%*?&+\\-_#/\\\\.,].*";

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    @FXML
    public void initialize() {
        Platform.runLater(() -> resetPasswordField.requestFocus());

        initializePasswordStrength();
        initializeLabels();
        setupListeners();
        updateChangePasswordButtonState();
        updatePasswordRulesHint("");

        resetPasswordRulesLabel.setVisible(false);
        resetPasswordRulesLabel.setManaged(false);

        resetPasswordField.setVisible(true);
        resetPasswordField.setManaged(true);
        resetPasswordTextField.setVisible(false);
        resetPasswordTextField.setManaged(false);

        resetConfirmPasswordField.setVisible(true);
        resetConfirmPasswordField.setManaged(true);
        resetConfirmPasswordTextField.setVisible(false);
        resetConfirmPasswordTextField.setManaged(false);

        resetPasswordField.setOnMouseEntered(e -> showPasswordRules());
        resetPasswordField.setOnMouseExited(e -> hidePasswordRulesIfNeeded());

        resetPasswordTextField.setOnMouseEntered(e -> showPasswordRules());
        resetPasswordTextField.setOnMouseExited(e -> hidePasswordRulesIfNeeded());

        bindPasswordFields();
        bindConfirmPasswordFields();
    }

    @FXML
    private void resetChangePasswordBtn() {
        String password = getPassword();
        String confirmPassword = getConfirmPassword();

        String result = authService.resetPassword(userEmail, password, confirmPassword);

        if (result.equals("Password changed successfully")) {
            showAlert(Alert.AlertType.INFORMATION, "Success", result);
            clearFields();
            openLoginPage();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", result);
        }
    }

    @FXML
    private void togglePasswordVisibility() {
        isPasswordVisible = toggleVisibility(
                resetPasswordField,
                resetPasswordTextField,
                isPasswordVisible,
                resetTogglePasswordBtn
        );

        String password = getPassword();
        updatePasswordStrength(password);
        updatePasswordRulesHint(password);
        checkPasswordMatch();
        updateChangePasswordButtonState();
    }

    @FXML
    private void toggleConfirmPasswordVisibility() {
        isConfirmPasswordVisible = toggleVisibility(
                resetConfirmPasswordField,
                resetConfirmPasswordTextField,
                isConfirmPasswordVisible,
                resetToggleConfirmPasswordBtn
        );

        checkPasswordMatch();
        updateChangePasswordButtonState();
    }

    @FXML
    private void openLoginPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            AnchorPane root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) resetBackToLoginLink.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializePasswordStrength() {
        resetPasswordStrengthBar.setProgress(0);
        resetPasswordStrengthBar.setStyle("-fx-accent: gray;");
        resetPasswordStrengthValueLabel.setText("");
        resetChangePasswordBtn.setDisable(true);
    }

    private void initializeLabels() {
        resetPasswordMatchLabel.setText("");
        resetPasswordRulesLabel.setText("");
    }

    private void setupListeners() {
        addPasswordFieldListener(resetPasswordField);
        addPasswordFieldListener(resetPasswordTextField);
        addConfirmPasswordFieldListener(resetConfirmPasswordField);
        addConfirmPasswordFieldListener(resetConfirmPasswordTextField);
    }

    private void bindPasswordFields() {
        resetPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!resetPasswordTextField.getText().equals(newVal)) {
                resetPasswordTextField.setText(newVal);
            }
        });

        resetPasswordTextField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!resetPasswordField.getText().equals(newVal)) {
                resetPasswordField.setText(newVal);
            }
        });
    }

    private void bindConfirmPasswordFields() {
        resetConfirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!resetConfirmPasswordTextField.getText().equals(newVal)) {
                resetConfirmPasswordTextField.setText(newVal);
            }
        });

        resetConfirmPasswordTextField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!resetConfirmPasswordField.getText().equals(newVal)) {
                resetConfirmPasswordField.setText(newVal);
            }
        });
    }

    private void addPasswordFieldListener(TextInputControl field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            String password = getPassword();
            updatePasswordStrength(password);
            updatePasswordRulesHint(password);
            checkPasswordMatch();
            updateChangePasswordButtonState();
        });
    }

    private void addConfirmPasswordFieldListener(TextInputControl field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            checkPasswordMatch();
            updateChangePasswordButtonState();
        });
    }

    private String getPassword() {
        return isPasswordVisible ? resetPasswordTextField.getText() : resetPasswordField.getText();
    }

    private String getConfirmPassword() {
        return isConfirmPasswordVisible
                ? resetConfirmPasswordTextField.getText()
                : resetConfirmPasswordField.getText();
    }

    private boolean isValidPassword(String password) {
        return password.matches(PASSWORD_REGEX);
    }

    private boolean toggleVisibility(PasswordField passwordField,
                                     TextField textField,
                                     boolean currentlyVisible,
                                     Button toggleButton) {

        if (currentlyVisible) {
            passwordField.setText(textField.getText());
            setFieldVisibility(passwordField, true);
            setFieldVisibility(textField, false);
            toggleButton.setText("SHOW");
            return false;
        } else {
            textField.setText(passwordField.getText());
            setFieldVisibility(textField, true);
            setFieldVisibility(passwordField, false);
            toggleButton.setText("HIDE");
            return true;
        }
    }

    private void setFieldVisibility(Control field, boolean visible) {
        field.setVisible(visible);
        field.setManaged(visible);
    }

    private void updatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            resetPasswordStrengthBar.setProgress(0);
            resetPasswordStrengthBar.setStyle("-fx-accent: gray;");
            resetPasswordStrengthValueLabel.setText("");
            return;
        }

        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*\\d.*")) score++;
        if (password.matches(SPECIAL_CHAR_REGEX)) score++;

        double strength = score / 5.0;
        resetPasswordStrengthBar.setProgress(strength);

        if (strength <= 0.4) {
            setPasswordStrengthUI("Weak", "red");
        } else if (strength <= 0.7) {
            setPasswordStrengthUI("Medium", "orange");
        } else {
            setPasswordStrengthUI("Strong", "green");
        }
    }

    private void setPasswordStrengthUI(String text, String color) {
        resetPasswordStrengthValueLabel.setText(text);
        resetPasswordStrengthValueLabel.setStyle("-fx-text-fill: " + color + ";");
        resetPasswordStrengthBar.setStyle("-fx-accent: " + color + ";");
    }

    private void updatePasswordRulesHint(String password) {
        if (password == null || password.isEmpty()) {
            resetPasswordRulesLabel.setText(
                    "Password must contain:\n" +
                            "• At least 8 characters\n" +
                            "• One uppercase letter\n" +
                            "• One lowercase letter\n" +
                            "• One number\n" +
                            "• One special character"
            );
            resetPasswordRulesLabel.setStyle("-fx-text-fill: gray;");
            return;
        }

        StringBuilder missingRules = new StringBuilder();

        if (password.length() < 8) missingRules.append("• At least 8 characters\n");
        if (!password.matches(".*[A-Z].*")) missingRules.append("• One uppercase letter\n");
        if (!password.matches(".*[a-z].*")) missingRules.append("• One lowercase letter\n");
        if (!password.matches(".*\\d.*")) missingRules.append("• One number\n");
        if (!password.matches(SPECIAL_CHAR_REGEX)) missingRules.append("• One special character\n");

        if (missingRules.isEmpty()) {
            resetPasswordRulesLabel.setText("✔ Password meets all requirements");
            resetPasswordRulesLabel.setStyle("-fx-text-fill: green;");
        } else {
            resetPasswordRulesLabel.setText("Missing:\n" + missingRules);
            resetPasswordRulesLabel.setStyle("-fx-text-fill: #cc8400;");
        }
    }

    private void showPasswordRules() {
        resetPasswordRulesLabel.setVisible(true);
        resetPasswordRulesLabel.setManaged(true);
        updatePasswordRulesHint(getPassword());
    }

    private void hidePasswordRulesIfNeeded() {
        String password = getPassword();
        if (password == null || password.isEmpty()) {
            resetPasswordRulesLabel.setVisible(false);
            resetPasswordRulesLabel.setManaged(false);
        }
    }

    private void checkPasswordMatch() {
        String password = getPassword();
        String confirmPassword = getConfirmPassword();

        if (password.isEmpty() || confirmPassword.isEmpty()) {
            resetPasswordMatchLabel.setText("");
            return;
        }

        if (password.equals(confirmPassword)) {
            resetPasswordMatchLabel.setText("✔ Passwords match");
            resetPasswordMatchLabel.setStyle("-fx-text-fill: green;");
        } else {
            resetPasswordMatchLabel.setText("✖ Passwords do not match");
            resetPasswordMatchLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void updateChangePasswordButtonState() {
        String password = getPassword();
        String confirmPassword = getConfirmPassword();

        boolean allFieldsFilled = !password.isEmpty() && !confirmPassword.isEmpty();
        boolean validPassword = isValidPassword(password);
        boolean passwordsMatch = password.equals(confirmPassword);

        resetChangePasswordBtn.setDisable(!(allFieldsFilled && validPassword && passwordsMatch));
    }

    private void clearFields() {
        resetPasswordField.clear();
        resetPasswordTextField.clear();
        resetConfirmPasswordField.clear();
        resetConfirmPasswordTextField.clear();

        resetPasswordMatchLabel.setText("");
        resetPasswordRulesLabel.setText("");
        resetPasswordStrengthValueLabel.setText("");
        resetPasswordStrengthBar.setProgress(0);
        resetPasswordStrengthBar.setStyle("-fx-accent: gray;");

        resetPasswordRulesLabel.setVisible(false);
        resetPasswordRulesLabel.setManaged(false);

        if (isPasswordVisible) {
            togglePasswordVisibility();
        }

        if (isConfirmPasswordVisible) {
            toggleConfirmPasswordVisibility();
        }

        resetChangePasswordBtn.setDisable(true);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}