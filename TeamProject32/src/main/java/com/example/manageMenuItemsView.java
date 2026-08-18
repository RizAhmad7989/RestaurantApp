package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * The {@code manageMenuItemsView} class is responsible for managing the menu items
 * within the application's UI. It allows for the addition and removal of menu items,
 * as well as initializing and setting up the menu item type selections.
 * This class handles user interactions within the manage menu items view.
 * This class is part of the view layer in the application's MVC (Model-View-Controller) 
 * architecture.
 *
 * @author Sam
 */
public class manageMenuItemsView implements Initializable {
  @FXML
  private TextField itemNameField;
  
  @FXML
  private TextField priceField;
  
  @FXML
  private TextField allergensField;
  
  @FXML
  private TextField caloriesField;
  
  @FXML
  private TextField ingredientsField;
  
  @FXML
  private ComboBox<String> typeComboBox;
  
  @FXML
  private TextField itemNameField1;

  private static Driver main = new Driver();

  /**
   * Called to initialize a controller after its root element has been
   * completely processed. It populates the {@code typeComboBox} with menu item types.
   *
   * @param location  The location used to resolve relative paths for the root object, or null if unknown.
   * @param resources The resources used to localize the root object, or null if not localized.
   */
  @Override
  public void initialize(URL location, ResourceBundle resources) {
    String[] items = {"Starter", "Main", "Dessert", "Drink"};
    typeComboBox.getItems().addAll(items);
  }

  /**
   * Handles the action of adding a new menu item. It retrieves input from
   * the UI fields, creates a new {@code MenuItem} object, and attempts to add it
   * to the menu. Handles exceptions by printing stack traces.
   *
   * @param event The event that triggered the method call.
   */
  @FXML
  private void onAddItem(ActionEvent event) {
    try {
      String itemName = itemNameField.getText();
      double price = Double.parseDouble(priceField.getText());
      String allergens = allergensField.getText();
      int calories = Integer.parseInt(caloriesField.getText());
      ItemType type = ItemType.valueOf(typeComboBox.getValue().toString());
      String ingredients = ingredientsField.getText();
      MenuItem newItem = AddMenuItem.createItem(itemName, price, allergens, 
          calories, type, ingredients);
      AddMenuItem.addMenuItem(newItem);

    } catch (Exception e) {
      e.printStackTrace();
      // Handle errors (e.g., show an error message to the user)
    }
  }

  /**
   * Handles the action of removing a menu item. It retrieves the item name
   * from the UI field and attempts to remove the corresponding item from the menu.
   * Handles exceptions by printing stack traces.
   *
   * @param event The event that triggered the method call.
   */
  @FXML
  private void onRemoveItem(ActionEvent event) {
    try {
      String itemName = itemNameField1.getText();
      AddMenuItem.removeMenuItem(itemName);
    } catch (Exception e) {
      e.printStackTrace();
      // Handle errors (e.g., show an error message to the user)
    }
  }

  /**
   * Switches the view to the customer view. This method changes the scene
   * to {@code appView.fxml}.
   *
   * @param actionEvent The event that triggered the method call.
   * @throws IOException If the fxml file for the customer view cannot be loaded.
   */
  public void switchToCustomerView(ActionEvent actionEvent) throws IOException {
    main.changeScene("appView.fxml");
    ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
  }
}
