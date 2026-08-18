package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for order handling the database interactions.
 */
public class OrderManager {
  private final Connection connection;

  /**
   * Construct an OrderManager object with the database connection.
   *
   * @param connection Connection to the database
   */
  public OrderManager(Connection connection) {
    this.connection = connection;
  }

  /**
   * Inserts an order into the database, sets object orderID to the one from DB. Set payment_made
   * boolean to false initially.
   *
   * @param order The order to insert
   */
  public void insertOrder(Order order) {
    String sql =
        "INSERT INTO orders (table_id, time_placed, status, payment_made) VALUES (?, ?, ?, ?)";

    try (PreparedStatement preparedStatement =
        connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      preparedStatement.setInt(1, order.getTableID());
      preparedStatement.setObject(2, order.getLocalTime());
      preparedStatement.setString(3, order.getOrderStatus().toString());
      preparedStatement.setBoolean(4, false);
      preparedStatement.executeUpdate();

      // Set the order object's id to the one created by the database
      try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
        if (generatedKeys.next()) {
          order.setOrderID(generatedKeys.getInt(1));
        } else {
          throw new SQLException("Failed to get the order ID!");
        }
      }

      insertMenuItems(order);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Gets a list of all orders from the database.
   *
   * @return List of orders stored in database
   * @throws SQLException if an error occurs with SQL connection or statement
   */
  public List<Order> getAllOrders() throws SQLException {
    List<Order> orders = new ArrayList<>();
    String selectSql = "SELECT * FROM orders";
    try (PreparedStatement preparedStatement = connection.prepareStatement(selectSql);
        ResultSet resultSet = preparedStatement.executeQuery()) {
      while (resultSet.next()) {
        int orderId = resultSet.getInt("order_id");
        int tableId = resultSet.getInt("table_id");
        LocalTime timePlaced = resultSet.getObject("time_placed", LocalTime.class);
        OrderStatus orderStatus = OrderStatus.valueOf(resultSet.getString("status"));
        boolean paymentMade = resultSet.getBoolean("payment_made");

        Order order = new Order(tableId);
        order.setOrderID(orderId);
        order.setTimePlaced(timePlaced);
        order.setOrderStatus(orderStatus);
        order.setPaymentMade(paymentMade);

        List<MenuItem> menuItems = getMenuItemsForOrder(orderId);
        order.setMenuItems(menuItems);
        orders.add(order);
      }
    }
    return orders;
  }

  /**
   * Gets a single order from the database by its ID.
   *
   * @param orderId ID of the order to find
   * @return Order the order with corresponding ID which is found in the database
   */
  public Order getOrderById(int orderId) {
    Order order = null;
    String sql = "SELECT * FROM orders WHERE order_id = ?";
    try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      preparedStatement.setInt(1, orderId);

      try (ResultSet resultSet = preparedStatement.executeQuery()) {
        if (resultSet.next()) {
          int tableId = resultSet.getInt("table_id");
          LocalTime timePlaced = resultSet.getObject("time_placed", LocalTime.class);
          OrderStatus orderStatus = OrderStatus.valueOf(resultSet.getString("status"));
          boolean paymentMade = resultSet.getBoolean("payment_made");

          order = new Order(tableId);
          order.setOrderID(orderId);
          order.setTimePlaced(timePlaced);
          order.setOrderStatus(orderStatus);
          order.setPaymentMade(paymentMade);

          List<MenuItem> menuItems = getMenuItemsForOrder(orderId);
          order.setMenuItems(menuItems);
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return order; // return null if order with given id not found
  }

  /**
   * Deletes an order from database with given ID.
   *
   * @param orderId the ID of the order to be removed
   * @throws SQLException if an error occurs with SQL connection or statement
   * @Author Eleanor Wood - modified
   */
  public void deleteOrder(int orderId) throws SQLException {
    Statement statement = null;
    Connection connection = null;
    try {
      connection = DatabaseConnector.getConnection();
      statement = connection.createStatement();
      statement.execute("DELETE FROM order_menu_items WHERE order_id =" + orderId);
      statement = connection.createStatement();
      statement.execute("DELETE FROM orders WHERE order_id =" + orderId);
      System.out.println("Order deleted " + orderId);
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      statement.close();
      connection.close();
    }
  }

  /**
   * Updates an existing order in the database.
   *
   * @param order the updated order object to be put into database
   * @throws SQLException if an error occurs with SQL connection or statement
   */
  public void updateOrder(Order order) throws SQLException {
    String updateSql =
        "UPDATE orders SET table_id = ?, time_placed = ?, status = ?, payment_made = ? WHERE order_id = ?";

    try (PreparedStatement preparedStatement = connection.prepareStatement(updateSql)) {
      preparedStatement.setInt(1, order.getTableID());
      preparedStatement.setObject(2, order.getLocalTime());
      preparedStatement.setString(3, order.getOrderStatus().toString());
      preparedStatement.setBoolean(4, order.isPaymentMade());
      preparedStatement.setInt(5, order.getOrderID());

      preparedStatement.executeUpdate();


      // Emit notifications based on the order status
      switch (order.getOrderStatus()) {
        case PLACED:
          NotificationCentre.notifyOrderPlaced(order);
          break;
        case READY:
          NotificationCentre.notifyOrderReady(order);
          break;
        case DELIVERED:
          NotificationCentre.notifyOrderDelivered(order);
          break;
        default:
          // Handle other statuses or do nothing
          break;
      }
    }
  }

  /**
   * Helper method to add MenuItems to the order before they can be inserted.
   *
   * @param order The order which items will be added to
   * @throws SQLException if an error occurs with SQL connection or statement
   */
  private void insertMenuItems(Order order) throws SQLException {
    String sql = "INSERT INTO order_menu_items (order_id, menu_item_rowid) VALUES (?, ?)";
    try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      for (MenuItem menuItem : order.getMenuitems()) {
        preparedStatement.setInt(1, order.getOrderID());
        preparedStatement.setLong(2, getMenuItemIdByName(menuItem.getItemName()));
        preparedStatement.executeUpdate();
      }
    }
  }

  /**
   * Helper method to get the list of menu items for an order.
   *
   * @param orderId the ID of the order the items are to be retrieved from
   * @return List of menu items that are for the order
   * @throws SQLException if an error occurs with SQL connection or statement
   */
  private List<MenuItem> getMenuItemsForOrder(int orderId) throws SQLException {
    List<MenuItem> menuItems = new ArrayList<>();
    String selectSql = "SELECT menu_item_rowid FROM order_menu_items WHERE order_id = ?";
    try (PreparedStatement preparedStatement = connection.prepareStatement(selectSql)) {
      preparedStatement.setInt(1, orderId);
      try (ResultSet resultSet = preparedStatement.executeQuery()) {
        while (resultSet.next()) {
          long menuItemId = resultSet.getLong("menu_item_rowid");
          MenuItem menuItem = getMenuItemById(menuItemId);
          if (menuItem != null) {
            menuItems.add(menuItem);
          }
        }
      }
    }
    return menuItems;
  }

  /**
   * Helper method to get the id of a menu item given its name.
   *
   * @param itemName name of the menu item
   * @return long the id of the menu item
   * @throws SQLException if an error occurs with SQL connection or statement
   */
  private long getMenuItemIdByName(String itemName) throws SQLException {
    String sql = "SELECT rowid FROM menu_item WHERE itemname = ?";
    try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      preparedStatement.setString(1, itemName);
      try (ResultSet resultSet = preparedStatement.executeQuery()) {
        if (resultSet.next()) {
          return resultSet.getLong("rowid");
        }
      }
    }
    return -1; // If no MenuItem is found with the given name return -1
  }

  /**
   * Helper method to get the menu item with given id.
   *
   * @param menuItemId id of the menu item
   * @return MenuItem the item with given id to return
   * @throws SQLException if an error occurs with SQL connection or statement
   */
  private MenuItem getMenuItemById(long menuItemId) throws SQLException {
    String sql = "SELECT * FROM menu_item WHERE rowid = ?";
    try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      preparedStatement.setLong(1, menuItemId);
      try (ResultSet resultSet = preparedStatement.executeQuery()) {
        if (resultSet.next()) {
          String itemName = resultSet.getString("itemname");
          double price = resultSet.getDouble("price");
          String typeStr = resultSet.getString("type");
          ItemType type = ItemType.valueOf(typeStr); // Convert to uppercase for enum
          int calories = resultSet.getInt("calories");
          String allergensStr = resultSet.getString("allergens");
          String ingredients = resultSet.getString("ingredients");

          return new MenuItem(itemName, price, allergensStr, calories, type, ingredients);
        }
      }
    }
    return null; // If no MenuItem is found
  }
}
