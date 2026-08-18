package com.example;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.Menu;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.Menu;

public class Order {
  /**
   * Class representing an individual order.
   *
   * @param orderID is the identifier for one particular order.
   * @param tableID is the identifier of the table which created the order. One table can have many
   *        orders.
   * @param timePlaced is the time an order is placed.
   * @param status is the enum representing the current status of an order e.g. placed, prepared.
   * @param OrderCount tracks the number of orders placed
   */

  private int orderID;
  private int tableID;
  private LocalTime timePlaced;
  private OrderStatus status;
  private ArrayList<MenuItem> menuItems;
  private boolean paymentMade;

  /**
   * Constructor for Order objects.
   *
   * @Author Eleanor Wood
   * @param tableID takes a table number from a Waiter.
   */
  public Order(int tableID) {
    this.tableID = tableID;
    this.timePlaced = LocalTime.now();
    this.status = OrderStatus.PLACED;
    this.menuItems = new ArrayList<>();
  }

  // return the order ID of a specific order.
  public int getOrderID() {
    return orderID;
  }

  public void setTableID(int tableID) {
    this.tableID = tableID;
  }

  public void setOrderID(int orderId) {
    this.orderID = orderId;
  }

  // return the tableID associated with an order.
  public int getTableID() {
    return tableID;
  }

  /**
   * Formats the time an order is placed as a string hour and minutes. Does not override the
   * timePlaced variable itself.
   *
   * @return string representation of the time placed.
   */
  public String getTimePlaced() {
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    return timePlaced.format(timeFormatter);
  }

  // Set the time that the order was placed
  public void setTimePlaced(LocalTime timePlaced) {
    this.timePlaced = timePlaced;
  }

  // Added method to store time in database
  public LocalTime getLocalTime() {
    return timePlaced;
  }

  // return the current status of an order.
  public OrderStatus getOrderStatus() {
    return status;
  }

  // Set the status of the order
  public void setOrderStatus(OrderStatus status) {
    this.status = status;
  }

  // return the array list containing the items on an order.
  public ArrayList<MenuItem> getMenuitems() {
    return this.menuItems;
  }

  // Set the items of the order
  public void setMenuItems(List<MenuItem> menuItems) {
    this.menuItems.clear();
    this.menuItems.addAll(menuItems);
  }

  public boolean isPaymentMade() {
    return this.paymentMade;
  }

  public void setPaymentMade(boolean paymentMade) {
    this.paymentMade = paymentMade;
  }

  /**
   * Adds an item to the array of order items.
   *
   * @param item the item to be added to the array.
   */
  public void addItem(MenuItem item) {
    this.menuItems.add(item);
  }

  /**
   * Removes an item from the order if it is on there.
   *
   * @param item the item to remove from the order.
   */
  public void removeItem(MenuItem item) {
    if (this.menuItems.contains(item)) {
      this.menuItems.remove(item);
    } else {
      System.out.println("This item is not on the order.");
    }
  }

  /**
   * Returns a string representing an order.
   *
   * @return a string representation of an order object.
   */
  public String toString() {
    return "OrderID: " + String.valueOf(this.orderID) + " Table: " + String.valueOf(this.tableID)
        + " Time Placed: " + String.valueOf(this.getTimePlaced());
  }

}
