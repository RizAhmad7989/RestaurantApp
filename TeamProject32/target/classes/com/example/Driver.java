package com.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;

import static com.sun.javafx.css.StyleClassSet.getStyleClass;

/**
 * 
 * @author 
 *
 */
public class Driver extends Application {
  private static Stage stg;
  private static Stage popupStage;

  // public DatabaseConnector dbc = new DatabaseConnector();
  private Scene dialogScene;
  private int tableNum = 50;
  private int getTableNumbers() {
    return tableNum;
  }
  private void setTableNumbers(int n) {
    this.tableNum = n;
  }
  
  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage primaryStage) throws Exception {
    Connection connection = null;
    try {
      connection = DatabaseConnector.getConnection();
      createOrdersTable(connection);
      createOrderMenuItemsTable(connection);
      stg = primaryStage;
      Parent root = FXMLLoader.load(getClass().getResource("welcomeView.fxml"));
      Scene scene = new Scene(root, 800, 500);
      primaryStage.setScene(scene);
      primaryStage.show();
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      try {
        if (connection != null) { // ensures the connection is closed.
          connection.close();
        }
      } catch (SQLException e) {
        e.printStackTrace();
      }
    }
  }

  /**
   * method to change the scene to a new fxml file.

   * @author Eleanor Wood 15/02/24
   * @param fxml the scene you wish to switch to
   * @throws IOException if file does not exist
   */
  public void changeScene(String fxml) throws IOException {
    Parent pane = FXMLLoader.load(getClass().getResource(fxml));
    stg.getScene().setRoot(pane);
  }

  /**
   * Creates the orders table in the database if it does not exist.
   *
   * @param connection The connection to the database
   * @throws SQLException if there is a database error
   */
  public static void createOrdersTable(Connection connection) throws SQLException {
    try (Statement statement = connection.createStatement()) {
      String sqlCreateSequence = "CREATE SEQUENCE IF NOT EXISTS order_id_seq START 1";
      statement.executeUpdate(sqlCreateSequence);
      System.out.println("Sequence order_id_seq created successfully (if it didn't already exist)");

      String sqlCreateOrdersTable = "CREATE TABLE IF NOT EXISTS orders ("
          + "order_id INT NOT NULL DEFAULT nextval('order_id_seq') PRIMARY KEY,"
          + "table_id INT NOT NULL,"
          + "time_placed TIME DEFAULT CURRENT_TIME,"
          + "status VARCHAR(20) NOT NULL,"
          + "payment_made BOOLEAN NOT NULL"
          + ")";

      statement.executeUpdate(sqlCreateOrdersTable);
      System.out.println("Orders table created successfully (if it didn't already exist)");
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /** Create the table to link menu items to orders.
   * 
   *
   * @param connection The connection to the database
   * @throws SQLException if there is a connection or execution error
   */
  public static void createOrderMenuItemsTable(Connection connection) throws SQLException {
    try (Statement statement = connection.createStatement()) {
      String sql = "CREATE TABLE IF NOT EXISTS order_menu_items ("
          + "order_id INT NOT NULL,"
          + "menu_item_rowid INT8 NOT NULL,"
          + "FOREIGN KEY (menu_item_rowid) REFERENCES menu_item(rowid),"
          + "FOREIGN KEY (order_id) REFERENCES orders(order_id)"
          + ")";
      
      statement.executeUpdate(sql);
      System.out.println(
          "order_menu_items table created successfully (if it didn't already exist)");
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
