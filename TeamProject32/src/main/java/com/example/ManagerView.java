package com.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javax.swing.*;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ResourceBundle;
import static javax.swing.JOptionPane.showMessageDialog;

public class ManagerView implements Initializable {
  public int totalTables;
  private static Driver main = new Driver();
  private Map<Integer, String> managerList;
  private Map<Integer, String> waiterList;
  private Map<Integer, String> kitchenList;
  @FXML
  private ComboBox<String> managerAccounts = new ComboBox<String>();
  @FXML
  private ComboBox<String> FOHAccounts = new ComboBox<String>();
  @FXML
  private ComboBox<String> BOHAccounts = new ComboBox<String>();

  public ManagerView() throws SQLException {
    this.managerList = new LinkedHashMap<>(); // Holds manager details.
    this.waiterList = new LinkedHashMap<>(); // Holds waiter details.
    this.kitchenList = new LinkedHashMap<>(); // Holds kitchen staff details.
  }

  @FXML
  public void addUserClicked() throws IOException {
    main.changeScene("signUpView.fxml");
  }

  @Override
  public void initialize(URL arg0, ResourceBundle arg1) { // initialises values on the page load.
    try {
      totalTables = getTotalTables();
      System.out.println(totalTables);
      enterNum.setText(String.valueOf(totalTables));
      getStaffData();
      managerAccounts.setItems(populateStaffChoiceBoxes(managerList));
      FOHAccounts.setItems(populateStaffChoiceBoxes(waiterList));
      BOHAccounts.setItems(populateStaffChoiceBoxes(kitchenList));
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @FXML
  private TextField enterNum = new TextField();

  /**
   * Method to update the total table numbers. Verifies that a valid entry is given.
   */
  @FXML
  public void updateTableNumField() throws SQLException {
    try {
      if (!enterNum.getText().isEmpty() && Integer.valueOf(enterNum.getText()) > 0) {
        setTotalTables(Integer.valueOf(enterNum.getText()));
        totalTables = getTotalTables();
        showMessageDialog(null, "New table total set to " + totalTables);
      } else {
        showMessageDialog(null, "Invalid table number entered.");
      }
    } catch (Exception e) {
      showMessageDialog(null, "Invalid table number entered.");
    } finally {
      enterNum.setText(String.valueOf(totalTables));
    }
  }

  /**
   * Method that updates the table count value on the database.

   * @param count the new table count value.
   * @throws SQLException
   */
  public void setTotalTables(int count) throws SQLException {
    Connection connection = null;
    try {
      connection = DatabaseConnector.getConnection();
      Statement statement = connection.createStatement();
      String sql =
          "UPDATE manager_table SET settingValue =" + count + " WHERE settingName='tableCount'";
      statement.executeUpdate(sql);
      System.out.println("table count updated to " + count);
      totalTables = count;
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /** Retrieves the tableCount variable from the DB.
   * 
   * @throws SQLException
   */
  public int getTotalTables() throws SQLException {
    int tableCount = 0;
    Connection connection = null;
    try {
      connection = DatabaseConnector.getConnection();
      String query = "SELECT settingValue FROM manager_table WHERE settingName='tableCount' ";
      Statement statement = connection.createStatement();
      ResultSet rS = statement.executeQuery(query);
      while (rS.next()) {
        tableCount = rS.getInt("settingValue");
        System.out.println("Total tables: " + tableCount);
      }
      statement.close();
      rS.close();
    } catch (Exception e) {
      e.printStackTrace();
    }
    return tableCount;
  }

  @FXML
  public void logOutPressed(ActionEvent event) throws IOException {
    main.changeScene("welcomeView.fxml");
  }

  /** Queries the DB to get every current employees' staffID, name, and userType.

   * @throws SQLException
   */
  public void getStaffData() throws SQLException {
    Connection connection = null;
    try {
      connection = DatabaseConnector.getConnection();
      String query = "SELECT staffID,name,userType" + " FROM userTable ";
      Statement statement = connection.createStatement();
      ResultSet rS = statement.executeQuery(query);

      while (rS.next()) {
        int staffID = rS.getInt("staffID");
        String name = rS.getString("name");
        String userType = rS.getString("userType");
        userType = userType.replaceAll("\\s+", "");
        sortLists(staffID, name, userType);
      }
      statement.close();
      rS.close();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Populates 3 hash maps with the staff ID and name of every employee. Sorted by their user type.

   * @param staffID
   * @param name
   * @param userType
   */
  public void sortLists(int staffID, String name, String userType) {
    UserType uT = UserType.valueOf(userType);
    switch (uT) {
      case MANAGER:
        managerList.put(staffID, name);
        break;
      case WAITER:
        waiterList.put(staffID, name);
        break;
      case KITCHENSTAFF:
        kitchenList.put(staffID, name);
        break;
      default:
        System.out.println("An error occurred");
    }
  }

  /**
   * Gets the staff as an observable list to be added to the combo box.

   * @return observable list of staff.
   */
  public ObservableList<String> populateStaffChoiceBoxes(Map<Integer, String> staffList) {
    ObservableList<String> entries = FXCollections.observableArrayList();
    for (int i : staffList.keySet()) {
      String entry = staffList.get(i) + "  ID: " + i;
      entries.add(entry);
    }
    return entries;
  }

  public void delete1Pressed() throws SQLException {
    requestDeleteStaffMember(managerAccounts);
  }

  public void delete2Pressed() throws SQLException {
    requestDeleteStaffMember(FOHAccounts);
  }

  public void delete3Pressed() throws SQLException {
    requestDeleteStaffMember(BOHAccounts);
  }

  /**
   * Asks for confirmation from the user before deleting an entry.

   * @param staffID identifies who is to be removed from the list.
   */
  public void confirmDeleteStaffMember(int staffID, ComboBox<String> staffList)
      throws SQLException {
    JFrame frame = new JFrame();
    String message = "Are you sure you want to delete staff ID: " + staffID + "?";
    int answer = JOptionPane.showConfirmDialog(frame, message);
    if (answer == JOptionPane.YES_OPTION) {
      deleteStaffFromDB(staffID, staffList);
    }
  }

  /**
   * Checks that a selection has been made.
   * 
   * @param staffList identifies which choice box a request has been deleted.
   */
  public void requestDeleteStaffMember(ComboBox<String> staffList) throws SQLException {
    if (staffList.getSelectionModel().getSelectedItem() != null) {
      String selected = staffList.getSelectionModel().getSelectedItem().toString();
      confirmDeleteStaffMember(getStaffID(selected), staffList);
    } else {
      showMessageDialog(null, "No staff member Selected.");
    }
  }

  /**
   * Extracts the staffID from the choice box selection.

   * @param selected the selected staff member
   * @return ID of the selected staff member.
   */
  public Integer getStaffID(String selected) {
    selected = selected.replaceAll("[^0-9]", ""); // extract the staffID from selection.
    return Integer.valueOf(selected);
  }

  /**
   * Deletes selected staff member from the db.

   * @param staffID id of the staff member to delete.
   * @throws SQLException
   */
  public void deleteStaffFromDB(int staffID, ComboBox<String> staffList) throws SQLException {
    Statement statement = null;
    Connection connection = null;
    try {
      connection = DatabaseConnector.getConnection();
      statement = connection.createStatement();
      statement.execute("DELETE FROM userTable WHERE staffID=" + staffID);
      showMessageDialog(null, "Staff data deleted.");
      staffList.getItems().remove(staffList.getSelectionModel().getSelectedItem()); // remove staff
                                                                                    // member from
                                                                                    // combo box
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      statement.close();
      connection.close();
    }
  }
}
