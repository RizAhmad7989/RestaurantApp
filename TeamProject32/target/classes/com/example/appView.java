package com.example;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.geometry.Insets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 *
 * @author jake
 *
 */
public class appView {

  @FXML
  private Button menuCustomerButton, basketCustomerButton, menuHelpButton;
  private Button lastClickedButton;

  @FXML
  private VBox starterItemsVBox, mainItemsVBox, dessertItemsVBox, drinkItemsVBox;

  @FXML
  private Button startersButton, mainsButton, dessertsButton, drinksButton;

  @FXML
  private Button callWaiter;

  private Boolean basketEmpty = null;

  private List<MenuItem> allMenuItems;

  private OrderManager orderManager;

  public AllergenFilter filter;

  Order order = new Order(0);

  private String currentQuery;
  private String tempQuery;
  private final String DEFAULT_QUERY =
          "SELECT itemname, price, allergens, calories, type, ingredients FROM public.menu_item;";


  private static Driver main = new Driver();

  @FXML
  private void initialize() throws SQLException {
    lastClickedButton = menuCustomerButton;
    allMenuItems = TableDataFetcher.fetchData(DEFAULT_QUERY);
    Connection connection = DatabaseConnector.getConnection();
    orderManager = new OrderManager(connection);
    filter = new AllergenFilter();
  }


  /**
   * Constructor for appView class. Current query is set by default to all menu items. tempQuery
   * stores the most recent query to check for change in the variable.
   */
  public appView() {
    this.currentQuery = DEFAULT_QUERY;
    this.tempQuery = DEFAULT_QUERY;
  }

  public void resetMenu() {
    starterItemsVBox.getChildren().clear();
    mainItemsVBox.getChildren().clear();
    dessertItemsVBox.getChildren().clear();
    drinkItemsVBox.getChildren().clear();
    startersButton.setText("+");
    mainsButton.setText("+");
    dessertsButton.setText("+");
    drinksButton.setText("+");
    allMenuItems = TableDataFetcher.fetchData(currentQuery);
  }

  public String getCurrentQuery() {
    return currentQuery;
  }

  public void setCurrentQuery(String newQuery) {
    this.currentQuery = newQuery;
  }

  public void setTempQuery(String newTemp) {
    this.tempQuery = newTemp;
  }

  public void setOrder(Order order) {
    this.order = order;
  }

  public void setTableNumber(int tableNumber) {
    order.setTableID(tableNumber);
  }

  @FXML
  void CallWaiter(ActionEvent event) throws IOException {
    menuHelpButton.setText("Waiter called!");
  }

  public void switchToBasketView(ActionEvent event) throws IOException {
    if (!order.getMenuitems().isEmpty()) {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("basketView.fxml"));
      Parent root = loader.load();

      BasketView basketController = loader.getController();
      basketController.setOrder(order);
      Scene basketScene = new Scene(root);
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

      stage.setWidth(stage.getWidth());
      stage.setHeight(stage.getHeight());

      stage.setScene(basketScene);
      stage.show();
    } else {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("orderView.fxml"));
      Parent root = loader.load();

      OrderView orderController = loader.getController();
      orderController.setOrder(order);

      Scene orderScene = new Scene(root);
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

      stage.setWidth(stage.getWidth());
      stage.setHeight(stage.getHeight());

