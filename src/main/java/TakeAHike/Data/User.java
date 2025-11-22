package TakeAHike.Data;

import java.util.Objects;

/**
 * Represents a user in the system, storing credentials and parental control information.
 * Includes user ID, username, password, password salt, and a flag for parental password access.
 */
public class User {
    private Integer id;
    private String username;
    private String password;
    private final String salt;
    private Boolean parentalPassword;

    /**
     * User constructor initialises wishlist
     */
    public User(Integer id, String username, String password,  String salt, Boolean parentalPassword) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.salt = salt;
        this.parentalPassword = parentalPassword;
    }


    // getters
    public Integer  getId() {return id;}
    public void setId(Integer id) { this.id = id;}
    public String getUsername() {return username;}
    public String getPassword() {return password;}
    public Boolean getParentalPassword() {return parentalPassword;}
    public String getSalt() {return salt;}

    // setters
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setParentalPassword(Boolean parental) { this.parentalPassword = parental; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return Objects.equals(id, other.id) &&
                Objects.equals(username, other.username) &&
                Objects.equals(password, other.password);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, password);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', password='" + password + "'}";
    }

}
