package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * 
 * @author 
 *
 */
public class BasketView {
  // Driver class for controlling scene changes.
  private static Driver main = new Driver();

  @FXML
  private Button basketCustomerButton, menuHelpButton;

  @FXML
  private Button menuCustomerButton;

  @FXML
  private Button placeOrderButton;

  @FXML
  private VBox itemVBox, quantityVBox, priceVBox;

  @FXML
  private Label totalPriceLabel, tableNumberLabel;

  private Order order;

  private OrderManager orderManager;

  private double totalPrice;

  @FXML
  private void initialize() throws SQLException {
    Connection connection = DatabaseConnector.getConnection();
    orderManager = new OrderManager(connection);
  }

  /**
   * 
   * @param order
   */
  public void setOrder(Order order) {
    this.order = order;
    displayBasketItems();
    tableNumberLabel.setText("Table Number: " + order.getTableID());
  }

  /**

   * @param event when clicked.
   * @throws IOException if no data is present.
   */
  @FXML
  void CallWaiter(ActionEvent event) throws IOException {
    menuHelpButton.setText("Waiter called!");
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

  @FXML
  private void displayBasketItems() {
    totalPrice = 0;
    if (itemVBox.getChildren().size() > 1) {
      itemVBox.getChildren().remove(1, itemVBox.getChildren().size());
      quantityVBox.getChildren().remove(1, quantityVBox.getChildren().size());
      priceVBox.getChildren().remove(1, priceVBox.getChildren().size());
    }

    for (MenuItem item : order.getMenuitems()) {
      int quantity = item.getQuantity();
      totalPrice += quantity * item.getPrice();

      Label itemName = new Label(item.getItemName());
      Label itemPrice = new Label("£" + String.format("%.2f", item.getPrice() * quantity));
      Label itemQuantity = new Label(String.valueOf(item.getQuantity()));
      Button addItem = new Button("+");
      Button removeItem = new Button("-");

      addItem.setOnAction(event -> addItem(item));
      removeItem.setOnAction(event -> {
        try {
          removeItem(item);
        } catch (IOException e) {
        }
      });

      itemName.getStyleClass().add("basketSmallText");
      itemPrice.getStyleClass().add("basketSmallText");
      itemQuantity.getStyleClass().add("quantityText");
      addItem.getStyleClass().add("basketButton");
      removeItem.getStyleClass().add("basketButton");

      HBox quantityHBox = new HBox(addItem, itemQuantity, removeItem);

      itemVBox.getChildren().add(itemName);
      quantityVBox.getChildren().add(quantityHBox);
      priceVBox.getChildren().add(itemPrice);
    }
    totalPriceLabel.setText("Total: £" + String.format("%.2f", totalPrice));
  }

  private void addItem(MenuItem item) {
    item.incrementQuantity();
    displayBasketItems();
  }

  private void removeItem(MenuItem item) throws IOException {
    if (item.getQuantity() > 1) {
      item.decrementQuantity();
    } else {
      order.removeItem(item);
    }
    if (order.getMenuitems().isEmpty()) {
      switchToOrderView();
    }
    displayBasketItems();
  }

  /**
   * 
   */
  public void showConfirmationDialog() {
    Alert alert = new Alert(AlertType.CONFIRMATION);
    alert.setTitle("Confirm Order");
    alert.setHeaderText(null); // You can set a header text here
    alert.setContentText("Are you sure you want to place the order?");

    alert.getDialogPane().getStylesheets().add(getClass().getResource("app.css").toExternalForm());
    alert.getDialogPane().getStyleClass().add("custom-alert");

    alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

    // Show the dialog and wait for a response
    alert.showAndWait().ifPresent(response -> {
      if (response == ButtonType.YES) {
        orderManager.insertOrder(order);
        try {
          switchToOrderConfirmationView();
        } catch (IOException e) {
        }
      } else {
        // Nothing happens, pop up disappears
      }
    });
  }

  /**
   * 
   * @throws IOException
   */
  public void switchToOrderConfirmationView() throws IOException {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("orderConfirmedView.fxml"));
    Parent root = loader.load();

    OrderConfirmed orderConfirmedController = loader.getController();
    orderConfirmedController.setOrder(order, totalPrice);

    Scene orderConfirmedScene = new Scene(root);
    Stage stage = (Stage) basketCustomerButton.getScene().getWindow();

    stage.setWidth(stage.getWidth());
    stage.setHeight(stage.getHeight());

    stage.setScene(orderConfirmedScene);
    stage.show();
  }

  /**
   * 
   * @throws IOException
   */
  public void switchToOrderView() throws IOException {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("orderView.fxml"));
    Parent root = loader.load();

    OrderView orderController = loader.getController();
    orderController.setOrder(order);

    Scene orderScene = new Scene(root);
    Stage stage = (Stage) basketCustomerButton.getScene().getWindow();

    stage.setWidth(stage.getWidth());
    stage.setHeight(stage.getHeight());

    stage.setScene(orderScene);
    stage.show();
  }

}