      stage.setScene(orderScene);
      stage.show();
    }
  }

  @FXML
  void handleButtonClick(javafx.event.ActionEvent event) {
    if (lastClickedButton != null) {
      // Reset the style of the previously clicked button
      lastClickedButton.getStyleClass().removeAll("customerButton-active");
      lastClickedButton.getStyleClass().add("customerButton");
    }

    // Update the style of the clicked button
    Button clickedButton = (Button) event.getSource();
    clickedButton.getStyleClass().removeAll("customerButton");
    clickedButton.getStyleClass().add("customerButton-active");

    lastClickedButton = clickedButton;
  }

  @FXML
  private void addMenuItems(ActionEvent menuEvent, List<MenuItem> items, VBox container) {
    Button sourceButton = (Button) menuEvent.getSource();

    if ("+".equals(sourceButton.getText()) && !items.isEmpty()) {
      // Before adding new items, clear any existing items to avoid duplication
      container.getChildren().clear();

      // Iterate over each item in the list
      for (MenuItem itemData : items) {
        // Create individual labels for each piece of data.
        Label nameLabel = new Label(itemData.getItemName());
        Label ingredientsLabel = new Label("Ingredients: " + itemData.getIngredients());
        Label caloriesLabel = new Label(itemData.getCalories() + " cal");
        Label priceLabel = new Label("£" + String.format("%.2f", itemData.getPrice()));
        Label allergensLabel = new Label("Allergens : " + itemData.getAllergens());
        Button addToOrderButton = new Button("+");

        addToOrderButton.setOnAction(event -> addItem(itemData));

        nameLabel.getStyleClass().add("menuItemTitle");
        ingredientsLabel.getStyleClass().add("menuItemIngredients");
        caloriesLabel.getStyleClass().add("menuItemCal");
        priceLabel.getStyleClass().add("menuItemPrice");
        allergensLabel.getStyleClass().add("menuItemIngredients");
        addToOrderButton.getStyleClass().add("menuItemBasketButton");

        // Create a VBox for grouping the name, price, and calories horizontally
        HBox topHBox = new HBox(nameLabel, priceLabel, caloriesLabel);
        topHBox.getStyleClass().add("menuItemBoxTop");

        // The description goes below the name, price, and calories, so it's in its own VBox
        VBox infoVBox = new VBox(ingredientsLabel, allergensLabel);
        infoVBox.setSpacing(5);
        infoVBox.getStyleClass().add("menuItemBoxBottom");

        // Combine the top and bottom parts into a single VBox for each menu item
        VBox itemVBox = new VBox(topHBox, infoVBox);
        itemVBox.getStyleClass().add("menuItemBox");

        VBox buttonVBox = new VBox(addToOrderButton);
        buttonVBox.getStyleClass().add("menuItemBoxButton");

        HBox containerHBox = new HBox(itemVBox, buttonVBox);


        // Add the constructed VBox to the container.
        container.getChildren().add(containerHBox);
      }

      sourceButton.setText("-"); // Change button text to indicate items are shown
    } else {
      container.getChildren().clear(); // Clear the container of all items
      sourceButton.setText("+"); // Reset button text to indicate items can be added again
    }
  }

  private void addItem(MenuItem newItem) {
    for (MenuItem item : order.getMenuitems()) {
      if (item.equals(newItem)) {
        item.incrementQuantity();
        return;
      }
    }
    newItem.incrementQuantity();
    order.addItem(newItem);
  }

  @FXML
  private void addStarters(ActionEvent event) {
    List<MenuItem> starters = filterByType(ItemType.Starter);
    addMenuItems(event, starters, starterItemsVBox);
  }

  @FXML
  private void addMains(ActionEvent event) {
    List<MenuItem> mains = filterByType(ItemType.Main);
    addMenuItems(event, mains, mainItemsVBox);
  }

  @FXML
  private void addDesserts(ActionEvent event) {
    List<MenuItem> desserts = filterByType(ItemType.Dessert);
    addMenuItems(event, desserts, dessertItemsVBox);
  }

  @FXML
  private void addDrinks(ActionEvent event) {
    List<MenuItem> drinks = filterByType(ItemType.Drink);
    addMenuItems(event, drinks, drinkItemsVBox);
  }

  private List<MenuItem> filterByType(ItemType type) {
    return allMenuItems.stream()
            .filter(item -> item.getType().equals(type))
            .collect(Collectors.toList());
  }

  /**
   * Creates a second stage as a pop-up window for the Allergen Filter. Second stage is active at
   * the same time as the main program stage.
   *
   * @throws IOException
   */
  @FXML
  public void openFilter(ActionEvent event) throws IOException {
    Stage stage = new Stage();
    FXMLLoader loader = new FXMLLoader();
    Pane root = loader.load(getClass().getResource("AllergenFilter.fxml").openStream());
    Scene scene = new Scene(root, 620, 300);
    String css = this.getClass().getResource("FilterResources\\AllergenFilter.css.").toExternalForm();
    scene.getStylesheets().add(css);
    stage.setScene(scene);
    stage.setTitle("Allergens Filter");
    filter = loader.getController();
    filter.initData(stage, this);
    stage.showAndWait();
  }
  @FXML
  public void backPressed(ActionEvent event) throws IOException{
    main.changeScene("welcomeView.fxml");
  }

}
