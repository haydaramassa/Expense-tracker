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
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;

@Controller
public class RegistrationController {

    @FXML
    private TextField registerFullNameField;

    @FXML
    private Button registerBtn;

    @FXML
    private ImageView registerConfirmPasswordEyeIcon;

    @FXML
    private PasswordField registerConfirmPasswordField;

    @FXML
    private TextField registerConfirmPasswordTextField;

    @FXML
    private TextField registerEmailField;

    @FXML
    private AnchorPane registerFormPane;

    @FXML
    private Hyperlink registerLoginLink;

    @FXML
    private AnchorPane registerPane;

    @FXML
    private ImageView registerPasswordEyeIcon;

    @FXML
    private PasswordField registerPasswordField;

    @FXML
    private TextField registerPasswordTextField;

    @FXML
    private Button registerToggleConfirmPasswordBtn;

    @FXML
    private Button registerTogglePasswordBtn;

    @FXML
    private ProgressBar registerPasswordStrengthBar;

    @FXML
    private Label registerPasswordStrengthValueLabel;

    @FXML
    private Label registerPasswordMatchLabel;

    @FXML
    private Label fullNameErrorLabel;

    @FXML
    private Label emailErrorLabel;

    @FXML
    private Label registerPasswordRulesLabel;

    @Autowired
    private AuthService authService;

    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    private static final String FULL_NAME_REGEX = "^[A-Z][a-zA-Z]*\\s[A-Z][a-zA-Z]*$";
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PASSWORD_REGEX =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&+\\-_#/\\\\.,])[A-Za-z\\d@$!%*?&+\\-_#/\\\\.,]{8,}$";
    private static final String SPECIAL_CHAR_REGEX = ".*[@$!%*?&+\\-_#/\\\\.,].*";

    @FXML
    public void initialize() {
        Platform.runLater(() -> registerFullNameField.requestFocus());

        initializePasswordStrength();
        initializeValidationLabels();
        setupListeners();
        updateRegisterButtonState();
        updatePasswordRulesHint("");

        registerPasswordRulesLabel.setVisible(false);
        registerPasswordRulesLabel.setManaged(false);

        registerPasswordField.setOnMouseEntered(e -> showPasswordRules());
        registerPasswordField.setOnMouseExited(e -> hidePasswordRulesIfNeeded());

        registerPasswordTextField.setOnMouseEntered(e -> showPasswordRules());
        registerPasswordTextField.setOnMouseExited(e -> hidePasswordRulesIfNeeded());
    }

    @FXML
    private void registerBtn() {
        String fullName = registerFullNameField.getText().trim();
        String email = registerEmailField.getText().trim();
        String password = getPassword();
        String confirmPassword = getConfirmPassword();

        String result = authService.register(fullName, email, password, confirmPassword);

        if (result.equals("Account created successfully")) {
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
                registerPasswordField,
                registerPasswordTextField,
                isPasswordVisible,
                registerTogglePasswordBtn
        );

        String password = getPassword();
        updatePasswordStrength(password);
        updatePasswordRulesHint(password);
        checkPasswordMatch();
        updateRegisterButtonState();
    }

    @FXML
    private void toggleConfirmPasswordVisibility() {
        isConfirmPasswordVisible = toggleVisibility(
                registerConfirmPasswordField,
                registerConfirmPasswordTextField,
                isConfirmPasswordVisible,
                registerToggleConfirmPasswordBtn
        );

        checkPasswordMatch();
        updateRegisterButtonState();
    }

