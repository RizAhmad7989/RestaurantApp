package com.example;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/**
 * Class for the welcome page.

 * @author riz
 */
public class WelcomeView implements Initializable {

  @FXML
  private Button staffLogin;

  @FXML
  private Button viewMenu;

  @FXML
  private Pane welcomeBanner;

  @FXML
  private TextField tableTextField;

  @FXML
  private Label errorLabel;

  private int tableNum;

  // Driver class for controlling scene changes.
  private static Driver main = new Driver();
  private static ManagerView mv;

  static {
    try {
      mv = new ManagerView();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void initialize(URL url, ResourceBundle resourceBundle) {
    tableTextField.setPromptText("");
  }

  public WelcomeView() throws SQLException {}

  @FXML
  void switchToCustomerView() throws IOException {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("appView.fxml"));
    Parent root = loader.load();

    appView menuController = loader.getController();
    menuController.setTableNumber(tableNum);

    Scene basketScene = new Scene(root);
    Stage stage = (Stage) errorLabel.getScene().getWindow();

    stage.setWidth(stage.getWidth());
    stage.setHeight(stage.getHeight());

    stage.setScene(basketScene);
    stage.show();
  }

  @FXML
  void switchToLogin(ActionEvent event) throws IOException {
    main.changeScene("login.fxml");
  }

  /** Ensures a valid table number is entered. Does not allow user to continue otherwise.
   * 
   */
  public void verifyTableNum() {
    try {
      tableNum = Integer.valueOf(tableTextField.getText());
      if (tableNum < 0 || tableNum > mv.getTotalTables()) {
        errorLabel.setText("Please enter a valid table number.");
      } else {
        switchToCustomerView();
      }
    } catch (Exception e) {
      errorLabel.setText("Please enter a valid table number.");
    }
  }
}
