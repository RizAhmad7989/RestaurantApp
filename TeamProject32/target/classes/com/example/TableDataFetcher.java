package com.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author 
 *
 */
public class TableDataFetcher {
  
  /**
   * 
   * @param query
   * @return
   */
  public static List<MenuItem> fetchData(String query) {
    List<MenuItem> menuItems = new ArrayList<>();
    try (Connection conn = DatabaseConnector.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(query)) {

      while (rs.next()) {
        MenuItem item = new MenuItem(rs.getString("itemname"), rs.getDouble("price"),
            rs.getString("allergens"), rs.getInt("calories"),
            ItemType.fromString(rs.getString("type")), rs.getString("ingredients") //String to enum
        
        );
        menuItems.add(item);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return menuItems;
  }
}

