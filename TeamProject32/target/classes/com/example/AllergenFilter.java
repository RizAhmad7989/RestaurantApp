package com.example;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;


/** 

 * @author Blue
 *
 */
public class AllergenFilter implements Initializable {
  private ObservableList<MenuItem> menuItems;
  private FilteredList<MenuItem> filteredItems;
  
  @FXML
  public ToggleButton Btn1;
  
  @FXML
  public ToggleButton Btn2;
  
  @FXML
  public ToggleButton Btn3;
  
  @FXML
  public ToggleButton Btn4;
  
  @FXML
  public ToggleButton Btn5;
  
  @FXML
  public ToggleButton Btn6;
  
  @FXML
  public ToggleButton Btn7;
  
  @FXML
  public ToggleButton Btn8;
  
  @FXML
  public ToggleButton Btn9;
  
  @FXML
  public ToggleButton Btn10;
  
  @FXML
  public ToggleButton Btn11;
  
  @FXML
  public ToggleButton Btn12;
  
  @FXML
  public ToggleButton Btn13;
  
  @FXML
  public ToggleButton Btn14;
  
  @FXML
  private Button backBtn;
  
  @FXML
  private Button applyBtn;
  
  @FXML
  private Button clearBtn;
  
  private Stage stage;
  
  private appView aV;
  
  public ToggleButton[] allergenBtns = new ToggleButton[14]; //array holding the allergen buttons.

  private ArrayList<String> choices; 
  /**
   * arraylist to hold the allergens selected by the user at a given time.
   */
  private static String[] allergenList = { 
      "crustaceans", "peanuts", "eggs", "fish", "nuts", "gluten", "sulphites",
      "celery", "soybeans", "dairy", "molluscs", "mustard", "sesame", "lupin"};
  private boolean selectionMade;
  private final String DEFAULT_QUERY = 
      "SELECT itemname, price, allergens, calories, type, ingredients FROM public.menu_item;";

  public AllergenFilter() {
    this.choices = new ArrayList<String>();
    this.selectionMade = false;
  }

    /**
     * Data passed from the appView stage.

     * @param stage allergenFilter stage.
     * @param aV active instance of appView.
     */
  public void initData(Stage stage, appView aV) {
    this.stage=stage;
    this.aV=aV;
  }
  
  @Override
  public void initialize(URL arg0, ResourceBundle arg1) {
    initBtnsArray(); //initialises values on the page load.
  }
  
  public boolean getSelectionMade() {
    return selectionMade;
  }
  
  /**
   * When btn clicked, get the selected choices and close the filter.

   * @param event at a click.
   * @throws IOException if there is no query.
   */ 
  @FXML
  public void applyFilter(ActionEvent event) throws IOException {
    choices = getSelection();
    if (getSelectionMade() == true) {
      aV.setCurrentQuery(getQuery()); //if allergens applied, update the current query to match.
      aV.resetMenu();
    } else {
      aV.setCurrentQuery(DEFAULT_QUERY);
    }
    closeFilter();
  }

  /** Builds an SQL query from the list of selected allergens.
   * Searches for given substrings within the string representing allergens.

   * @return string SQL query
   */
  public String getQuery() {
    String query = "SELECT itemname, price, "
         + "allergens, calories, type, ingredients FROM public.menu_item " 
         + "WHERE ";
    if (choices.size() == 1) {
      query = query + "LOWER(allergens) NOT LIKE '%" + choices.get(choices.size() - 1) + "%';";
    } else if (choices.isEmpty()) {
      return DEFAULT_QUERY;
    } else {
      for (int i = 0; i < choices.size() - 1; i++) { //exclude the last element
        query = query + "LOWER(allergens) NOT LIKE '%" + choices.get(i) + "%' AND ";
      }
      query = query + "LOWER(allergens) NOT LIKE '%" + choices.get(choices.size() - 1) + "%';";
    }
    return query;
  }
  
  /** Checks which allergens have been selected and 
   * adds the chosen ones to an array List representing user choice.

   * @return choices - an arraylist containing string representation of every selected allergen.
   */
  public ArrayList<String> getSelection() {
    choices = new ArrayList<String>();
    for (int i = 0; i < allergenBtns.length; i++) {
      if (allergenBtns[i].isSelected()) {
        //System.out.println(allergenList[i] + " selected");
        choices.add(allergenList[i]);
      }
    }
    //below code for debugging purposes
    if (choices.isEmpty()) {
      System.out.println("No selection made");
      selectionMade = false;
    } else {
      for (int j = 0; j < choices.size(); j++) {
        System.out.println(choices.get(j));
      }
      selectionMade = true;
    }
    return choices;
  }
  
  /** clearSelection method.
   * Clears the users' chosen selection and resets the buttons to represent this.

   * @param event when clicked.
   * @throws IOException if there is insufficient data.
   */
  
  @FXML
  public void clearSelection(ActionEvent event) throws IOException {
    for (int i = 0; i < allergenBtns.length; i++) {
      //System.out.println("Btn"+(i+1)+" = "+allergenBtns[i].isSelected());
      allergenBtns[i].setSelected(false);
    }
    selectionMade = false;
    aV.setCurrentQuery(DEFAULT_QUERY);
    aV.setTempQuery(DEFAULT_QUERY);
    aV.resetMenu();
  }
  
  // Closes the second stage (Allergen Filter page) without closing the main stage (menu window).
  public void closeFilter() {
    stage.close();
  }
   
  // When back button clicked, closes the filter without changing the user's current selection.
  @FXML
  public void backClicked(ActionEvent event) throws IOException {
    closeFilter();
  }
    
  //Initialises array containing the 14 toggle button names.
    
  private void initBtnsArray() {
    allergenBtns[0] = Btn1;
    allergenBtns[1] = Btn2;
    allergenBtns[2] = Btn3;
    allergenBtns[3] = Btn4;
    allergenBtns[4] = Btn5;
    allergenBtns[5] = Btn6;
    allergenBtns[6] = Btn7;
    allergenBtns[7] = Btn8;
    allergenBtns[8] = Btn9;
    allergenBtns[9] = Btn10;
    allergenBtns[10] = Btn11;
    allergenBtns[11] = Btn12;
    allergenBtns[12] = Btn13;
    allergenBtns[13] = Btn14;
  }
}
