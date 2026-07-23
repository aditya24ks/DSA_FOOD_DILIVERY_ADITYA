package controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.Initializable;
import javafx.util.Duration;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the initial animated Splash Screen.
 */
public class SplashController implements Initializable {

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Pause for 2.5 seconds, then transition to login panel
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(2.5), event -> {
            NavigationUtils.navigateTo("/resources/fxml/login.fxml");
        }));
        timeline.setCycleCount(1);
        timeline.play();
    }
}
