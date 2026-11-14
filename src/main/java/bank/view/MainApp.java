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
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The view layer. It only talks to the controllers (LoginController, AccountController,
 * CustomerController); it never touches the database classes directly.
 */
public class MainApp extends Application {
    private static final double WINDOW_WIDTH = 960;
    private static final double WINDOW_HEIGHT = 620;
    private static final String NAVY = "#1e3a5f";

    private Stage primaryStage;

    private final LoginController loginController = new LoginController();
    private final AccountController accountController = new AccountController();
    private final CustomerController customerController = new CustomerController();

    // State of the logged-in session
    private Customer currentCustomer;
    private List<Account> currentAccounts = new ArrayList<>();

    // Dashboard widgets that other methods need to update
    private ListView<String> accountListView;
    private Label accountHeaderLabel;
    private Label balanceLabel;
    private Label detailsLabel;
    private TableView<TransactionRow> transactionTable;
    private Button depositButton;
    private Button withdrawButton;
    private Button interestButton;

    // Message from the last dialog that finished successfully
    private String lastMessage;

    @Override
    public void start(Stage stage) {
        try {
            AppStartup.initialize();
        } catch (RuntimeException e) {
            showAlert(Alert.AlertType.ERROR, "The database could not be started:\n" + e.getMessage());
            Platform.exit();
            return;
        }
        primaryStage = stage;
        primaryStage.setTitle("Retail Banking System");
        primaryStage.setMinWidth(780);
        primaryStage.setMinHeight(540);
        showLoginScreen();
        primaryStage.show();
    }

    // ------------------------------------------------------------------ login screen

    private void showLoginScreen() {
        Label title = new Label("Retail Banking System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + NAVY + ";");
        Label subtitle = new Label("Log in to view and manage your accounts");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c0392b;");
        errorLabel.setWrapText(true);

        Button loginButton = new Button("Log in");
        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setStyle("-fx-background-color: " + NAVY + "; -fx-text-fill: white;");

        Button registerButton = new Button("Register a new customer");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        loginButton.setOnAction(event -> handleLogin(usernameField, passwordField, errorLabel));
        registerButton.setOnAction(event -> handleRegister());

        VBox card = new VBox(10, title, subtitle,
                new Label("Username"), usernameField,
                new Label("Password"), passwordField,
                loginButton, errorLabel, registerButton);
        card.setPadding(new Insets(30));
        card.setMaxWidth(360);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 6;"
                + " -fx-background-radius: 6;");

        VBox root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f4f6f9;");

        primaryStage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
    }

    private void handleLogin(TextField usernameField, PasswordField passwordField, Label errorLabel) {
        try {
            LoginResult result = loginController.login(usernameField.getText(), passwordField.getText());
            if (result.isSuccess()) {
                currentCustomer = result.getCustomer();
                showDashboardScreen();
            } else {
                errorLabel.setText(result.getMessage());
                passwordField.clear();
            }
        } catch (RuntimeException e) {
            errorLabel.setText("Something went wrong. Please try again.");
        }
    }

    private void handleRegister() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(primaryStage);
        dialog.setTitle("Register");
        dialog.setHeaderText("Register a new customer");

        ChoiceBox<String> typeBox = new ChoiceBox<>();
        typeBox.getItems().addAll("Individual", "Business");
        typeBox.setValue("Individual");

        Label firstLabel = new Label("First name");
        Label secondLabel = new Label("Surname");
        TextField firstField = new TextField();
        TextField secondField = new TextField();
        TextField addressField = new TextField();
        TextField phoneField = new TextField();
        phoneField.setPromptText("e.g. +267 71234567");
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        PasswordField confirmField = new PasswordField();
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c0392b;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(380);

