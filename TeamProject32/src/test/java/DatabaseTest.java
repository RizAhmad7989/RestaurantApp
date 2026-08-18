import com.example.DatabaseConnector;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseTest {

    private DatabaseConnector databaseConnector;

    @Test
    public void testGetConnection() throws Exception {
        Connection connection = DatabaseConnector.getConnection();
        assertNotNull(connection, "The connection should not be null");
        Statement statement = connection.createStatement();
        boolean isExecuted = statement.execute("SELECT 1");
        assertTrue(isExecuted, "Should be able to execute a query");
    }

    @Test
    public void testWriteToDatabase() throws Exception {
        try (Connection connection = DatabaseConnector.getConnection()) {
            Statement statement = connection.createStatement();
            statement.execute("CREATE TABLE IF NOT EXISTS test_table (id SERIAL PRIMARY KEY, test_column VARCHAR(255))");
            int rowsAffected = statement.executeUpdate("INSERT INTO test_table (test_column) VALUES ('testValue')");
            assertEquals(1, rowsAffected, "One row should have been inserted");

            statement.execute("DROP TABLE IF EXISTS test_table");
        }
    }


}
