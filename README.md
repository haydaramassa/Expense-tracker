# Expense Tracker Desktop Application

A desktop expense tracking application built with **JavaFX** for the user interface and **Spring Boot** for the backend logic.  
The application allows users to manage categories, add and edit transactions, monitor monthly summaries, and view dashboard statistics in a clean desktop experience.

---

## Overview

This project is a personal finance desktop application that helps users track their income and expenses.

It supports:

- User registration and login
- Password reset
- Category management
- Transaction management
- Dashboard summary
- Monthly summary table
- Monthly transaction details
- Basic chart visualization
- Input validation and password strength validation

---

## Features

### 1. User Management
- Register a new account
- Login with email and password
- Reset password
- Delete account
- Logout

### 2. Category Management
- Create a category
- View all categories for the logged-in user
- Edit category name and color
- Delete category
- Prevent duplicate category names for the same user
- Prevent deleting a category if it already has transactions

### 3. Transaction Management
- Add a transaction
- Edit a transaction
- Delete a transaction
- View recent transactions
- View monthly transactions
- Validate transaction amount
- Prevent invalid or empty input
- Prevent transactions without categories

### 4. Dashboard
- Current balance
- Total income
- Total expense
- Color-based summary display:
    - Green for positive values
    - Red for negative values

### 5. Monthly Summary
- Show income and expense for each month
- Select year from a combo box
- Open monthly details by clicking on a month row
- Prevent opening empty months

### 6. Chart
- Monthly bar chart for income and expense
- Year-based chart loading

---

## Technologies Used

### Backend
- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security Crypto (`PasswordEncoder`)
- Hibernate

### Frontend
- JavaFX
- FXML
- CSS

### Database
- MySQL

### Build Tool
- Maven

---

## Project Structure

```text
src/main/java/com/example/expense_tracker
│
├── config
│   └── PasswordConfig.java
│
├── controller
│   └── AuthController.java
│
├── dto
│   ├── CategoryResponse.java
│   ├── CreateCategoryRequest.java
│   ├── CreateTransactionRequest.java
│   ├── DashboardSummaryResponse.java
│   ├── DeleteUserRequest.java
│   ├── LoginRequest.java
│   ├── MonthlySummaryResponse.java
│   ├── MonthlyTransactionResponse.java
│   ├── RegisterRequest.java
│   ├── ResetPasswordRequest.java
│   ├── TransactionResponse.java
│   ├── UpdateCategoryRequest.java
│   └── UpdateTransactionRequest.java
│
├── model
│   ├── User.java
│   ├── Transaction.java
│   └── TransactionCategory.java
│
├── repository
│   ├── UserRepository.java
│   ├── TransactionRepository.java
│   └── TransactionCategoryRepository.java
│
├── service
│   └── AuthService.java
│
├── ui
│   ├── AddTransactionController.java
│   ├── CategoryItemController.java
│   ├── CreateCategoryController.java
│   ├── DashboardController.java
│   ├── EditTransactionController.java
│   ├── LoginController.java
│   ├── MoneyFormatter.java
│   ├── MonthlyChartController.java
│   ├── MonthlySummaryRow.java
│   ├── MonthlyTransactionsController.java
│   ├── RegistrationController.java
│   ├── ResetPasswordController.java
│   ├── TransactionItemController.java
│   └── ViewCategoriesController.java
│
├── ExpenseTrackerApplication.java
└── FxApp.java

```
## Resources Structure
```text
src/main/resources
│
├── application.properties
├── fxml
│   ├── AddTransaction.fxml
│   ├── CategoryItem.fxml
│   ├── CreateCategory.fxml
│   ├── Dashboard.fxml
│   ├── EditTransaction.fxml
│   ├── LoginView.fxml
│   ├── MonthlyChart.fxml
│   ├── MonthlyTransactions.fxml
│   ├── Registration.fxml
│   ├── ResetPassword.fxml
│   ├── TransactionItem.fxml
│   └── ViewCategories.fxml
│
└── style
└── style.css
```
## How to Run the Project
1. #### Clone the repository
```text
git clone https://github.com/haydaramassa/Expense-tracker.git
cd Expense-tracker
```
2. #### Configure the database

   Update src/main/resources/application.properties with your MySQL settings:
```text
spring.datasource.url=jdbc:mysql://localhost:3306/expense_tracker_db
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true

server.port=8081
```
3. #### Make sure the database exists

Create a MySQL database named:
```text
expense_tracker_db
```

4. #### Run the application

 You can run the project using IntelliJ IDEA or Maven.

 For JavaFX Maven plugin:

```text
mvn javafx:run
```


## Validation Rules

1. Password Rules:
    - At least 8 characters
    - At least 8 characters
    - At least one uppercase letter
    -  At least one lowercase letter
    -  At least one number
    -  At least one special character


2. Transaction Rules :
    - Amount must be greater than 0
    - Amount must not exceed the allowed maximum
    - All fields are required


3. Category Rules :
    - Category name cannot be empty
    - Duplicate category names are not allowed for the same user




## Notes

- Each user manages their own categories and transactions
- Category deletion is blocked if the category is already used in transactions
- The project combines desktop UI and backend logic in one application
- target and IDE-generated files should not be pushed manually if already ignored by .gitignore


## Future Improvements


  - Add better exception handling
  - Add unit and integration tests
  - Improve dashboard charts
  - Export reports to PDF or Excel
  - Add search and filtering features
  - Improve UI styling and responsiveness


## Author
## Haydara Massa


## License

This project is for learning and portfolio purposes.


## Screenshots

### Login
![Login](login.png)

### Registration
![Registration](registeration.png)

### Reset Password
![Reset Password](resetpassword.png)

### Dashboard 1
![Dashboard 1](dashboard.png)

### Dashboard 2
![Dashboard 2](dashboard2.png)

### Dashboard 3
![Dashboard 3](dashboard3.png)

### Dashboard 4
![Dashboard 4](dashboard4.png)

### Dashboard 5
![Dashboard 5](dashboard5.png)

### Add Transaction
![Add Transaction](addtransaction.png)

### Edit Transaction
![Edit Transaction](edittransaction.png)

### Delete Transaction
![Delete Transaction](deletetranscation.png)

### Create New Category
![Create New Category](createnewcategory.png)

### View Category
![View Category](viewcategory.png)

### Edit Category
![Edit Category](editcategory.png)

### Delete Category
![Delete Category](deletecategory.png)

### View Chart 1
![View Chart 1](viewchart1.png)

### View Chart 2
![View Chart 2](viewchart2.png)

### Monthly Transaction
![Monthly Transaction](monthlytransaction.png)
