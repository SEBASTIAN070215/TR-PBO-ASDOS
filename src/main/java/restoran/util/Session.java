package restoran.util;

import restoran.model.User;

/** Menyimpan user yang sedang login. */
public class Session {
    private static User currentUser;

    public static void setUser(User u) { currentUser = u; }
    public static User getUser() { return currentUser; }
    public static void logout() { currentUser = null; }
}
