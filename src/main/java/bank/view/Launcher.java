package bank.view;

/**
 * Plain entry point that starts the JavaFX application.
 *
 * Why this class exists: when the class that is run directly extends
 * javafx.application.Application, Java can stop with the error
 * "JavaFX runtime components are missing". Starting through a plain
 * class that does not extend Application avoids that error, so run THIS class
 * from IntelliJ (or use the Maven goal javafx:run).
 */
public class Launcher {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}

