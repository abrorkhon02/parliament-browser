package data.api;

public interface UserInterface {
    String getLogin();
    void setLogin(String login);
    String getPasswordHash();
    void setPasswordHash(String passwordHash);
    String getRole();
    void setRole(String role);
}