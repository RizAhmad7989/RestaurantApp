package com.example;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * 
 * @author 
 *
 */
public class OrderConfirmed {

  private static Driver main = new Driver();


  @FXML
  private Button menuCustomerbutton, menuHelpButton, payButton;

  @FXML
  private Label orderIDLabel;

  private double totalCost;

  private Order order;

  /**
   * 
   * @param order
   * @param totalCost
   */
  public void setOrder(Order order, double totalCost) {
    this.order = order;
    this.totalCost = totalCost;
    orderIDLabel.setText("Your order ID is: " + order.getOrderID());
  }

  /**
   * 
   * @param event
   * @throws IOException
   */
  public void switchToMenuView(ActionEvent event) throws IOException {
    if (order.isPaymentMade()) {
      main.changeScene("appView.fxml");
    }
  }

  @FXML
  void switchToPaymentView(ActionEvent event) throws IOException {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("paymentView.fxml"));
    Parent root = loader.load();

    // Access the controller instance of paymentView
    PaymentView paymentViewController = loader.getController();

    // Set the order and amount due in the PaymentView controller
    paymentViewController.setOrder(order);
    paymentViewController.setAmountDue(totalCost);

    // Change the scene
    Scene scene = new Scene(root);
    Stage stage = (Stage) orderIDLabel.getScene().getWindow();
    stage.setScene(scene);
    stage.show();
  }


  @FXML
  void CallWaiter(ActionEvent event) throws IOException {
    menuHelpButton.setText("Waiter called!");
  }

}
