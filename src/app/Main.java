package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import utils.NavigationUtils;

/**
 * Main application entry class for the JavaFX Zomato Clone app.
 */
public class Main extends Application {
    private static StackPane rootContainer;

    public static StackPane getRootContainer() {
        return rootContainer;
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            // Set up a simple root StackPane shell
            rootContainer = new StackPane();
            rootContainer.setId("mainContentArea");
            
            // Set up Navigation utility to target this root shell
            NavigationUtils.setMainContainer(rootContainer);
            
            primaryStage.setTitle("Zomato Clone - Food Delivery System");
            Scene scene = new Scene(rootContainer, 1050, 700);
            
            // Load application styling
            String cssPath = getClass().getResource("/resources/css/style.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
            
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();
            
            // Navigate to the splash screen
            NavigationUtils.navigateTo("/resources/fxml/splash.fxml");
        } catch (Exception e) {
            System.err.println("Critical failure launching JavaFX app: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
