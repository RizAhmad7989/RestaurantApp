import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import com.example.ItemType;
import com.example.MenuItem;
import com.example.Order;
import com.example.OrderStatus;

public class OrderTest {
  // formatter that returns LocalTime variables as a string representation with
  // the hour and minutes.
  public DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

  /**
   * @Author Eleanor Wood
   *         Test the constructor of the Order Class and the getter methods.
   *         Tests pass if the correct values are returned by the getter methods.
   *         All tests passed
   */
  @Test
  public void ConstructorAndGettersTest() {
    Order o1 = new Order(5);

    System.out.println(o1.toString());
    Assert.assertEquals(o1.getOrderStatus(), OrderStatus.PLACED);
    Assert.assertEquals(o1.getOrderID(), 0);
    Assert.assertEquals(o1.getTableID(), 5);
    Assert.assertEquals(o1.getTimePlaced(), LocalTime.now().format(timeFormatter));
  }

  /**
   * Tests that the toString() method returns an accurate string representation of
   * order objects.
   */
  @Test
  public void toStringTest() {
    Order o1 = new Order(10);
    o1.setOrderID(3);
    Assert.assertEquals(o1.toString(),
        "OrderID: 3 Table: 10 Time Placed: " + LocalTime.now().format(timeFormatter));
  }

  /**
   * Tests the arraylist holding the menu items on an order.
   * Tests pass if the addItem, removeItem functions work as expected.
   */
  @Test
  public void menuItemTest() {
    MenuItem pizza = new MenuItem("Pizza", 10.99, null, 800, ItemType.Main);
    MenuItem coke = new MenuItem("Coca-Cola", 2.99, null, 150, ItemType.Main);
    MenuItem burger = new MenuItem("Burger", 8.99, null, 600, ItemType.Main);

    Order order = new Order(101);

    order.addItem(pizza);
    order.addItem(coke);
    order.addItem(burger);

    List<MenuItem> orderedItems = order.getMenuitems();

    assertEquals(3, orderedItems.size());
    assertEquals(pizza, orderedItems.get(0));
    assertEquals(coke, orderedItems.get(1));
    assertEquals(burger, orderedItems.get(2));

    assertEquals(3, order.getMenuitems().size());

    order.removeItem(pizza);

    assertEquals(2, order.getMenuitems().size());
    assertEquals(coke, order.getMenuitems().get(0));
    assertEquals(burger, order.getMenuitems().get(1));
  }

  @Test
  public void testSetters() {
    Order order = new Order(102);
    List<MenuItem> menuItems = new ArrayList<>();
    menuItems.add(new MenuItem("Pizza", 10.99, null, 800, ItemType.Main));
    menuItems.add(new MenuItem("Burger", 8.99, null, 600, ItemType.Main));
    LocalTime timePlaced = LocalTime.now();

    order.setOrderID(1);
    order.setOrderStatus(OrderStatus.PREPARING);
    order.setTimePlaced(timePlaced);
    order.setMenuItems(menuItems);
    
    assertEquals(1, order.getOrderID());
    assertEquals(OrderStatus.PREPARING, order.getOrderStatus());
    assertNotNull(order.getMenuitems());
    assertEquals(timePlaced, order.getLocalTime());
    assertEquals(2, order.getMenuitems().size());
  }

  @Test
  public void testPaymentMadeGetterSetter() {
    Order order = new Order(103);

    order.setPaymentMade(false);
    assertFalse(order.isPaymentMade());

    order.setPaymentMade(true);
    assertTrue(order.isPaymentMade());
  }

  @Test
  public void testCalculateTotalCost() {
    Order order = new Order(104);
    List<MenuItem> menuItems = new ArrayList<>();
    menuItems.add(new MenuItem("TestBeer", 7.99, "gluten, yeast", 46, ItemType.Drink));
    menuItems.add(new MenuItem("TestNachos", 5.99, "gluten, nuts", 306, ItemType.Starter));
    order.setMenuItems(menuItems);

    assertEquals(13.98, order.calculateTotalCost());
  }
}
