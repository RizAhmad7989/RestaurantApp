import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.example.DatabaseConnector;
import com.example.MenuItem;
import com.example.Order;
import com.example.OrderManager;
import com.example.OrderStatus;
import com.example.ItemType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

public class OrderManagerTest {

  private static Connection connection;
  private static OrderManager orderManager;
  private static Order testOrder;

  @BeforeClass
  public static void testSetup() throws SQLException {
    // Setup the database connection and OrderManager before the test
    connection = DatabaseConnector.getConnection();
    orderManager = new OrderManager(connection);

    // Create an order for tests
    testOrder = new Order(999);
    testOrder.setPaymentMade(false);
    List<MenuItem> menuItems = new ArrayList<>();
    menuItems.add(new MenuItem("TestNachos", 5.99, null, 306, ItemType.Starter));
    menuItems.add(new MenuItem("TestBeer", 7.99, null, 43, ItemType.Drink));
    testOrder.setMenuItems(menuItems);
    orderManager.insertOrder(testOrder);

    // Add menu items into the database for testing
    try (Statement statement = connection.createStatement()) {
      // Inserting menu item 1
      String sql1 = "INSERT INTO public.menu_item (itemname, price, calories, type, allergens) VALUES ('TestNachos', 5.99, 306, 'Starter', 'gluten, nuts')";
      statement.executeUpdate(sql1);
    
      // Inserting menu item 2
      String sql2 = "INSERT INTO public.menu_item (itemname, price, calories, type, allergens) VALUES ('TestBeer', 7.99, 43, 'Drink', 'gluten, yeast')";
      statement.executeUpdate(sql2);
    
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  @AfterClass
  public static void testShutdown() throws SQLException {


    // Delete order created for tests
    if (testOrder != null) {
      String deleteOrderItemsSql = "DELETE FROM order_menu_items WHERE order_id = ?";
      String deleteSql = "DELETE FROM orders WHERE order_id = ?";
      String deleteMenuItems = "DELETE FROM menu_item WHERE itemname = ?";

      try (PreparedStatement preparedStatement = connection.prepareStatement(deleteOrderItemsSql)) {
        preparedStatement.setInt(1, testOrder.getOrderID());
        preparedStatement.executeUpdate();
      }

      try (PreparedStatement preparedStatement = connection.prepareStatement(deleteMenuItems)) {
        for (MenuItem menuItem : testOrder.getMenuitems()) {
          preparedStatement.setString(1, menuItem.getItemName());
          preparedStatement.executeUpdate();
        }
      }

      try (PreparedStatement preparedStatement = connection.prepareStatement(deleteSql)) {
        preparedStatement.setInt(1, testOrder.getOrderID());
        preparedStatement.executeUpdate();
        testOrder = null;
      }
    }
    // Close the database connection after the test
    if (connection != null && !connection.isClosed()) {
      connection.close();
    }
  }

  @Test
  public void testInsertOrder() throws Exception {
    // Create sample order
    Order order = new Order(99);
    order.setOrderID(1);

    // Insert sample order into orders table
    orderManager.insertOrder(order);

    // Get inserted order ID from database
    try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT order_id, table_id FROM orders WHERE table_id = ? ORDER BY time_placed DESC LIMIT 1")) {
      preparedStatement.setInt(1, order.getTableID());
      ResultSet resultSet = preparedStatement.executeQuery();

      if (resultSet.next()) {
        int orderId = resultSet.getInt("order_id");
        int tableId = resultSet.getInt("table_id");
        System.out.println("DB Order ID: " + orderId);
        System.out.println("Object Order ID: " + order.getOrderID());
        System.out.println("Table ID: " + tableId);

        assertEquals(orderId, order.getOrderID());
        assertEquals(tableId, order.getTableID());

        // Delete inserted order to clean up
        try (PreparedStatement deleteStatement = connection.prepareStatement("DELETE FROM orders WHERE order_id = ?" )) {
          deleteStatement.setInt(1, orderId);
          deleteStatement.executeUpdate();
          System.out.println("Order deleted!");
        }
      } else {
        throw new AssertionError("Failed to find inserted order!");
      }
    }
  }

  @Test
  public void testInsertOrderWithMenuItems() throws SQLException {
    // Create a sample order and add menu items
    Order order = new Order(100);
    order.setOrderID(1);
    List<MenuItem> menuItems = new ArrayList<>();
    menuItems.add(new MenuItem("TestBeer", 7.99, "gluten, yeast", 46, ItemType.Drink));
    menuItems.add(new MenuItem("TestNachos", 5.99, "gluten, nuts", 306, ItemType.Starter));
    order.setMenuItems(menuItems);
    // Insert order into database
    orderManager.insertOrder(order);

    // Get all orders from database
    List<Order> orders = orderManager.getAllOrders();

    // Find added order from list
    Order retrievedOrder = null;
    for (Order o : orders) {
      if (o.getTableID() == order.getTableID() && o.getOrderStatus() == order.getOrderStatus()) {
        retrievedOrder = o;
        break;
      }
    }

    assertNotNull(retrievedOrder);

    // Check that the retrieved orders items match the inserted items
    List<MenuItem> retrievedMenuItems = retrievedOrder.getMenuitems();
    assertNotNull(retrievedMenuItems);
    assertEquals(menuItems.size(), retrievedMenuItems.size());
    for (int i = 0; i < menuItems.size(); i++) {
      MenuItem expectedItem = menuItems.get(i);
      MenuItem retrievedItem = retrievedMenuItems.get(i);
      assertEquals(expectedItem.getItemName(), retrievedItem.getItemName());
      assertEquals(expectedItem.getPrice(), retrievedItem.getPrice(), 0.001);
    }
    orderManager.deleteOrder(order.getOrderID()); // Delete the test order
    // Check test order has been deleted
    assertNull(orderManager.getOrderById(order.getOrderID()));
  }

  @Test
  public void testGetOrderById() throws SQLException {
    // get the test order from the database and compare to inserted order
    Order retrievedOrder = orderManager.getOrderById(testOrder.getOrderID());
    assertEquals(testOrder.getOrderID(), retrievedOrder.getOrderID());
    assertEquals(testOrder.getTableID(), retrievedOrder.getTableID());
    assertEquals(testOrder.getTimePlaced(), retrievedOrder.getTimePlaced());
    assertEquals(testOrder.isPaymentMade(), retrievedOrder.isPaymentMade());

    List<MenuItem> retrievedMenuItems = retrievedOrder.getMenuitems();
    assertNotNull(retrievedMenuItems);

    for (int i = 0; i < retrievedMenuItems.size(); i++) {
      MenuItem expectedItem = testOrder.getMenuitems().get(i);
      MenuItem retrievedItem = retrievedMenuItems.get(i);
      assertEquals(expectedItem.getItemName(), retrievedItem.getItemName());
      assertEquals(expectedItem.getPrice(), retrievedItem.getPrice(), 0.001);
    }
  }

  @Test
  public void testUpdateOrder() throws SQLException {
    int orderId = testOrder.getOrderID();
    testOrder.setOrderStatus(OrderStatus.READY);
    testOrder.setPaymentMade(true);
    orderManager.updateOrder(testOrder);
    Order updatedOrder = orderManager.getOrderById(orderId);
    // Check the order status is updated from PLACED to READY
    assertEquals(OrderStatus.READY, updatedOrder.getOrderStatus());
    assertEquals(true, updatedOrder.isPaymentMade());
  }

}