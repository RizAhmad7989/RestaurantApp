package com.example;

/**
 * Represents the types of items that can be part of a menu in a restaurant or similar setting.
 * This enumeration provides a way to categorize menu items into four distinct types:
 * Starter, Main, Dessert, and Drink.
 * This allows for easy classification and retrieval of menu items based on their type,
 * facilitating menu management and item selection processes.
 */
public enum ItemType {
    Starter, // Represents an appetizer or a starting dish
    Main,    // Represents the main course of a meal
    Dessert, // Represents a dessert or sweet course
    Drink;   // Represents beverages

  /** Converts a string value to its corresponding {@link ItemType} 
  * enum constant, ignoring case sensitivity.
  * This method allows for flexible string to enum conversion, which is particularly useful
  * when parsing text or user input that represents an item type.
  *
  * @param text The string representation of the {@link ItemType} to be converted.
  * @return The corresponding {@link ItemType} enum constant if the text matches
      any {@link ItemType} name, ignoring case sensitivity; otherwise, returns {@code null}.
  */
  public static ItemType fromString(String text) {
    for (ItemType b : ItemType.values()) {
      if (b.name().equalsIgnoreCase(text)) {
        return b;
      }
    }
    return null;
  }
}
