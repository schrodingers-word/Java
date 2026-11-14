package bank.controller;

import bank.dao.DatabaseConnection;
import bank.dao.DatabaseSeeder;

/**
 * Starts the data layer so the view never has to touch the DAO classes directly.
 */
public class AppStartup {
    public static void initialize() {
        DatabaseConnection.initializeDatabase();
        DatabaseSeeder.seedIfEmpty();
    }
}
