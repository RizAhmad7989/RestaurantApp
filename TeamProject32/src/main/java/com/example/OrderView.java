package com.example;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/**
 * 
 * @author 
 *
 */
public class OrderView {
  // Driver class for controlling scene changes.
  private static Driver main = new Driver();

  @FXML
  private Button menuHelpButton;

  @FXML
  private Button basketCustomerButton;

  @FXML
  private Button menuCustomerButton;

  private Order order;

  public void setOrder(Order order) {
    this.order = order;
  }

  /**
   * 
   * @param event
   * @throws IOException
   */
  public void switchToMenuView(ActionEvent event) throws IOException {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("appView.fxml"));
    Parent root = loader.load();

    appView appController = loader.getController();
    appController.setOrder(order);

    Scene basketScene = new Scene(root);
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

    stage.setWidth(stage.getWidth());
    stage.setHeight(stage.getHeight());

    stage.setScene(basketScene);
    stage.show();
  }

  /**
   * 
   * @param event
   * @throws IOException
   */
  @FXML
  void CallWaiter(ActionEvent event) throws IOException {
    menuHelpButton.setText("Waiter called!");
  }
}

