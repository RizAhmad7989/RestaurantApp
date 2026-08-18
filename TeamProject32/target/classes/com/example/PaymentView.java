package com.example;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

/**
 * PaymentView class, a controller for paymentView.fxml.
 * Handles card information.

 * @author riz
 *
 */
public class PaymentView {
  private String parsedCardInfo = "";

  private String parsedCvv = "";

  private String parsedMonth = "";

  private String parsedYear = "";

  @FXML
  private Button backButton;

  @FXML
  private TextField cardNumInputField;

  @FXML
  private TextField cardExpMonth;

  @FXML
  private TextField cardExpYear;

  @FXML
  private PasswordField cardCvv;

  @FXML
  private Label cardCheckLabel;

  @FXML
  private Label paymentAmountField;

  @FXML
  private Button submitPayButton;

  private Order order;

  private OrderManager orderManager;

  private double totalPrice;

  private static Driver main = new Driver();

  public PaymentView() throws SQLException {
    Connection conn = DatabaseConnector.getConnection();
    orderManager = new OrderManager(conn);
  }

  /** Set and display the total cost of the order.

   * @param amount The total cost of the order
   */
  public void setAmountDue(double amount) {
    this.totalPrice = amount;
    paymentAmountField.setText("Amount to pay is: £" + String.format("%.2f", amount));
  }

  public void setOrder(Order order) {
    this.order = order;
  }

  /**
   * checkLuhn checks if a card number is valid.

   * @param cardNumber the card number to be checked.
   * @return true if valid, false if invalid.
   */
  static boolean checkCard(String cardNumber) {
    int cardLen = cardNumber.length();

    if (cardLen < 16) {
      return false;
    }

    int cardSum = 0;
    boolean isSecond = false;

    for (int i = cardLen - 1; i >= 0; i--) {

      int doubled = cardNumber.charAt(i) - '0';

      if (isSecond) {
        doubled *= 2; // every 2nd number has a doubled weighting
      }

      // Add two digits to handle when two-digit numbers come from doubling
      cardSum += doubled / 10;
      cardSum += doubled % 10;

      isSecond = !isSecond;
    }
    return (cardSum % 10 == 0);
  }


  @FXML
  void cardInput(KeyEvent event) {
    String cardInfo = "";

    if (parsedCardInfo.length() > 15 && !(event.getCharacter().matches("[\b]"))) {
      cardNumInputField.setText(cardInfo.replaceAll("[\\d]*", parsedCardInfo));
      cardNumInputField.setStyle("-fx-border-color : red");
    }

    if (event.getCharacter().matches("[\b]*")) {
      if (!parsedCardInfo.isEmpty()) {
        parsedCardInfo = parsedCardInfo.substring(0, parsedCardInfo.length() - 1);
        cardNumInputField.setStyle("-fx-border-color : blue");
      }

    } else if (!(event.getCharacter().matches("[\\d]*"))
        && !(event.getCharacter().matches("[\b]"))) {
      cardNumInputField.setText(cardInfo.replaceAll("[\\d]*", parsedCardInfo));
      cardNumInputField.setStyle("-fx-border-color : red");

    } else {
      if (parsedCardInfo.length() <= 15) {
        parsedCardInfo += event.getCharacter();
        cardNumInputField.setStyle("-fx-border-color : blue");
      }
    }
  }


  @FXML
  void cvvInput(KeyEvent event) {
    String cvv = "";

    if (parsedCvv.length() > 2 && !(event.getCharacter().matches("[\b]"))) {
      cardCvv.setText(cvv.replaceAll("[\\d]*", parsedCvv));
      cardCvv.setStyle("-fx-border-color : red");
    }
    if (event.getCharacter().matches("[\b]")) {
      if (!parsedCvv.isEmpty()) {
        parsedCvv = parsedCvv.substring(0, parsedCvv.length() - 1);
        cardCvv.setStyle("-fx-border-color : blue");
      }

    } else if (!(event.getCharacter().matches("[\\d]*"))
        && !(event.getCharacter().matches("[\b]"))) {
      cardCvv.setText(cvv.replaceAll("[\\d]*", parsedCvv));
      cardCvv.setStyle("-fx-border-color : red");

    } else {
      if (parsedCvv.length() <= 2) {
        parsedCvv += event.getCharacter();
        cardCvv.setStyle("-fx-border-color : blue");
      }
    }
  }


