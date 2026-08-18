package com.example;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * 
 * 
 */
public class KitchenView {
  // Driver class for controlling scene changes.
  private static Driver main = new Driver();

  @FXML
  private VBox orderVBox, selectedVBox;

  @FXML
  private Label errorLabel;

  private OrderManager orderManager;

  private Order selectedOrder;

  private List<Order> orders;

  /**
   * Initialises the kitchen view by loading orders from the database and displaying them.
   * 
   * @throws SQLException if there is an error accessing the database
   */
  public void initialize() throws SQLException {
    Connection connection = DatabaseConnector.getConnection();
    orderManager = new OrderManager(connection);
    orders = orderManager.getAllOrders();
    loadTickets();
  }

  /**
   * Refreshes the order list by reloading orders from the database and updating the display.
   * 
   * @param event The event that triggered the method call.
   * @throws SQLException if there is an error accessing the database
   */
  public void refresh(ActionEvent event) throws SQLException {
    Connection connection = DatabaseConnector.getConnection();
    orderManager = new OrderManager(connection);
    orders = orderManager.getAllOrders();
    loadTickets();
  }

  /**
   * Loads orders into the kitchen view, arranging them by their enum and if their empty or not.
   * 
   * @author Jake + Harbvir
   */
  public void loadTickets() {
    orderVBox.getChildren().clear(); // Clear existing tickets before loading new ones
    HBox currentHBox = null;
    int ticketCount = 0;

    Collections.sort(orders, new Comparator<Order>() {
      @Override
      public int compare(Order o1, Order o2) {
        return o1.getOrderStatus().compareTo(o2.getOrderStatus());
      }
    });
    for (Order order : orders) {
      // Skip cancelled orders and orders with no items
      if (order.getOrderStatus() == OrderStatus.CANCELLED || order.getMenuitems().isEmpty()
          || order.getOrderStatus() == OrderStatus.DELIVERED) {
        continue;
      }
      if (ticketCount % 6 == 0) {
        currentHBox = new HBox(21);
        currentHBox.getStyleClass().add("ticketHBox");
        orderVBox.getChildren().add(currentHBox);
      }
      VBox ticket = createTicket(order);
      ticket.setOnMouseClicked(event -> clickOrder(order, ticket));
      currentHBox.getChildren().add(ticket);
      ticketCount++;
    }
  }

  /**
   * Handles when an order is clicked, updates it and highlights it on the ui.
   * 
   * @param order select the order to click
   * @param ticket representation of the order
   */
  private void clickOrder(Order order, VBox ticket) {
    selectedOrder = order;
    VBox topTicket = (VBox) ticket.getChildren().get(0);
    if (selectedVBox != null) {
      selectedVBox.setStyle("-fx-background-color: #F5F5F5;");
    }
    ticket.setStyle("-fx-background-color: #CCDDFF;");
    selectedVBox = ticket;
  }

  /**
   * Creates the order on the Gui.
   * 
   * @author Jake + Harbvir
   * @param order the order to create an order for
   * @return Vbox for the order
   */
  private VBox createTicket(Order order) {
    VBox ticket = new VBox();
    ticket.getStyleClass().add("ticket");

    VBox topTicket = new VBox();
    topTicket.getStyleClass().add("ticketTop");

    ArrayList<MenuItem> items = order.getMenuitems();

    Label orderIDLabel = new Label("Order ID: " + String.valueOf(order.getOrderID()));
    Label tableIDLabel = new Label("Table Number: " + order.getTableID());
    Label timePlacedLabel = new Label("Time placed: " + order.getTimePlaced());
    Label statusLabel = new Label("Status: " + order.getOrderStatus());
    Separator s = new Separator();

    orderIDLabel.getStyleClass().add("ticketOrderID");
    tableIDLabel.getStyleClass().add("ticketTableID");
    timePlacedLabel.getStyleClass().add("ticketTimePlaced");
    statusLabel.getStyleClass().add("ticketStatus");

    // Create a map to store item names and their quantities
    Map<String, Integer> itemQuantityMap = new HashMap<>();
    for (MenuItem item : items) {
      String itemName = item.getItemName();
      itemQuantityMap.put(itemName, itemQuantityMap.getOrDefault(itemName, 0) + 1);
    }

    // Iterate through the map and create labels for each item with its quantity
    for (Map.Entry<String, Integer> entry : itemQuantityMap.entrySet()) {
      String itemName = entry.getKey();
      int quantity = entry.getValue();
      Label itemLabel = new Label(itemName + " x" + quantity);
      itemLabel.getStyleClass().add("itemsText");
      topTicket.getChildren().add(itemLabel);
    }

    ticket.getChildren().addAll(topTicket, s, orderIDLabel, tableIDLabel, timePlacedLabel,
        statusLabel);
    return ticket;
  }

  /**
   * Marks the order as ready.
   * 
   * @author Jake
   * @param event The event that triggered the method call.
   * @throws SQLException if there is an error accessing the database
   */
  public void confirmReady(ActionEvent event) throws SQLException {
    if (selectedOrder != null && selectedOrder.getOrderStatus() == OrderStatus.PREPARING) {
      selectedOrder.setOrderStatus(OrderStatus.READY);
      orderManager.updateOrder(selectedOrder);
      selectedOrder = null;
      selectedVBox = null;
      errorLabel.setText("Waiter Notified!");
      errorLabel.setStyle("-fx-text-fill: white;");
      loadTickets();
    } else {
      errorLabel.setText("Action not available.");
      errorLabel.setStyle("-fx-text-fill: #9a2727;");
    }
  }

  /**
   * Marks order as preparing.
   * 
   * @author Harbvir
   * @param event The event that triggered the method call.
   * @throws SQLException if there is an error accessing the database
   */
  public void confirmPreparing(ActionEvent event) throws SQLException {
    if (selectedOrder != null && selectedOrder.getOrderStatus() == OrderStatus.PLACED) {
      selectedOrder.setOrderStatus(OrderStatus.PREPARING);
      orderManager.updateOrder(selectedOrder);
      selectedOrder = null;
      selectedVBox = null;
      errorLabel.setText("Waiter Notified!");
      errorLabel.setStyle("-fx-text-fill: white;");
      loadTickets();
    } else {
      errorLabel.setText("Action not available.");
      errorLabel.setStyle("-fx-text-fill: #9a2727;");
    }
  }

  /**
   * Switches to waiterView.
   * 
   * @param event when clicked
   * @throws IOException if there is an error loading
   */
  @FXML
  void switchToWaiterView(ActionEvent event) throws IOException {
    main.changeScene("waiterView.fxml");
  }

  /**
   * Switches to loginView.

   * @param event when clicked
   * @throws IOException if there is an error loading
   */
  public void switchToLogin(ActionEvent event) throws IOException {
    main.changeScene("login.fxml");
  }
}
