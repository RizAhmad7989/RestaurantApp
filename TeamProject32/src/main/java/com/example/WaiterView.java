package com.example;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;


/**
 * 
 * @author 
 *
 */
public class WaiterView implements NotificationListener {

  private Order selectedOrder;

  @FXML
  private Button confirmOrderButton;

  @FXML
  private Button placedButton, preparingButton, readyButton, deliveredButton, cancelledButton;

  @FXML
  private VBox placedOrdersVBox, preparingOrdersVBox, readyOrdersVBox, deliveredOrdersVBox,
      cancelledOrdersVBox;

  @FXML
  private HBox selectedTop;
  @FXML
  private VBox selectedBottom;

  @FXML
  private Label errorLabel;

  // Driver class for controlling scene changes.
  private static Driver main = new Driver();

  private final OrderManager orderManager;

  private List<Order> allOrders;

  public void initialize() throws SQLException {
    allOrders = orderManager.getAllOrders();
    NotificationCentre.registerListener(this);
  }

  /**
   * 
   * @throws SQLException
   */
  public void resetOrders() throws SQLException {
    placedOrdersVBox.getChildren().clear();
    preparingOrdersVBox.getChildren().clear();
    readyOrdersVBox.getChildren().clear();
    deliveredOrdersVBox.getChildren().clear();
    cancelledOrdersVBox.getChildren().clear();
    placedButton.setText("+");
    preparingButton.setText("+");
    readyButton.setText("+");
    deliveredButton.setText("+");
    cancelledButton.setText("+");
    allOrders = orderManager.getAllOrders();
    NotificationCentre.registerListener(this);
  }

  public WaiterView() throws SQLException {
    Connection conn = DatabaseConnector.getConnection();
    orderManager = new OrderManager(conn);
  }

  @FXML
  private void addOrderItems(ActionEvent orderEvent, List<Order> orders, VBox container) {
    Button sourceButton = (Button) orderEvent.getSource();

    if ("+".equals(sourceButton.getText()) && !orders.isEmpty()) {
      // Before adding new items, clear any existing items to avoid duplication
      container.getChildren().clear();

      // Iterate over each item in the list
      for (Order order : orders) {
        // Create individual labels for each piece of data.
        Label orderIDLabel = new Label("Order ID: " + String.valueOf(order.getOrderID()));
        Label tableIDLabel = new Label("Table Number: " + order.getTableID());
        Label timePlacedLabel = new Label("Time placed: " + order.getTimePlaced());
        Label menuItemsLabel = new Label("Items on Order: " + extractMenuItems(order));
        Label paymentLabel = new Label("Payment Made: " + order.isPaymentMade());
        orderIDLabel.getStyleClass().add("orderID");
        tableIDLabel.getStyleClass().add("orderBasic");
        timePlacedLabel.getStyleClass().add("orderBasic");
        menuItemsLabel.getStyleClass().add("orderLong");
        paymentLabel.getStyleClass().add("orderPayment");

        // Create a VBox for grouping the name, price, and calories horizontally
        HBox topHBox = new HBox(orderIDLabel, tableIDLabel, timePlacedLabel);
        topHBox.getStyleClass().add("orderBoxTop");

        // The description goes below the name, price, and calories, so it's in its own VBox
        VBox bottomVBox = new VBox(menuItemsLabel, paymentLabel);
        bottomVBox.getStyleClass().add("orderBoxBottom");

        // Combine the top and bottom parts into a single VBox for each menu item
        VBox itemVBox = new VBox(topHBox, bottomVBox);
        itemVBox.getStyleClass().add("menuItemBox");

        HBox containerHBox = new HBox(itemVBox);
        containerHBox.getStyleClass().add("orderVBox");

        containerHBox.setOnMouseClicked(event -> {
          clickOrder(order, topHBox, bottomVBox);
        });

        // Add the constructed VBox to the container.
        container.getChildren().add(containerHBox);
      }

      sourceButton.setText("-"); // Change button text to indicate items are shown
    } else {
      container.getChildren().clear(); // Clear the container of all items
      sourceButton.setText("+"); // Reset button text to indicate items can be added again
    }
  }


  @FXML
  private Label orderReadyLabel;
  @FXML
  private Label orderPlacedLabel;
  @FXML
  private Label orderDeliveredLabel;

  /** Handles the event when an order is marked as ready.

   * @Author Oliver Cuff 
   * 
   * @param order The order that is ready.
   */
  @Override
  public void onOrderReady(Order order) {
    if (orderReadyLabel != null) {
      javafx.application.Platform
          .runLater(() -> orderReadyLabel.setText("Order " + order.getOrderID() + " is ready"));
    }
  }

  /** Handles the event when an order is placed.

   * @param order The order that has been placed.
   */
  @Override
  public void onOrderPlaced(Order order) {
    if (orderPlacedLabel != null) {
      javafx.application.Platform.runLater(
          () -> orderPlacedLabel.setText("Order " + order.getOrderID() + " has been placed"));
    }
  }

