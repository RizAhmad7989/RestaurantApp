import org.junit.Assert;
import org.junit.Test;
import com.example.UserType;
import com.example.User;
public class UserTest {

	@Test
	public void testConstructorAndGetters() {
		UserType userType = UserType.MANAGER;

		// Create a User object
		User user = new User("JB987", "Joe Bloggs", "P4$$W0rd", userType);

		// Test the getters
		Assert.assertEquals("JB987", user.getStaff_ID());
		Assert.assertEquals("Joe Bloggs", user.getName());
		Assert.assertEquals("P4$$W0rd", user.getPassword());
		Assert.assertEquals(userType, user.getUserType());
	}

	@Test
	public void testSetters() {
		// Create a User object
		User user = new User("JB987", "Joe Bloggs", "P4$$W0rd", UserType.MANAGER);

		// Test setters by updating fields
		user.setStaff_ID("MB654");
		user.setName("Martin Byrd");
		user.setPassword("#N4v4RR0");
		user.setUserType(UserType.WAITER);

		// Test getters after updates
		Assert.assertEquals("MB654", user.getStaff_ID());
		Assert.assertEquals("Martin Byrd", user.getName());
		Assert.assertEquals("#N4v4RR0", user.getPassword());
		Assert.assertEquals(UserType.WAITER, user.getUserType());

	}

}