    @FXML
    private void openLoginPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            AnchorPane root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) registerLoginLink.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializePasswordStrength() {
        registerPasswordStrengthBar.setProgress(0);
        registerPasswordStrengthBar.setStyle("-fx-accent: gray;");
        registerPasswordStrengthValueLabel.setText("");
        registerBtn.setDisable(true);
    }

    private void initializeValidationLabels() {
        fullNameErrorLabel.setText("");
        emailErrorLabel.setText("");
        registerPasswordMatchLabel.setText("");
        registerPasswordRulesLabel.setText("");
    }

    private void setupListeners() {
        registerFullNameField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateFullNameValidation();
            updateRegisterButtonState();
        });

        registerEmailField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateEmailValidation();
            updateRegisterButtonState();
        });

        addPasswordFieldListener(registerPasswordField);
        addPasswordFieldListener(registerPasswordTextField);
        addConfirmPasswordFieldListener(registerConfirmPasswordField);
        addConfirmPasswordFieldListener(registerConfirmPasswordTextField);
    }

    private void addPasswordFieldListener(TextInputControl field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            String password = getPassword();
            updatePasswordStrength(password);
            updatePasswordRulesHint(password);
            checkPasswordMatch();
            updateRegisterButtonState();
        });
    }

    private void addConfirmPasswordFieldListener(TextInputControl field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            checkPasswordMatch();
            updateRegisterButtonState();
        });
    }

    private String getPassword() {
        return isPasswordVisible ? registerPasswordTextField.getText() : registerPasswordField.getText();
    }

    private String getConfirmPassword() {
        return isConfirmPasswordVisible
                ? registerConfirmPasswordTextField.getText()
                : registerConfirmPasswordField.getText();
    }

    private boolean isValidFullName(String fullName) {
        return fullName.matches(FULL_NAME_REGEX);
    }

    private boolean isValidEmail(String email) {
        return email.matches(EMAIL_REGEX);
    }

    private boolean isValidPassword(String password) {
        return password.matches(PASSWORD_REGEX);
    }

    private void updateFullNameValidation() {
        String fullName = registerFullNameField.getText().trim();

        if (fullName.isEmpty()) {
            fullNameErrorLabel.setText("");
        } else if (!isValidFullName(fullName)) {
            fullNameErrorLabel.setText("Enter first and last name, both start with capital");
        } else {
            fullNameErrorLabel.setText("");
        }
    }

    private void updateEmailValidation() {
        String email = registerEmailField.getText().trim();

        if (email.isEmpty()) {
            emailErrorLabel.setText("");
        } else if (!isValidEmail(email)) {
            emailErrorLabel.setText("Enter a valid email address");
        } else {
            emailErrorLabel.setText("");
        }
    }

    private boolean toggleVisibility(PasswordField passwordField,
                                     TextField textField,
                                     boolean currentlyVisible,
                                     Button toggleButton) {

        if (currentlyVisible) {
            passwordField.setText(textField.getText());
            setFieldVisibility(passwordField, true);
            setFieldVisibility(textField, false);
            toggleButton.setText("Show");
            return false;
        } else {
            textField.setText(passwordField.getText());
            setFieldVisibility(textField, true);
            setFieldVisibility(passwordField, false);
            toggleButton.setText("Hide");
            return true;
        }
    }

    private void setFieldVisibility(Control field, boolean visible) {
        field.setVisible(visible);
        field.setManaged(visible);
    }

    private void updatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            registerPasswordStrengthBar.setProgress(0);
            registerPasswordStrengthBar.setStyle("-fx-accent: gray;");
            registerPasswordStrengthValueLabel.setText("");
            return;
        }

        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*\\d.*")) score++;
        if (password.matches(SPECIAL_CHAR_REGEX)) score++;

        double strength = score / 5.0;
        registerPasswordStrengthBar.setProgress(strength);

        if (strength <= 0.4) {
            setPasswordStrengthUI("Weak", "red");
        } else if (strength <= 0.7) {
            setPasswordStrengthUI("Medium", "orange");
        } else {
            setPasswordStrengthUI("Strong", "green");
        }
    }

    private void setPasswordStrengthUI(String text, String color) {
        registerPasswordStrengthValueLabel.setText(text);
        registerPasswordStrengthValueLabel.setStyle("-fx-text-fill: " + color + ";");
        registerPasswordStrengthBar.setStyle("-fx-accent: " + color + ";");
    }

    private void updatePasswordRulesHint(String password) {
        if (password == null || password.isEmpty()) {
            registerPasswordRulesLabel.setText(
                    "Password must contain:\n" +
                            "• At least 8 characters\n" +
                            "• One uppercase letter\n" +
                            "• One lowercase letter\n" +
                            "• One number\n" +
                            "• One special character"
            );
            registerPasswordRulesLabel.setStyle("-fx-text-fill: gray;");
            return;
        }

        List<String> missingRules = new ArrayList<>();

        if (password.length() < 8) {
            missingRules.add("• At least 8 characters");
        }
        if (!password.matches(".*[A-Z].*")) {
            missingRules.add("• One uppercase letter");
        }
        if (!password.matches(".*[a-z].*")) {
            missingRules.add("• One lowercase letter");
        }
        if (!password.matches(".*\\d.*")) {
            missingRules.add("• One number");
        }
        if (!password.matches(SPECIAL_CHAR_REGEX)) {
            missingRules.add("• One special character");
        }

        if (missingRules.isEmpty()) {
            registerPasswordRulesLabel.setText("✔ Password meets all requirements");
            registerPasswordRulesLabel.setStyle("-fx-text-fill: green;");
        } else {
            registerPasswordRulesLabel.setText("Missing:\n" + String.join("\n", missingRules));
            registerPasswordRulesLabel.setStyle("-fx-text-fill: #cc8400;");
        }
    }

    private void showPasswordRules() {
        registerPasswordRulesLabel.setVisible(true);
        registerPasswordRulesLabel.setManaged(true);
        updatePasswordRulesHint(getPassword());
    }

    private void hidePasswordRulesIfNeeded() {
        String password = getPassword();
        if (password == null || password.isEmpty()) {
            registerPasswordRulesLabel.setVisible(false);
            registerPasswordRulesLabel.setManaged(false);
        }
    }

    private void checkPasswordMatch() {
        String password = getPassword();
        String confirmPassword = getConfirmPassword();

        if (password.isEmpty() || confirmPassword.isEmpty()) {
            registerPasswordMatchLabel.setText("");
            return;
        }

        if (password.equals(confirmPassword)) {
            registerPasswordMatchLabel.setText("✔ Passwords match");
            registerPasswordMatchLabel.setStyle("-fx-text-fill: green;");
        } else {
            registerPasswordMatchLabel.setText("✖ Passwords do not match");
            registerPasswordMatchLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void updateRegisterButtonState() {
        String fullName = registerFullNameField.getText().trim();
        String email = registerEmailField.getText().trim();
        String password = getPassword();
        String confirmPassword = getConfirmPassword();

        boolean allFieldsFilled = !fullName.isEmpty()
                && !email.isEmpty()
                && !password.isEmpty()
                && !confirmPassword.isEmpty();

        boolean validFullName = isValidFullName(fullName);
        boolean validEmail = isValidEmail(email);
        boolean validPassword = isValidPassword(password);
        boolean passwordsMatch = password.equals(confirmPassword);

        registerBtn.setDisable(!(allFieldsFilled && validFullName && validEmail && validPassword && passwordsMatch));
    }

    private void clearFields() {
        registerFullNameField.clear();
        registerEmailField.clear();
        registerPasswordField.clear();
        registerConfirmPasswordField.clear();
        registerPasswordTextField.clear();
        registerConfirmPasswordTextField.clear();

        initializeValidationLabels();
        initializePasswordStrength();
        updatePasswordRulesHint("");

        registerPasswordRulesLabel.setVisible(false);
        registerPasswordRulesLabel.setManaged(false);

        registerBtn.setDisable(true);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}