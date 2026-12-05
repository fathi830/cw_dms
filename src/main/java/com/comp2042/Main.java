package com.comp2042;

import com.comp2042.view.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Starts the JavaFX application and opens the main menu.
 */
public class Main extends Application {

    private static ViewManager viewManager;

    /** Creates the application. JavaFX calls this when the program starts. */
    public Main(){}

    /**
     * Opens the main menu.
     *
     * @param primaryStage the stage that JavaFX gives (not used, the ViewManager makes its own windows)
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initializeMainMenu();
    }

    /**
     * Launches the application.
     *
     * @param args the command line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Gives the object that keeps the windows.
     *
     * @return the ViewManager of the program
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
