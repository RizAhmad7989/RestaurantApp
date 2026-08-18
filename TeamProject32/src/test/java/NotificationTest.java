import static org.junit.Assert.assertEquals;
import org.junit.Test;

import com.example.Notification;

/**
 * Test class for Notification class.
 */
public class NotificationTest {
    /**
     * @Author Oliver Cuff
     * Tests the Notification class getMessage() method.
     * Test passed when message returned by the method returns the expected message
     */
    @Test
     public void testGetMessae(){
        String message = "Test notification";
        Notification notification = new Notification(message);
        assertEquals(message, notification.getMessage());
     }
}
