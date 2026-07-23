package utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import java.io.IOException;

/**
 * Utility for managing view transitions and loading FXML panels.
 */
public class NavigationUtils {
    private static Pane mainContainer; // Reference to the main center StackPane/Pane

    /**
     * Configures the main content container where views will be loaded.
     */
    public static void setMainContainer(Pane container) {
        mainContainer = container;
    }

    /**
     * Swaps the loaded view in the main container.
     * @param fxmlResourcePath Absolute path in classpath, e.g., "/resources/fxml/login.fxml"
     */
    public static void navigateTo(String fxmlResourcePath) {
        if (mainContainer == null) {
            System.err.println("Navigation main container is not set.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(NavigationUtils.class.getResource(fxmlResourcePath));
            Parent view = loader.load();
            mainContainer.getChildren().setAll(view);
        } catch (IOException e) {
            System.err.println("Failed to navigate to FXML: " + fxmlResourcePath + ". Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Swaps view and returns the loaded controller for custom initialization.
     */
    public static <T> T navigateAndGetController(String fxmlResourcePath) {
        if (mainContainer == null) {
            System.err.println("Navigation main container is not set.");
            return null;
        }
        try {
            FXMLLoader loader = new FXMLLoader(NavigationUtils.class.getResource(fxmlResourcePath));
            Parent view = loader.load();
            mainContainer.getChildren().setAll(view);
            return loader.getController();
        } catch (IOException e) {
            System.err.println("Failed to navigate and load controller for: " + fxmlResourcePath + ". Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
