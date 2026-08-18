package com.example;

import static javax.swing.JOptionPane.showMessageDialog;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * 
 * @author 
 *
 */
public class SignUpView implements Initializable {
  // Driver class for controlling scene changes.
  private static Driver main = new Driver();

  @FXML
  private Button backButton;

  @FXML
  private PasswordField pass1;
  
  @FXML
  private Button generateStaffIDBtn;

  @FXML
  private PasswordField pass2;
  
  @FXML
  private TextField nameField;
  
  @FXML
  private Button confirmBtn;
  
  @FXML
  private Label newID;
  
  private String types[] = {"Waiter", "Kitchen Staff", "Manager"};
  @FXML
  private ChoiceBox<String> selectUserType;

  @FXML
  void switchToLogin(ActionEvent event) throws IOException {
    main.changeScene("managerView.fxml");
  }
  // @FXML
  // private Alert alert = new Alert(Alert.AlertType.NONE);

  /**
   * Initialize method - initializes values upon loading the page.

   * @param arg0
   * @param arg1
   * @Author Eleanor Wood
   */
  @Override
  public void initialize(URL arg0, ResourceBundle arg1) { // initialises values on the page load.
    selectUserType.getItems().addAll(types); // adds the drop down options to the choice box.
    selectUserType.setOnAction(this::getUserType); // manually sets the on action function.
  }

  /**
   * getuserType method. Returns the selected option from the choice box.

   * @param event
   * @return the chosen user role.
   */
  public String getUserType(ActionEvent event) {
    if (selectUserType.getValue().equals("Kitchen Staff")) {
      return "KITCHENSTAFF";
    }
    return selectUserType.getValue();
  }

  public void confirmBtn(ActionEvent event) throws IOException, SQLException {
    confirmDetails();
  }

  /**
   * confirmDetails method verifies that all required fields have been entered and sends alert boxes
   * if requirements not met.
   */
  public void confirmDetails() throws SQLException, IOException {
    // verify that required fields are not empty
    if (getPassword() == null || selectUserType.getValue() == null
        || newID.getText().equals("Staff ID") || nameField.getText().length() == 0) {
      showMessageDialog(null, "Invalid Credentials");
    } else {
      int staffID = Integer.valueOf(newID.getText());
      String password = getPassword();
      String name = getName();
      String userType = selectUserType.getValue().toUpperCase();
      insertNewUser(staffID, password, name, userType);
      main.changeScene("managerView.fxml");
    }
  }

  /** insertNewUser method inserts a new user into the DB.

   * @Author Eleanor Wood
   * @throws SQLException
   */
  public static void insertNewUser(int staffID, String password, String name, String userType)
      throws SQLException {
    Statement statement = null;
    Connection connection = null;
    try {
      connection = DatabaseConnector.getConnection();
      statement = connection.createStatement();
      statement.execute("INSERT INTO userTable " + "VALUES (" + staffID + ",'" + password + "','"
          + name + "','" + userType + "') ON CONFLICT (staffID) DO NOTHING");
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      statement.close();
      connection.close();
    }
  }

  /** Gets the previously entered name.

   * @return name entered into the name field.
   */
  public String getName() {
    if (nameField.getText().matches(".*\\d.*")) {
      showMessageDialog(null, "Name cannot contain numbers or special characters");
      return null;
    }
    return nameField.getText();
  }

  /** getPassword() method checks that the passwords provided match and are valid.

   * @return the valid password.
   */
  public String getPassword() {
    String pass = null;
    // check passwords match and are valid
    if (pass1.getText().equals(pass2.getText())) {
      if (isSecurePassword(pass1.getText())) { // passwords are identical, so only need to check
                                               // one.
        pass = pass1.getText();
        return pass;
      } else {
        showMessageDialog(null, "Password not strong enough!");
      }
    }
    return null;
  }

  /**
   * isSecurePassword method Verifies that password contains minimum 1 upper case, 1 lower case, and
   * 1 special char.

   * @param password
   * @return true if all requirements met.
   */
  public static boolean isSecurePassword(String password) {
    // Regular expression for password of min 8 char, min 1 lowercase and 1
    // uppercase, min 1 digit and 1 special char.
    String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
    return password.matches(regex);
  }

  /**
   * calls the checkID method when button clicked.

   * @param event
   * @throws IOException
   * @throws SQLException
   */
  public void generateStaffIDBtn(ActionEvent event) throws IOException, SQLException {
    int ID = getVerifiedID();
    newID.setText(String.valueOf(ID)); // display the generated ID in the label.
  }

  /**
   * Gets a random number between 10000-19999 and checks if it already exists in the DB. If value
   * exists, regenerates a new value.

   * @Author Eleanor Wood
   * @return a valid ID that does not already exist in the DB.

   * @throws IOException
   */
  public static int getVerifiedID() throws SQLException {
    boolean valid = false;
    Connection connection = null;
    int n = 0;
    // loop breaks when a valid ID is found.
    while (valid == false) {
      n = getRandomID(10000, 19999);
      connection = DatabaseConnector.getConnection();
      String query = "SELECT COUNT(1) FROM userTable" + " WHERE staffID =" + n; // check if the ID
      // already exists.
      Statement statement = connection.createStatement();
      ResultSet rS = statement.executeQuery(query);
      int result = 0;
      while (rS.next()) {
        result = rS.getInt(1); // if query exists, result == 1.
      }
      if (result == 0) {
        valid = true;
      }
    }
    return n;
  }

  /**
   * Generate a random number in a defined range.
   * 
   * @param min the lower bound.
   * @param max the upper bound.
   * @return the random number generated.
   * @Author Eleanor Wood
   */
  public static int getRandomID(int min, int max) {
    return (int) ((Math.random() * (max - min)) + min);
  }

}
