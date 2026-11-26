package bank.view;

import bank.controller.AccountController;
import bank.controller.AppStartup;
import bank.controller.CustomerController;
import bank.controller.LoginController;
import bank.controller.LoginResult;
import bank.controller.OperationResult;
import bank.controller.RegistrationResult;
import bank.domain.Account;
import bank.domain.ChequeAccount;
import bank.domain.Customer;
import bank.domain.InterestBearing;
import bank.domain.InvestmentAccount;
import bank.domain.SavingsAccount;
import bank.domain.Transaction;
import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.util.List;
import java.util.Optional;

public class MainApp extends Application {
    private final LoginController loginController = new LoginController();
    private final CustomerController customerController = new CustomerController();
    private final AccountController accountController = new AccountController();

    private Stage primaryStage;
    private Customer currentCustomer;
    private List<Account> currentAccounts;

    private ListView<Account> accountListView;
    private Label accountHeaderLabel;
    private Label accountDetailsLabel;
    private TextField amountField;
    private Button withdrawButton;
    private Button interestButton;
    private ListView<String> transactionListView;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        AppStartup.initialize();
        this.primaryStage = stage;
        this.primaryStage.setTitle("Botswana Banking System");
        showAuthScene();
        this.primaryStage.show();
    }

    private void showAuthScene() {
        VBox loginBox = new VBox(10);
        loginBox.setPadding(new Insets(20));
        loginBox.setPrefWidth(340);
        loginBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #dcdcdc; -fx-border-radius: 6;");

        Label loginTitle = new Label("Customer Login");
        loginTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField loginUserField = new TextField();
        loginUserField.setPromptText("Username");

        PasswordField loginPassField = new PasswordField();
        loginPassField.setPromptText("Password");

        Label loginStatusLabel = new Label();
        loginStatusLabel.setWrapText(true);

        Button loginButton = new Button("Login");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setStyle("-fx-background-color: #1f4e78; -fx-text-fill: white; -fx-font-weight: bold;");
        loginButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                LoginResult result = loginController.login(loginUserField.getText(), loginPassField.getText());
                if (result.isSuccess()) {
                    currentCustomer = result.getCustomer();
                    showDashboardScene();
                } else {
                    loginStatusLabel.setStyle("-fx-text-fill: #b00020;");
                    loginStatusLabel.setText(result.getMessage());
                }
            }
        });

        Label demoHint = new Label("Demo logins: pmojuta, cbafana, kalahari, okavango (password: pass123)");
        demoHint.setWrapText(true);
        demoHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #555555;");

        loginBox.getChildren().addAll(loginTitle, new Label("Username"), loginUserField,
                new Label("Password"), loginPassField, loginButton, loginStatusLabel, demoHint);

        VBox registerBox = new VBox(10);
        registerBox.setPadding(new Insets(20));
        registerBox.setPrefWidth(400);
        registerBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #dcdcdc; -fx-border-radius: 6;");

        Label regTitle = new Label("New Customer Registration");
        regTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ToggleGroup typeGroup = new ToggleGroup();
        RadioButton individualRadio = new RadioButton("Individual");
        individualRadio.setToggleGroup(typeGroup);
        individualRadio.setSelected(true);
        RadioButton businessRadio = new RadioButton("Business");
        businessRadio.setToggleGroup(typeGroup);
        HBox typeBox = new HBox(15, individualRadio, businessRadio);

        Label field1Label = new Label("First Name");
        TextField field1 = new TextField();
        Label field2Label = new Label("Surname");
        TextField field2 = new TextField();

        TextField addressField = new TextField();
        TextField phoneField = new TextField();
        TextField regUserField = new TextField();
        PasswordField regPassField = new PasswordField();
        Label regStatusLabel = new Label();
        regStatusLabel.setWrapText(true);

        individualRadio.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                field1Label.setText("First Name");
                field2Label.setText("Surname");
            }
        });

        businessRadio.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                field1Label.setText("Company Name");
                field2Label.setText("Registration Number");
            }
        });

        Button registerButton = new Button("Register Account");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold;");
        registerButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                RegistrationResult result;
                if (individualRadio.isSelected()) {
                    result = customerController.registerIndividual(
                            field1.getText(),
                            field2.getText(),
                            addressField.getText(),
                            phoneField.getText(),
                            regUserField.getText(),
                            regPassField.getText()
                    );
                } else {
                    result = customerController.registerBusiness(
                            field1.getText(),
                            field2.getText(),
                            addressField.getText(),
                            phoneField.getText(),
                            regUserField.getText(),
                            regPassField.getText()
                    );
                }
                if (result.isSuccess()) {
                    regStatusLabel.setStyle("-fx-text-fill: #2e7d32;");
                    field1.clear();
                    field2.clear();
                    addressField.clear();
                    phoneField.clear();
                    regUserField.clear();
                    regPassField.clear();
                } else {
                    regStatusLabel.setStyle("-fx-text-fill: #b00020;");
                }
                regStatusLabel.setText(result.getMessage());
            }
        });

        registerBox.getChildren().addAll(
                regTitle, typeBox,
                field1Label, field1,
                field2Label, field2,
                new Label("Address"), addressField,
                new Label("Phone"), phoneField,
                new Label("Username"), regUserField,
                new Label("Password"), regPassField,
                registerButton, regStatusLabel
        );

        HBox root = new HBox(24, loginBox, registerBox);
        root.setPadding(new Insets(24));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #f4f6f9;");

        primaryStage.setScene(new Scene(root, 840, 620));
    }

    private void showDashboardScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #f4f6f9;");

        Label welcomeLabel = new Label("Welcome, " + currentCustomer.getName()
                + " (" + currentCustomer.getCustomerId() + ")  |  Phone: " + currentCustomer.getPhone());
        welcomeLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Button openAccountButton = new Button("Open New Account");
        openAccountButton.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold;");
        openAccountButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                showOpenAccountDialog();
            }
        });

        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                currentCustomer = null;
                currentAccounts = null;
                showAuthScene();
            }
        });

        HBox topActions = new HBox(10, openAccountButton, logoutButton);
        topActions.setAlignment(Pos.CENTER_RIGHT);

        BorderPane topBar = new BorderPane();
        topBar.setLeft(welcomeLabel);
        topBar.setRight(topActions);
        topBar.setPadding(new Insets(0, 0, 14, 0));
        root.setTop(topBar);

        VBox leftPane = new VBox(10);
        leftPane.setPrefWidth(280);
        leftPane.setPadding(new Insets(12));
        leftPane.setStyle("-fx-background-color: #ffffff; -fx-border-color: #dcdcdc; -fx-border-radius: 6;");

        Label accountsTitle = new Label("Your Accounts");
        accountsTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        accountListView = new ListView<>();
        VBox.setVgrow(accountListView, Priority.ALWAYS);
        accountListView.setCellFactory(new Callback<ListView<Account>, ListCell<Account>>() {
            @Override
            public ListCell<Account> call(ListView<Account> listView) {
                return new ListCell<Account>() {
                    @Override
                    protected void updateItem(Account item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                        } else {
                            setText(item.getAccountNumber() + " (" + getAccountTypeLabel(item) + ")\n"
                                    + String.format("Balance: BWP %.2f", item.getBalance()));
                        }
                    }
                };
            }
        });

        accountListView.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Account>() {
            @Override
            public void changed(ObservableValue<? extends Account> observable, Account oldValue, Account newValue) {
                updateSelectedAccountPanel(newValue);
            }
        });

        leftPane.getChildren().addAll(accountsTitle, accountListView);
        root.setLeft(leftPane);

        VBox centerPane = new VBox(12);
        centerPane.setPadding(new Insets(16));
        centerPane.setStyle("-fx-background-color: #ffffff; -fx-border-color: #dcdcdc; -fx-border-radius: 6;");
        BorderPane.setMargin(centerPane, new Insets(0, 0, 0, 16));

        accountHeaderLabel = new Label("Select an account");
        accountHeaderLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");

        accountDetailsLabel = new Label("No account selected.");
        accountDetailsLabel.setWrapText(true);

        amountField = new TextField();
        amountField.setPromptText("Amount (BWP)");
        amountField.setPrefWidth(160);

        Button depositButton = new Button("Deposit");
        depositButton.setStyle("-fx-background-color: #1f4e78; -fx-text-fill: white;");
        depositButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                handleDeposit();
            }
        });

        withdrawButton = new Button("Withdraw");
        withdrawButton.setStyle("-fx-background-color: #b00020; -fx-text-fill: white;");
        withdrawButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                handleWithdraw();
            }
        });

        interestButton = new Button("Pay Monthly Interest");
        interestButton.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white;");
        interestButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                handlePayInterest();
            }
        });

        HBox actionRow = new HBox(10, amountField, depositButton, withdrawButton, interestButton);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        Label historyTitle = new Label("Transaction History");
        historyTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        transactionListView = new ListView<>();
        VBox.setVgrow(transactionListView, Priority.ALWAYS);

        centerPane.getChildren().addAll(
                accountHeaderLabel,
                accountDetailsLabel,
                new Separator(),
                actionRow,
                new Separator(),
                historyTitle,
                transactionListView
        );
        root.setCenter(centerPane);

        primaryStage.setScene(new Scene(root, 960, 620));
        refreshAccounts(null);
    }

    private void refreshAccounts(String accountNumberToSelect) {
        currentAccounts = accountController.getCustomerAccounts(currentCustomer.getCustomerId());
        accountListView.getItems().setAll(currentAccounts);

        if (currentAccounts.isEmpty()) {
            updateSelectedAccountPanel(null);
            return;
        }

        Account toSelect = currentAccounts.get(0);
        if (accountNumberToSelect != null) {
            for (Account acc : currentAccounts) {
                if (acc.getAccountNumber().equals(accountNumberToSelect)) {
                    toSelect = acc;
                    break;
                }
            }
        }
        accountListView.getSelectionModel().select(toSelect);
        updateSelectedAccountPanel(toSelect);
    }

    private void updateSelectedAccountPanel(Account account) {
        transactionListView.getItems().clear();
        if (account == null) {
            accountHeaderLabel.setText("No Account Selected");
            accountDetailsLabel.setText("Click 'Open New Account' to create your first account.");
            withdrawButton.setDisable(true);
            interestButton.setDisable(true);
            return;
        }

        String typeLabel = getAccountTypeLabel(account);
        accountHeaderLabel.setText(account.getAccountNumber() + " - " + typeLabel);

        StringBuilder details = new StringBuilder();
        details.append(String.format("Current Balance: BWP %.2f  |  Branch: %s  |  Opened: %s",
                account.getBalance(), account.getBranch(), account.getDateOpened()));
        if (account instanceof InterestBearing bearing) {
            details.append(String.format("  |  Monthly Rate: %.2f%%", bearing.getInterestRate() * 100));
        }
        if (account instanceof ChequeAccount cheque) {
            details.append("  |  Employer: ").append(cheque.getEmployerName())
                    .append(" (").append(cheque.getEmployerAddress()).append(")");
        }
        accountDetailsLabel.setText(details.toString());

        withdrawButton.setDisable(account instanceof SavingsAccount);
        interestButton.setDisable(!(account instanceof InterestBearing));

        List<Transaction> history = accountController.getTransactionHistory(
                currentCustomer.getCustomerId(),
                account.getAccountNumber()
        );
        for (Transaction tx : history) {
            transactionListView.getItems().add(tx.toString());
        }
    }

    private void handleDeposit() {
        Account selected = accountListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Double amount = parseAmount(amountField.getText());
        if (amount == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid Amount", "Please enter a valid numeric deposit amount.");
            return;
        }
        OperationResult result = accountController.deposit(
                currentCustomer.getCustomerId(),
                selected.getAccountNumber(),
                amount
        );
        if (result.isSuccess()) {
            amountField.clear();
            refreshAccounts(selected.getAccountNumber());
            showAlert(Alert.AlertType.INFORMATION, "Deposit Successful", result.getMessage());
        } else {
            showAlert(Alert.AlertType.ERROR, "Deposit Failed", result.getMessage());
        }
    }

    private void handleWithdraw() {
        Account selected = accountListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Double amount = parseAmount(amountField.getText());
        if (amount == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid Amount", "Please enter a valid numeric withdrawal amount.");
            return;
        }
        OperationResult result = accountController.withdraw(
                currentCustomer.getCustomerId(),
                selected.getAccountNumber(),
                amount
        );
        if (result.isSuccess()) {
            amountField.clear();
            refreshAccounts(selected.getAccountNumber());
            showAlert(Alert.AlertType.INFORMATION, "Withdrawal Successful", result.getMessage());
        } else {
            showAlert(Alert.AlertType.ERROR, "Withdrawal Failed", result.getMessage());
        }
    }

    private void handlePayInterest() {
        Account selected = accountListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        OperationResult result = accountController.payMonthlyInterest(
                currentCustomer.getCustomerId(),
                selected.getAccountNumber()
        );
        if (result.isSuccess()) {
            refreshAccounts(selected.getAccountNumber());
            showAlert(Alert.AlertType.INFORMATION, "Interest Credited", result.getMessage());
        } else {
            showAlert(Alert.AlertType.ERROR, "Interest Payment Blocked", result.getMessage());
        }
    }

    private void showOpenAccountDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Open New Bank Account");
        dialog.setHeaderText("Enter details for the new account");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("SAVINGS", "INVESTMENT", "CHEQUE");
        typeBox.setValue("SAVINGS");

        TextField branchField = new TextField("Gaborone Main");
        TextField depositField = new TextField("0.00");
        TextField employerNameField = new TextField();
        employerNameField.setPromptText("Required for Cheque Account");
        TextField employerAddressField = new TextField();
        employerAddressField.setPromptText("Required for Cheque Account");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Account Type:"), 0, 0);
        grid.add(typeBox, 1, 0);
        grid.add(new Label("Branch:"), 0, 1);
        grid.add(branchField, 1, 1);
        grid.add(new Label("Initial Deposit (BWP):"), 0, 2);
        grid.add(depositField, 1, 2);
        grid.add(new Label("Employer Name:"), 0, 3);
        grid.add(employerNameField, 1, 3);
        grid.add(new Label("Employer Address:"), 0, 4);
        grid.add(employerAddressField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> choice = dialog.showAndWait();
        if (choice.isPresent() && choice.get() == ButtonType.OK) {
            Double initialDeposit = parseAmount(depositField.getText());
            if (initialDeposit == null) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Initial deposit must be a valid number.");
                return;
            }
            OperationResult result = accountController.openAccount(
                    currentCustomer.getCustomerId(),
                    typeBox.getValue(),
                    branchField.getText(),
                    initialDeposit,
                    employerNameField.getText(),
                    employerAddressField.getText()
            );
            if (result.isSuccess()) {
                refreshAccounts(null);
                showAlert(Alert.AlertType.INFORMATION, "Account Opened", result.getMessage());
            } else {
                showAlert(Alert.AlertType.ERROR, "Validation Error", result.getMessage());
            }
        }
    }

    private static Double parseAmount(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String getAccountTypeLabel(Account account) {
        if (account instanceof SavingsAccount) {
            return "Savings";
        }
        if (account instanceof InvestmentAccount) {
            return "Investment";
        }
        if (account instanceof ChequeAccount) {
            return "Cheque";
        }
        return "Account";
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}