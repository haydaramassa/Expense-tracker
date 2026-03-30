package com.example.expense_tracker.ui;

import com.example.expense_tracker.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

@Controller
@Scope("prototype")
public class CategoryItemController {

    @FXML
    private Label lblCategoryName;

    @FXML
    private TextField txtCategoryName;

    @FXML
    private Pane colorPane;

    @FXML
    private ColorPicker colorPicker;

    @FXML
    private Button btnEdit;

    @FXML
    private Button btnDelete;

    @FXML
    private Button btnCancelEdit;

    @Autowired
    private AuthService authService;

    private Integer categoryId;
    private String userEmail;
    private String currentColor;
    private ViewCategoriesController parentController;
    private boolean editMode = false;
    private String originalCategoryName;
    private String originalCategoryColor;

    public void setParentController(ViewCategoriesController parentController) {
        this.parentController = parentController;
    }

    public void setCategoryData(Integer categoryId, String userEmail, String categoryName, String color) {
        this.categoryId = categoryId;
        this.userEmail = userEmail;
        this.currentColor = color;

        lblCategoryName.setText(categoryName);
        txtCategoryName.setText(categoryName);

        colorPane.setStyle(
                "-fx-background-color: " + toRgbColor(color) + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: lightgray;" +
                        "-fx-border-radius: 8;"
        );

        try {
            colorPicker.setValue(Color.web(toRgbColor(color)));
        } catch (Exception e) {
            colorPicker.setValue(Color.LIGHTGRAY);
        }

        refreshEditLockState();
    }

    @FXML
    private void toggleEditMode() {
        if (!editMode) {
            enterEditMode();
        } else {
            saveCategory();
        }
    }

    private void enterEditMode() {
        if (parentController != null && parentController.isAnotherCategoryBeingEdited(categoryId)) {
            return;
        }

        originalCategoryName = lblCategoryName.getText();
        originalCategoryColor = currentColor;

        editMode = true;

        lblCategoryName.setVisible(false);
        lblCategoryName.setManaged(false);

        colorPane.setVisible(false);
        colorPane.setManaged(false);

        txtCategoryName.setVisible(true);
        txtCategoryName.setManaged(true);

        colorPicker.setVisible(true);
        colorPicker.setManaged(true);

        btnEdit.setText("Save");

        btnCancelEdit.setVisible(true);
        btnCancelEdit.setManaged(true);

        btnDelete.setVisible(false);
        btnDelete.setManaged(false);

        if (parentController != null) {
            parentController.startCategoryEditing(categoryId);
        }

        refreshEditLockState();
    }

    private void exitEditMode() {
        editMode = false;

        lblCategoryName.setVisible(true);
        lblCategoryName.setManaged(true);

        colorPane.setVisible(true);
        colorPane.setManaged(true);

        txtCategoryName.setVisible(false);
        txtCategoryName.setManaged(false);

        colorPicker.setVisible(false);
        colorPicker.setManaged(false);

        btnEdit.setText("Edit");

        btnCancelEdit.setVisible(false);
        btnCancelEdit.setManaged(false);

        btnDelete.setVisible(true);
        btnDelete.setManaged(true);

        if (parentController != null) {
            parentController.stopCategoryEditing();
        }
    }

    @FXML
    private void cancelEdit() {
        txtCategoryName.setText(originalCategoryName);

        try {
            colorPicker.setValue(Color.web(toRgbColor(originalCategoryColor)));
        } catch (Exception e) {
            colorPicker.setValue(Color.LIGHTGRAY);
        }

        currentColor = originalCategoryColor;
        exitEditMode();
    }

    private void saveCategory() {
        String newName = txtCategoryName.getText().trim();

        if (newName.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Category name cannot be empty");
            return;
        }

        String newColor = toFxColorString(colorPicker.getValue());

        String result = authService.updateCategory(
                categoryId,
                userEmail,
                newName,
                newColor
        );

        if (result.equals("Category updated successfully")) {
            lblCategoryName.setText(newName);
            currentColor = newColor;

            colorPane.setStyle(
                    "-fx-background-color: " + toRgbColor(newColor) + ";" +
                            "-fx-background-radius: 8;" +
                            "-fx-border-color: lightgray;" +
                            "-fx-border-radius: 8;"
            );

            exitEditMode();

            if (parentController != null) {
                parentController.refreshDashboardTransactions();
            }

        } else {
            showAlert(Alert.AlertType.ERROR, "Error", result);
        }
    }

    @FXML
    private void deleteCategory() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete \"" + lblCategoryName.getText() + "\"?");

        java.util.Optional<javafx.scene.control.ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == javafx.scene.control.ButtonType.OK) {
            String deleteResult = authService.deleteCategory(categoryId);

            if (deleteResult.equals("Category deleted successfully")) {
                if (parentController != null) {
                    parentController.refreshCategories();
                    parentController.refreshDashboardTransactions();
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", deleteResult);
            }
        }
    }

    public void refreshEditLockState() {
        if (parentController == null) {
            btnEdit.setDisable(false);
            btnDelete.setDisable(false);
            return;
        }

        boolean disable = parentController.isAnotherCategoryBeingEdited(categoryId) && !editMode;

        btnEdit.setDisable(disable);
        btnDelete.setDisable(disable);
    }

    private String toRgbColor(String fxColor) {
        if (fxColor == null || !fxColor.startsWith("0x") || fxColor.length() != 10) {
            return "#cccccc";
        }

        String hex = fxColor.substring(2, 8);
        return "#" + hex;
    }

    private String toFxColorString(Color color) {
        int r = (int) Math.round(color.getRed() * 255);
        int g = (int) Math.round(color.getGreen() * 255);
        int b = (int) Math.round(color.getBlue() * 255);
        int a = (int) Math.round(color.getOpacity() * 255);

        return String.format("0x%02x%02x%02x%02x", r, g, b, a);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}