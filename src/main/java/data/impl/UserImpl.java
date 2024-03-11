package data.impl;

import data.api.UserInterface;

public class UserImpl implements UserInterface {
    private String _id;
    private String login;
    private String passwordHash;
    private String role;

    public UserImpl(String _id, String login, String passwordHash, String role) {
        this._id = _id;
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getId() {
        return _id;
    }

    public void setId(String _id) {
        this._id = _id;
    }

    @Override
    public String getLogin() {
        return login;
    }

    @Override
    public void setLogin(String login) {
        this.login = login;
    }

    @Override
    public String getPasswordHash() {
        return passwordHash;
    }

    @Override
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    @Override
    public String getRole() {
        return role;
    }

    @Override
    public void setRole(String role) {
        this.role = role;
    }
}