  /**
   * Handles the event when an order is delivered.

   * @param order The order that has been delivered.
   */
  @Override
  public void onOrderDelivered(Order order) {
    if (orderDeliveredLabel != null) {
      javafx.application.Platform.runLater(
          () -> orderDeliveredLabel.setText("Order " + order.getOrderID() + " has been delivered"));
    }
  }

  /**
   * Unregisters the WaiterView from the NotificationCentre, stopping it from receiving
   * notifications.
   */
  public void unregisterNotificationListener() {
    NotificationCentre.unregisterListener(this);
  }


  @FXML
  private void addPlaced(ActionEvent event) {
    List<Order> placed = filterByType(OrderStatus.PLACED);
    addOrderItems(event, placed, placedOrdersVBox);

  }

  @FXML
  private void addPreparing(ActionEvent event) {
    List<Order> placed = filterByType(OrderStatus.PREPARING);
    addOrderItems(event, placed, preparingOrdersVBox);
  }

  @FXML
  private void addReady(ActionEvent event) {
    List<Order> placed = filterByType(OrderStatus.READY);
    addOrderItems(event, placed, readyOrdersVBox);
  }

  @FXML
  private void addDelivered(ActionEvent event) {
    List<Order> placed = filterByType(OrderStatus.DELIVERED);
    addOrderItems(event, placed, deliveredOrdersVBox);
  }

  @FXML
  private void addCancelled(ActionEvent event) {
    List<Order> placed = filterByType(OrderStatus.CANCELLED);
    addOrderItems(event, placed, cancelledOrdersVBox);
  }

  private List<Order> filterByType(OrderStatus status) {
    return allOrders.stream().filter(order -> order.getOrderStatus().equals(status))
        .collect(Collectors.toList());
  }

  private String extractMenuItems(Order order) {
    ArrayList<MenuItem> items = order.getMenuitems();
    return items.stream().map(MenuItem::getItemName).collect(Collectors.joining(", "));
  }

  private void clickOrder(Order order, HBox top, VBox bottom) {
    selectedOrder = order;

    if (selectedTop != null && selectedBottom != null) {
      selectedTop.setStyle("-fx-background-color: #F5F5F5;");
      selectedBottom.setStyle("-fx-background-color: #F5F5F5;");
    }

    // Change the current VBox colors and update references
    top.setStyle("-fx-background-color: #CCDDFF;");
    bottom.setStyle("-fx-background-color: #CCDDFF;");
    selectedTop = top;
    selectedBottom = bottom;
  }

  /**

   * @param event
   * @throws SQLException
   */
  public void confirmOrder(ActionEvent event) throws SQLException {
    if (selectedOrder != null && selectedOrder.getOrderStatus() == OrderStatus.PLACED) {
      selectedOrder.setOrderStatus(OrderStatus.PREPARING);
      orderManager.updateOrder(selectedOrder);
      selectedOrder = null;
      selectedTop = null;
      selectedBottom = null;
      errorLabel.setText("Order Preparing!");
      errorLabel.setStyle("-fx-text-fill: white;");
      resetOrders();
    } else {
      errorLabel.setText("Action not available.");
      errorLabel.setStyle("-fx-text-fill: #9a2727;");
    }
  }

  /**

   * @param event
   * @throws SQLException
   */
  public void deliverOrder(ActionEvent event) throws SQLException {
    if (selectedOrder != null && selectedOrder.getOrderStatus() == OrderStatus.READY) {
      selectedOrder.setOrderStatus(OrderStatus.DELIVERED);
      orderManager.updateOrder(selectedOrder);
      selectedOrder = null;
      selectedTop = null;
      selectedBottom = null;
      errorLabel.setText("Order Set to Delivered!");
      errorLabel.setStyle("-fx-text-fill: white;");
      resetOrders();
    } else {
      errorLabel.setText("Action not available.");
      errorLabel.setStyle("-fx-text-fill: #9a2727;");
    }
  }

  /**

   * @param event
   * @throws SQLException
   */
  public void cancelOrder(ActionEvent event) throws SQLException {
    if (selectedOrder != null && selectedOrder.getOrderStatus() != OrderStatus.CANCELLED) {
      selectedOrder.setOrderStatus(OrderStatus.CANCELLED);
      orderManager.updateOrder(selectedOrder);
      selectedOrder = null;
      selectedTop = null;
      selectedBottom = null;
      errorLabel.setText("Order Cancelled!");
      errorLabel.setStyle("-fx-text-fill: white;");
      resetOrders();
    } else {
      errorLabel.setText("Action not available.");
      errorLabel.setStyle("-fx-text-fill: #9a2727;");
    }
  }

  /**
   * Deletes an order from the database and calls to reset the orders.

   * @param event
   * @throws SQLException
   */
  public void deleteOrder(ActionEvent event) throws SQLException {
    if (selectedOrder != null) {
      int orderID = selectedOrder.getOrderID();
      orderManager.deleteOrder(orderID);
      selectedOrder = null;
      selectedTop = null;
      selectedBottom = null;
      errorLabel.setText("Order Deleted!");
      errorLabel.setStyle("-fx-text-fill: white;");
      resetOrders();
    }
  }

  public void switchToLogin(ActionEvent event) throws IOException {
    main.changeScene("login.fxml");
  }

}
