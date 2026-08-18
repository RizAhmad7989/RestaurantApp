package com.example;

import java.util.Objects;

/**
 * Represents an item on the menu in a restaurant management system. Stores details about the menu
 * item including name, price, allergens, calorie count, and the type of item (e.g., appetizer, main
 * course).
 */
public class MenuItem {
  private String itemName;
  private double price;
  private String allergens;
  private int calories;
  private ItemType type;
  private int quantity;

  private String ingredients;

  /**
   * Constructs a new MenuItem with the specified details.
   *
   * @param itemName the name of the menu item
   * @param price the price of the menu item
   * @param allergens a list of allergens present in the item
   * @param calories the total calorie count of the item
   * @param type the type of the menu item (e.g., appetizer, main course)
   */
  public MenuItem(String itemName, double price, String allergens, int calories, ItemType type,
      String ingredients) {
    this.itemName = itemName;
    this.price = price;
    this.allergens = allergens;
    this.calories = calories;
    this.type = type;
    this.ingredients = ingredients;
    this.quantity = 0;
  }

  /**
   * Returns the name of the menu item.
   *
   * @return the name of the item
   */
  public String getItemName() {
    return itemName;
  }

  /**
   * Returns the price of the menu item.
   *
   * @return the price of the item
   */
  public double getPrice() {
    return price;
  }

  /**
   * Returns the list of allergens for the menu item.
   *
   * @return the list of allergens
   */
  public String getAllergens() {
    return allergens;
  }

  /**
   * Returns the calorie count of the menu item.
   *
   * @return the calorie count
   */
  public int getCalories() {
    return calories;
  }

  public String getIngredients() {
    return ingredients;
  }

  public int getQuantity() {
    return quantity;
  }

  public void incrementQuantity() {
    this.quantity++;
  }

  /**
   * 
   */
  public void decrementQuantity() {
    if (quantity > 0) {
      this.quantity--;
    }
  }

  /**
   * Returns the type of the menu item.
   *
   * @return the type of item
   */
  public ItemType getType() {
    return type;
  }

  /**
   * Returns a string representation of the MenuItem object. The format of the string to return is:
   * MenuItem{itemName='name', price=price, allergens=allergens, calories=calories, type=type}
   *
   * @return a string representation of the MenuItem
   */

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof MenuItem)) {
      return false;
    }
    MenuItem menuItem = (MenuItem) o;
    return Objects.equals(this.itemName, menuItem.itemName);
  }

  @Override
  public String toString() {
    return "MenuItem{" + "itemName='" + itemName + '\'' + ", price=" + price + ", allergens="
        + allergens + ", calories=" + calories + ", type=" + type + '}';
  }
}

