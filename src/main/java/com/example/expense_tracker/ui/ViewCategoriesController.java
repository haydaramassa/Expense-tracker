package com.example.expense_tracker.ui;

import com.example.expense_tracker.FxApp;
import com.example.expense_tracker.dto.CategoryResponse;
import com.example.expense_tracker.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class ViewCategoriesController {

    @FXML
    private VBox categoriesContainer;

    @Autowired
    private AuthService authService;

    private String userEmail;
    private DashboardController parentController;

    private Integer editingCategoryId = null;

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
        loadCategories();
    }

    public void refreshCategories() {
        loadCategories();
    }

    public void setParentController(DashboardController parentController) {
        this.parentController = parentController;
    }

    public boolean isAnotherCategoryBeingEdited(Integer categoryId) {
        return editingCategoryId != null && !editingCategoryId.equals(categoryId);
    }

    public void startCategoryEditing(Integer categoryId) {
        this.editingCategoryId = categoryId;
        updateAllCategoryItemsState();
    }

    public void stopCategoryEditing() {
        this.editingCategoryId = null;
        updateAllCategoryItemsState();
    }

    private void updateAllCategoryItemsState() {
        for (javafx.scene.Node node : categoriesContainer.getChildren()) {
            if (node.getUserData() instanceof CategoryItemController controller) {
                controller.refreshEditLockState();
            }
        }
    }

    private void loadCategories() {
        categoriesContainer.getChildren().clear();

        List<CategoryResponse> categories = authService.getCategoriesByUserEmail(userEmail);

        for (CategoryResponse category : categories) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CategoryItem.fxml"));
                loader.setControllerFactory(FxApp.getContext()::getBean);

                HBox categoryItem = loader.load();

                CategoryItemController controller = loader.getController();
                controller.setParentController(this);
                controller.setCategoryData(
                        category.getCategoryId(),
                        userEmail,
                        category.getCategoryName(),
                        category.getColor()
                );

                categoryItem.setUserData(controller);

                categoriesContainer.getChildren().add(categoryItem);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void refreshDashboardTransactions() {
        if (parentController != null) {
            parentController.refreshTransactions();
        }
    }
}