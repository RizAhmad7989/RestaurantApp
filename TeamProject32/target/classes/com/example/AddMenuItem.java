package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * This class provides methods for adding and removing menu items from a database.
 * It supports operations such as adding a new menu item, removing an existing menu item,
 * and creating a menu item object. It uses {@link DatabaseConnector} for database connections.
 *
 * @author Sam
 */
public class AddMenuItem {

  private static DatabaseConnector dbConnector;

  /**
   * Constructs a new AddMenuItem instance and initializes the database connector.
   */
  public AddMenuItem() {
    dbConnector = new DatabaseConnector();
  }

  /**
   * Adds a new menu item to the database.
   *
   * @param newItem the new item to be added
   * @return {@code true} if the item was successfully added; {@code false} otherwise
   */
  public static boolean addMenuItem(MenuItem newItem) {
    try (Connection connection = dbConnector.getConnection();
        PreparedStatement pstmt = connection.prepareStatement(
            "INSERT INTO menu_item(itemName, price, allergens, calories, type, ingredients) "
            + "VALUES (?,?,?,?,?,?)")) {
      pstmt.setString(1, newItem.getItemName());
      pstmt.setDouble(2, newItem.getPrice());
      pstmt.setString(3, newItem.getAllergens());
      pstmt.setInt(4, newItem.getCalories());
      pstmt.setString(5, newItem.getType().name());
      pstmt.setString(6, newItem.getIngredients());
      int affectedRows = pstmt.executeUpdate();

      return affectedRows > 0;
    } catch (SQLException e) {
      return false;
    } catch (RuntimeException e) {
      return false;
    }
  }

  /** Removes an existing menu item from the database.
   * 

   * @param menuItem the name of the item to be removed
   * @return {@code true} if the item was successfully removed; {@code false} otherwise
   */
  public static boolean removeMenuItem(String menuItem) {
    try (Connection connection = dbConnector.getConnection()) {
      connection.setAutoCommit(false);

      try (PreparedStatement pstmtUpdate = connection.prepareStatement("DELETE FROM "
          + "order_menu_items "
          + "WHERE menu_item_rowid IN (SELECT menu_item.rowid "
          + "FROM menu_item WHERE itemName = ?)")) {
        pstmtUpdate.setString(1, menuItem);
        pstmtUpdate.executeUpdate();
      }

      try (PreparedStatement pstmt = connection.prepareStatement("DELETE FROM menu_item "
          + "WHERE itemname = ?")) {
        pstmt.setString(1, menuItem);
        int affectedRows = pstmt.executeUpdate();

        connection.commit();
        return affectedRows > 0;
      } catch (SQLException e) {
        connection.rollback();
        throw e;
      }
    } catch (SQLException | RuntimeException e) {
      return false;
    }
  }

  /** Creates a new {@link MenuItem} instance.
   *
   * @param itemName the name of the item
   * @param price the price of the item
   * @param allergens the allergens present in the item
   * @param calories the calorie count of the item
   * @param type the type of the item
   * @param ingredients the ingredients of the item
   * @return a new MenuItem instance
   */
  public static MenuItem createItem(String itemName, double price, 
        String allergens, int calories, ItemType type, String ingredients) {
    return new MenuItem(itemName, price, allergens, calories, type, ingredients);
  }
}
