package data.types;

public enum UserRole {
    GUEST, MANAGER, ADMIN;

    public static UserRole fromString(String roleStr) {
        switch (roleStr.toLowerCase()) {
            case "manager":
                return MANAGER;
            case "admin":
                return ADMIN;
            default:
                return GUEST;
        }
    }
}
