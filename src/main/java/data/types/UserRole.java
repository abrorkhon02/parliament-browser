package data.types;

public enum UserRole {
    GUEST, EDITOR, ADMIN;

    public static UserRole fromString(String roleStr) {
        switch (roleStr.toLowerCase()) {
            case "editor":
                return EDITOR;
            case "admin":
                return ADMIN;
            default:
                return GUEST;
        }
    }
}