        // When the customer type changes, the first two labels change with it.
        typeBox.setOnAction(event -> {
            boolean business = "Business".equals(typeBox.getValue());
            firstLabel.setText(business ? "Company name" : "First name");
            secondLabel.setText(business ? "Registration number" : "Surname");
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 20));
        grid.add(new Label("Customer type"), 0, 0);
        grid.add(typeBox, 1, 0);
        grid.add(firstLabel, 0, 1);
        grid.add(firstField, 1, 1);
        grid.add(secondLabel, 0, 2);
        grid.add(secondField, 1, 2);
        grid.add(new Label("Address"), 0, 3);
        grid.add(addressField, 1, 3);
        grid.add(new Label("Phone"), 0, 4);
        grid.add(phoneField, 1, 4);
        grid.add(new Label("Username"), 0, 5);
        grid.add(usernameField, 1, 5);
        grid.add(new Label("Password"), 0, 6);
        grid.add(passwordField, 1, 6);
        grid.add(new Label("Confirm password"), 0, 7);
        grid.add(confirmField, 1, 7);
        grid.add(errorLabel, 0, 8, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // The event filter runs when OK is pressed. If there is a problem it shows the message
        // inside the dialog and consumes the event, which keeps the dialog open.
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String problem = submitRegistration(typeBox.getValue(), firstField.getText(), secondField.getText(),
                    addressField.getText(), phoneField.getText(), usernameField.getText(),
                    passwordField.getText(), confirmField.getText());
            if (problem != null) {
                errorLabel.setText(problem);
                event.consume();
            }
        });

        lastMessage = null;
        Optional<ButtonType> choice = dialog.showAndWait();
        if (choice.isPresent() && choice.get() == ButtonType.OK && lastMessage != null) {
            showAlert(Alert.AlertType.INFORMATION, lastMessage);
        }
    }

    // Returns a problem message, or null when the registration was saved.
    private String submitRegistration(String type, String first, String second, String address,
                                      String phone, String username, String password, String confirm) {
        if (!password.equals(confirm)) {
            return "The two passwords do not match";
        }
        RegistrationResult result;
        if ("Business".equals(type)) {
            result = customerController.registerBusiness(first, second, address, phone, username, password);
        } else {
            result = customerController.registerIndividual(first, second, address, phone, username, password);
        }
        if (!result.isSuccess()) {
            return result.getMessage();
        }
        lastMessage = result.getMessage();
        return null;
    }

    // ------------------------------------------------------------------ dashboard

    private void showDashboardScreen() {
        // Top bar
        Label welcomeLabel = new Label("Welcome, " + currentCustomer.getName());
        welcomeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label idLabel = new Label("Customer ID: " + currentCustomer.getCustomerId());
        idLabel.setStyle("-fx-text-fill: #c9d6e8;");
        VBox welcomeBox = new VBox(2, welcomeLabel, idLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Log out");
        logoutButton.setOnAction(event -> handleLogout());

        HBox topBar = new HBox(10, welcomeBox, spacer, logoutButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: " + NAVY + ";");

        // Left side: the customer's accounts
        accountListView = new ListView<>();
        accountListView.setPrefWidth(280);
        accountListView.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldValue, newValue) -> showSelectedAccount());

        Button openAccountButton = new Button("Open Account");
        openAccountButton.setMaxWidth(Double.MAX_VALUE);
        openAccountButton.setOnAction(event -> handleOpenAccount());

        VBox leftPane = new VBox(10, new Label("Your accounts"), accountListView, openAccountButton);
        leftPane.setPadding(new Insets(15));
        VBox.setVgrow(accountListView, Priority.ALWAYS);

        // Right side: details of the selected account
        accountHeaderLabel = new Label("Select an account");
        accountHeaderLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");
        balanceLabel = new Label();
        balanceLabel.setStyle("-fx-font-size: 15px;");
        detailsLabel = new Label();
        detailsLabel.setWrapText(true);

        depositButton = new Button("Deposit");
        depositButton.setOnAction(event -> handleDeposit());
        withdrawButton = new Button("Withdraw");
        withdrawButton.setOnAction(event -> handleWithdraw());
        interestButton = new Button("Pay monthly interest (demo)");
        interestButton.setOnAction(event -> handleInterest());
        HBox actionBar = new HBox(10, depositButton, withdrawButton, interestButton);

        transactionTable = new TableView<>();
        transactionTable.getColumns().add(makeColumn("Date / time", "date"));
        transactionTable.getColumns().add(makeColumn("Type", "type"));
        transactionTable.getColumns().add(makeColumn("Amount (BWP)", "amount"));
        transactionTable.getColumns().add(makeColumn("Balance after (BWP)", "balanceAfter"));
        transactionTable.getColumns().add(makeColumn("Description", "description"));
        transactionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        transactionTable.setPlaceholder(new Label("No transactions to show"));

        VBox rightPane = new VBox(10, accountHeaderLabel, balanceLabel, detailsLabel, actionBar,
                new Label("Transaction history"), transactionTable);
        rightPane.setPadding(new Insets(15));
        VBox.setVgrow(transactionTable, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(leftPane);
        root.setCenter(rightPane);
        root.setStyle("-fx-background-color: #f4f6f9;");

        primaryStage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
        refreshAccounts(null);
    }

    // Creates one table column that shows the property with the given name of a TransactionRow
    // (for example "date" is read through getDate()).
    private TableColumn<TransactionRow, String> makeColumn(String title, String property) {
        TableColumn<TransactionRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }

    // Reloads the accounts from the database and selects the account with the given number
    // (or the first account if the number is null or not found).
    private void refreshAccounts(String accountNumberToSelect) {
        currentAccounts = accountController.getCustomerAccounts(currentCustomer.getCustomerId());

        List<String> labels = new ArrayList<>();
        for (Account account : currentAccounts) {
            labels.add(account.getAccountNumber() + "  (" + typeName(account) + ")\n"
                    + money(account.getBalance()));
        }
        accountListView.getItems().setAll(labels);

        if (!currentAccounts.isEmpty()) {
            int indexToSelect = 0;
            for (int i = 0; i < currentAccounts.size(); i++) {
                if (currentAccounts.get(i).getAccountNumber().equals(accountNumberToSelect)) {
                    indexToSelect = i;
                }
            }
            accountListView.getSelectionModel().select(indexToSelect);
        }
        showSelectedAccount();
    }

    private Account getSelectedAccount() {
        int index = accountListView.getSelectionModel().getSelectedIndex();
        if (index < 0 || index >= currentAccounts.size()) {
            return null;
        }
        return currentAccounts.get(index);
    }

    // Updates the right-hand side so it matches the selected account.
    private void showSelectedAccount() {
        Account account = getSelectedAccount();

        depositButton.setDisable(account == null);
        withdrawButton.setDisable(account == null);
        interestButton.setDisable(!(account instanceof InterestBearing));

        if (account == null) {
            if (currentAccounts.isEmpty()) {
                accountHeaderLabel.setText("You have no accounts yet");
                detailsLabel.setText("Use \"Open Account\" to create one.");
            } else {
                accountHeaderLabel.setText("Select an account");
                detailsLabel.setText("");
            }
            balanceLabel.setText("");
            transactionTable.getItems().clear();
            return;
        }

        accountHeaderLabel.setText(account.getAccountNumber() + " - " + typeName(account));
        balanceLabel.setText("Balance: " + money(account.getBalance()));
        detailsLabel.setText(describeAccount(account));

        List<TransactionRow> rows = new ArrayList<>();
        List<Transaction> history = accountController.getTransactionHistory(
                currentCustomer.getCustomerId(), account.getAccountNumber());
        for (Transaction transaction : history) {
            rows.add(new TransactionRow(transaction));
        }
        transactionTable.getItems().setAll(rows);
    }

    private String describeAccount(Account account) {
        String text = "Branch: " + account.getBranch() + "   |   Opened: " + account.getDateOpened();
        if (account instanceof InterestBearing) {
            InterestBearing interestAccount = (InterestBearing) account;
            text += "\nInterest rate: " + String.format(Locale.US, "%.2f", interestAccount.getInterestRate() * 100)
                    + "% per month";
        }
        if (account instanceof SavingsAccount) {
            text += "\nWithdrawals are not allowed on a savings account.";
        }
        if (account instanceof ChequeAccount) {
            ChequeAccount cheque = (ChequeAccount) account;
            text += "\nEmployer: " + cheque.getEmployerName() + ", " + cheque.getEmployerAddress();
        }
        return text;
    }

    private String typeName(Account account) {
        if (account instanceof SavingsAccount) return "Savings";
        if (account instanceof InvestmentAccount) return "Investment";
        if (account instanceof ChequeAccount) return "Cheque";
        return "Account";
    }

    // ------------------------------------------------------------------ actions

    private void handleLogout() {
        currentCustomer = null;
        currentAccounts = new ArrayList<>();
        showLoginScreen();
    }

    private void handleDeposit() {
        Account account = getSelectedAccount();
        if (account == null) {
            return;
        }
        Double amount = askForAmount("Deposit Funds", "Deposit into " + account.getAccountNumber());
        if (amount == null) {
            return;
        }
        try {
            OperationResult result = accountController.deposit(
                    currentCustomer.getCustomerId(), account.getAccountNumber(), amount);
            showResult(result);
        } catch (RuntimeException e) {
            showAlert(Alert.AlertType.ERROR, "The deposit could not be completed. No money was moved.");
        }
        refreshAccounts(account.getAccountNumber());
    }

    private void handleWithdraw() {
        Account account = getSelectedAccount();
        if (account == null) {
            return;
        }
        Double amount = askForAmount("Withdraw Funds", "Withdraw from " + account.getAccountNumber());
        if (amount == null) {
            return;
        }
        try {
            OperationResult result = accountController.withdraw(
                    currentCustomer.getCustomerId(), account.getAccountNumber(), amount);
            showResult(result);
        } catch (RuntimeException e) {
            showAlert(Alert.AlertType.ERROR, "The withdrawal could not be completed. No money was moved.");
        }
        refreshAccounts(account.getAccountNumber());
    }

    private void handleInterest() {
        Account account = getSelectedAccount();
        if (account == null) {
            return;
        }
        try {
            OperationResult result = accountController.payMonthlyInterest(
                    currentCustomer.getCustomerId(), account.getAccountNumber());
            showResult(result);
        } catch (RuntimeException e) {
            showAlert(Alert.AlertType.ERROR, "The interest payment could not be completed.");
        }
        refreshAccounts(account.getAccountNumber());
    }

    private void handleOpenAccount() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(primaryStage);
        dialog.setTitle("Open Account");
        dialog.setHeaderText("Open a new account");

        ChoiceBox<String> typeBox = new ChoiceBox<>();
        typeBox.getItems().addAll("Savings", "Investment", "Cheque");
        typeBox.setValue("Savings");

        TextField branchField = new TextField();
        branchField.setPromptText("e.g. Gaborone Main");
        TextField depositField = new TextField("0.00");
        TextField employerNameField = new TextField();
        TextField employerAddressField = new TextField();
        employerNameField.setDisable(true);
        employerAddressField.setDisable(true);

        Label hintLabel = new Label("Savings: earns 0.05% interest per month. Withdrawals are not allowed.");
        hintLabel.setWrapText(true);
        hintLabel.setMaxWidth(380);
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c0392b;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(380);

        // The hint text and the employer fields change with the chosen account type.
        typeBox.setOnAction(event -> {
            String type = typeBox.getValue();
            boolean cheque = "Cheque".equals(type);
            employerNameField.setDisable(!cheque);
            employerAddressField.setDisable(!cheque);
            if ("Investment".equals(type)) {
                hintLabel.setText("Investment: earns 5% interest per month. Needs an opening deposit of at least BWP 500.00.");
            } else if (cheque) {
                hintLabel.setText("Cheque: no interest. The employer's name and address are required.");
            } else {
                hintLabel.setText("Savings: earns 0.05% interest per month. Withdrawals are not allowed.");
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 20));
        grid.add(new Label("Account type"), 0, 0);
        grid.add(typeBox, 1, 0);
        grid.add(new Label("Branch"), 0, 1);
        grid.add(branchField, 1, 1);
        grid.add(new Label("Opening deposit (BWP)"), 0, 2);
        grid.add(depositField, 1, 2);
        grid.add(new Label("Employer name"), 0, 3);
        grid.add(employerNameField, 1, 3);
        grid.add(new Label("Employer address"), 0, 4);
        grid.add(employerAddressField, 1, 4);
        grid.add(hintLabel, 0, 5, 2, 1);
        grid.add(errorLabel, 0, 6, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String problem = submitNewAccount(typeBox.getValue(), branchField.getText(), depositField.getText(),
                    employerNameField.getText(), employerAddressField.getText());
            if (problem != null) {
                errorLabel.setText(problem);
                event.consume();
            }
        });

        lastMessage = null;
        Optional<ButtonType> choice = dialog.showAndWait();
        if (choice.isPresent() && choice.get() == ButtonType.OK && lastMessage != null) {
            showAlert(Alert.AlertType.INFORMATION, lastMessage);
            // The controller's message looks like "Account SAV-1234 opened": word number 2 is the account number.
            String[] words = lastMessage.split(" ");
            String openedNumber = words.length > 1 ? words[1] : null;
            refreshAccounts(openedNumber);
        }
    }

    // Returns a problem message, or null when the account was opened.
    private String submitNewAccount(String type, String branch, String depositText,
                                    String employerName, String employerAddress) {
        double deposit;
        try {
            deposit = Double.parseDouble(depositText.trim());
        } catch (NumberFormatException e) {
            return "Enter the opening deposit as a number, for example 500.00";
        }
        try {
            OperationResult result = accountController.openAccount(
                    currentCustomer.getCustomerId(), type, branch, deposit, employerName, employerAddress);
            if (!result.isSuccess()) {
                return result.getMessage();
            }
            lastMessage = result.getMessage() + "\nOpening balance: " + money(result.getNewBalance());
            return null;
        } catch (RuntimeException e) {
            return "The account could not be opened. Nothing was saved.";
        }
    }

    // ------------------------------------------------------------------ small helpers

    // Asks for an amount. Returns null if the user cancels or types something that is not a number.
    private Double askForAmount(String title, String header) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(primaryStage);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText("Amount (BWP):");
        Optional<String> input = dialog.showAndWait();
        if (input.isEmpty()) {
            return null;
        }
        try {
            return Double.valueOf(input.get().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Please enter a number, for example 250.00");
            return null;
        }
    }

    private void showResult(OperationResult result) {
        if (result.isSuccess()) {
            showAlert(Alert.AlertType.INFORMATION,
                    result.getMessage() + "\nBalance: " + money(result.getNewBalance()));
        } else {
            showAlert(Alert.AlertType.ERROR, result.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String money(double value) {
        return String.format(Locale.US, "BWP %,.2f", value);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
