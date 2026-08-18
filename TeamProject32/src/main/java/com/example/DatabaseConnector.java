package com.example;

import org.postgresql.ds.PGSimpleDataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Provides database connectivity to a PostgreSQL database instance. This class encapsulates the
 * details for connecting to a database including the URL, user credentials, and the mechanism for
 * establishing a connection. It relies on the PostgreSQL JDBC DataSource for connection pooling.
 *
 * @author Sam
 */
public class DatabaseConnector {

  /**
   * The JDBC URL of the PostgreSQL database. This URL includes the database server location, port,
   * and the database name, along with the parameter for SSL mode set to 'verify-full' for secure
   * connections.
   */
  private static final String URL =
      "jdbc:postgresql://numb-orca-8654.7tc.aws-eu-central-1.cockroachlabs.cloud:26257/"
          + "defaultdb?sslmode=verify-full";

  /**
   * The username for authentication with the PostgreSQL database.
   */
  private static final String USER = "sam";

  /**
   * The password for authentication with the PostgreSQL database.
   */
  private static final String PASSWORD = "kpy-PrnTR-p9Kj73kt8mnQ";

  /**
   * Establishes a connection to the PostgreSQL database using the provided URL, username, and
   * password. This method configures and returns a {@link Connection} object that can be used for
   * executing SQL statements against the database.
   *
   * @return A {@link Connection} to the PostgreSQL database.
   * @throws SQLException If there is an error establishing the connection.
   */
  public static Connection getConnection() throws SQLException {
    PGSimpleDataSource ds = new PGSimpleDataSource();
    ds.setUrl(URL);
    ds.setUser(USER);
    ds.setPassword(PASSWORD);
    return ds.getConnection();
  }
}
