package com.example;

/**
 * This class represents a user in the system.
 */
public class User {
  private String staff_ID;
  private String name;
  private String password;
  private UserType userType;

  /**
   * Constructs a new User object with the following parameters.
   *
   * @param staff_ID
   * @param name
   * @param password
   * @param userType
   */
  public User(String staff_ID, String name, String password, UserType userType) {
    this.staff_ID = staff_ID;
    this.name = name;
    this.password = password;
    this.userType = userType;
  }

  public String getStaff_ID() {
    return staff_ID;
  }

  public void setStaff_ID(String staff_ID) {
    this.staff_ID = staff_ID;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public UserType getUserType() {
    return userType;
  }

  public void setUserType(UserType userType) {
    this.userType = userType;
  }

}