  @FXML
  void expMonthInput(KeyEvent event) {
    String month = "";

    if (parsedMonth.length() > 1 && !(event.getCharacter().matches("[\b]"))) {
      cardExpMonth.setText(month.replaceAll("[\\d]*", parsedMonth));
      cardExpMonth.setStyle("-fx-border-color : red");
    }
    if (event.getCharacter().matches("[\b]")) {
      if (!parsedMonth.isEmpty()) {
        parsedMonth = parsedMonth.substring(0, parsedMonth.length() - 1);
      }

    } else if (!(event.getCharacter().matches("[\\d]*"))
        && !(event.getCharacter().matches("[\b]"))) {
      cardExpMonth.setText(month.replaceAll("[\\d]*", parsedMonth));
      cardExpMonth.setStyle("-fx-border-color : red");

    } else {
      if (parsedMonth.length() <= 1) {
        parsedMonth += event.getCharacter();
        cardExpMonth.setStyle("-fx-border-color : blue");
      }
    }
  }

  @FXML
  void expYearInput(KeyEvent event) {
    String year = "";

    if (parsedYear.length() > 1 && !(event.getCharacter().matches("[\b]"))) {
      cardExpYear.setText(year.replaceAll("[\\d]*", parsedYear));
      cardExpYear.setStyle("-fx-border-color : red");

    } else if (event.getCharacter().matches("[\b]")) {
      if (!parsedYear.isEmpty()) {
        parsedYear = parsedYear.substring(0, parsedYear.length() - 1);
        cardExpYear.setStyle("-fx-border-color : blue");
      }

    } else if (!(event.getCharacter().matches("[\\d]*"))
        && !(event.getCharacter().matches("[\b]"))) {
      cardExpYear.setText(year.replaceAll("[\\d]*", parsedYear));
      cardExpYear.setStyle("-fx-border-color : red");

    } else {
      if (parsedYear.length() <= 1) {
        parsedYear += event.getCharacter();
        cardExpYear.setStyle("-fx-border-color : blue");
      }
    }
  }

  @FXML
  void cardSubmit(ActionEvent event) {
    if (!checkCard(parsedCardInfo)) {
      cardCheckLabel.setText("Card Invalid.");
      cardNumInputField.setStyle("-fx-border-color : red");
    }

    if (!parsedMonth.isEmpty() && Integer.parseInt(parsedMonth) > 12) {
      cardExpMonth.setStyle("-fx-border-color : red");
    }

    if (parsedMonth.length() < 2) {
      cardExpMonth.setStyle("-fx-border-color : red");
    }


    if (parsedYear.length() < 2) {
      cardExpYear.setStyle("-fx-border-color : red");
    }

    if (!parsedYear.isEmpty() && Integer.parseInt(parsedYear) < 24) {
      cardExpYear.setStyle("-fx-border-color : red");
    }

    if (parsedCvv.length() < 3) {
      cardCvv.setStyle("-fx-border-color : red");
    } else if (checkCard(parsedCardInfo)) {
      cardCheckLabel.setText("Approved!!");
      submitPayButton.setDisable(true);
      try {
        // orderManager = new OrderManager(null);
        order.setPaymentMade(true);
        orderManager.updateOrder(order);
      } catch (SQLException e) {
        e.printStackTrace();
      }
    }
  }

  @FXML
  void switchToCustomerView(ActionEvent event) throws IOException {
    if (order.isPaymentMade()) {
      main.changeScene("basketView.fxml");
    } else {
      switchToOrderConfirmationView();
    }

  }

  /** A popup for confirming the order.

   * @throws IOException if there is no information to be submitted.
   */
  public void switchToOrderConfirmationView() throws IOException {

    FXMLLoader loader = new FXMLLoader(getClass().getResource("orderConfirmedView.fxml"));
    Parent root = loader.load();

    OrderConfirmed orderConfirmedController = loader.getController();
    orderConfirmedController.setOrder(order, totalPrice);

    Scene orderConfirmedScene = new Scene(root);
    Stage stage = (Stage) cardCheckLabel.getScene().getWindow();

    stage.setWidth(stage.getWidth());
    stage.setHeight(stage.getHeight());

    stage.setScene(orderConfirmedScene);
    stage.show();
  }

}
