package com.example;

import java.util.ArrayList;
import java.util.List;

/**
 * Class responsible for notifying waiters. This acts as a simple event emitter.
 */
public class NotificationCentre {
  // List of observers that would like to receive notifications
  private static List<NotificationListener> listeners = new ArrayList<>();

  /**
   * Allows an observer to register for notifications.
   *
   * @param listener The observer that wants to receive notifications.
   */
  public static void registerListener(NotificationListener listener) {
    listeners.add(listener);
  }

  /**
   * Removes an observer from the notification list.
   *
   * @param listener The observer to remove.
   */
  public static void unregisterListener(NotificationListener listener) {
    listeners.remove(listener);
  }

  /**
   * Notifies listeners when an order is ready.
   *
   * @param order The order that is ready.
   */
  public static void notifyOrderReady(Order order) {
    for (NotificationListener listener : listeners) {
      listener.onOrderReady(order);
    }
  }

  /**
   * Notifies listeners when an order is placed.
   *
   * @param order The order that has been placed.
   */
  public static void notifyOrderPlaced(Order order) {
    for (NotificationListener listener : listeners) {
      listener.onOrderPlaced(order);
    }
  }

  /**
   * Notifies listeners when an order is delivered.
   *
   * @param order The order that has been delivered.
   */
  public static void notifyOrderDelivered(Order order) {
    for (NotificationListener listener : listeners) {
      listener.onOrderDelivered(order);
    }
  }
}


/**
 * The interface that any listener interested in receiving notifications must implement.
 */
interface NotificationListener {
  void onOrderReady(Order order);

  void onOrderPlaced(Order order);

  void onOrderDelivered(Order order);
}
