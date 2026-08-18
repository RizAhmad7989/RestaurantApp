package com.example;

import java.util.ArrayList;
import java.util.List;

/**
 * Constructs a notification with a message.

 * @Author Oliver Cuff
 *
 */

public class Notification{
  private String message;


  public Notification(String message) {
    this.message = message;
  }

  /**
   * Gets the notification message.

   * @return the notification message.
   */
  public String getMessage() {
    return message;
  }
}

