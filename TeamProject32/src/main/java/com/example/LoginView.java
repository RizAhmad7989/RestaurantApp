package com.example;

import static javax.swing.JOptionPane.showMessageDialog;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**

 * @author riz and jake
 *
 */
public class LoginView {
  @FXML
  private Button backButton;	

  @FXML
  private Button loginButton;

  @FXML
  private PasswordField passInput;

  @FXML
  private TextField userInput;

  @FXML
  private Label wrongLogin;
    
  public void switchToCustomerView(ActionEvent event) throws IOException {
    main.changeScene("appView.fxml");
  }
  
  /** checkLogin method
   * Checks whether the username and login are incorrect.
   * If successful, user logs in to the appropriate view based on their user type.
   * @throws IOException
   * @Author Eleanor Wood
   */
  //TODO rebase amend previous commits to imperative tense.
  //TODO change sign up to create new user - managers should be only ones able to create new users.
  //Driver class for controlling scene changes.
  private static Driver main = new Driver();
  
  /**
   * 
   * @param staffID
   * @param password
   * @param connection
   * @return
   * @throws SQLException
   */
  public static boolean checkLogin(int staffID, String password, Connection connection) 
        throws SQLException {
    try {
      Map<Integer, String> credentials = getCredentials(connection);
      if (!credentials.containsKey(staffID)) { //check if StaffID is in the DB.
        /* Check if StaffID is in the DB.
         * Primary key is unique.
         * 
         */
        return false;
      }
      
      if (credentials.get(staffID).equals(password)) {
        //if key(staffID) exists in DB, check the value (password).
        System.out.println("Credentials valid");
        return true;
      }

    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
    return false;
  }
  
    /** userLogin function - Activated when login button is pressed.
     * Reads the user input for login credentials from the text fields.
     * Checks if either password/staffID field is empty - return error message for user if so.1
     * If there is an entry for both fields, calls the checkLogin() function.

     * @Author Eleanor Wood
     */
  public void userLogin(ActionEvent event) throws IOException {
    Connection connection = null;
    if (userInput.getText().isEmpty() || passInput.getText().isEmpty()) {
      showMessageDialog(null, "Fields cannot be empty");
    }
    try {
      connection = DatabaseConnector.getConnection();
      int staffID = Integer.valueOf(userInput.getText()); //staff ID must be an int value.
      String password = passInput.getText();
      if (checkLogin(staffID, password,connection)) {
        loadPage(connection,staffID); //redirect to the correct page based on user type.
      } else {
                showMessageDialog(null, "Username or password incorrect");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }finally{
            try {
                if (connection != null) { //ensures the connection is closed.
                    connection.close();
                }
            } catch (SQLException e) {e.printStackTrace();}
        }
    }
    /**
     * Method executing SQL statements to search the DB for the user details.
     * @Author Eleanor Wood
     * @return a hashmap storing all the staffID, password pairs in the userTable.
     */
    public static Map<Integer, String> getCredentials(Connection connection) throws SQLException{
        Map<Integer, String> results = new LinkedHashMap<>(); //Hash map to hold credentials.

        try{
            String query = "SELECT staffID,password" +
                    " FROM userTable ";
            Statement statement = connection.createStatement();
            ResultSet rS = statement.executeQuery(query);

            while(rS.next()) {
                int staffID = rS.getInt("staffID");
                String password = rS.getString("password");
                results.put(staffID,password); //add values to the hashmap
            }
            statement.close();
            rS.close();
        }catch(Exception e) {
            e.printStackTrace();
        }
        return results;
    }
    /**
     * Returns the user type of the staff member with the matching staffID.
     * @param connection
     * @param staffID unique identifier of the employee logging in.
     * @return a string value containing the user type of the specified user.
     * @throws SQLException
     * @Author Eleanor Wood
     */
    public static UserType getUserType(Connection connection, int staffID) throws SQLException{
        String type = null;
        String query = "SELECT userType FROM userTable " +
                "WHERE staffID=" + staffID + ";";
        Statement statement = connection.createStatement();
        ResultSet rS = statement.executeQuery(query);

        while(rS.next()) {
            type = rS.getString(1); //convert string to UserType enum.
            type = type.replaceAll("\\s+","");
        }
        statement.close();
        rS.close();
        return UserType.valueOf(type);
    }

    /**
     * Directs the app to the correct page depending on the user's type.
     * @param connection
     * @param staffID the unique identifier of the staff member.
     * @throws SQLException
     * @Author Eleanor Wood
     */
    public static void loadPage(Connection connection,int staffID) throws SQLException, IOException {
        UserType type = getUserType(connection,staffID);
        switch(type){
            case WAITER:
                main.changeScene("waiterView.fxml");
                break;
            case MANAGER:
                main.changeScene("managerView.fxml");
                break;
            case KITCHENSTAFF:
                main.changeScene("kitchenView.fxml");
                break;
            default:
                System.out.println("An error occurred");
        }
    }
	@FXML
	void switchToWelcomeView(ActionEvent event) throws IOException {
		main.changeScene("welcomeView.fxml");
	}
}
