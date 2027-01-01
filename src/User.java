// Stores the login details shared by staff.
public class User {
    private String userId;
    private String name;
    private String username;
    private String password;
    private boolean loggedIn;

    // Initializes User.
    public User(String userId, String name, String username, String password) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
    }

    // Returns the user id.
    public String getUserId() { return userId; }

    // Returns the name.
    public String getName() { return name; }

    // Returns the username.
    public String getUsername() { return username; }

    // Checks the staff login.
    public boolean login() {
        return loggedIn;
    }

    // Checks the staff login.
    public boolean login(String username, String password) {
        if (username == null || password == null) {
            loggedIn = false;
            return false;
        }
        loggedIn = this.username.equalsIgnoreCase(username.trim()) && this.password.equals(password);
        return login();
    }

    // Ends the current staff session.
    public void logout() {
        loggedIn = false;
    }

    // Identifies the account type.
    public String getRole() {
        return "User";
    }

    // Shows identifying details.
    public String displayInfo() {
        return getName() + " (" + getUserId() + ")";
    }
}
