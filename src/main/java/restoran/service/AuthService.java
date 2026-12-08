package restoran.service;

import restoran.dao.UserDAO;
import restoran.model.Member;
import restoran.model.User;
import restoran.util.PasswordUtil;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private static User currentUser;

    public User login(String username, String plainPassword) {
        if (username == null || username.isBlank() || plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Username dan password wajib diisi!");
        }
        String hashed = PasswordUtil.hash(plainPassword);
        User user = userDAO.login(username.trim(), hashed);
        if (user == null) {
            throw new IllegalArgumentException("Username atau password salah!");
        }
        currentUser = user;
        return user;
    }

    public boolean registerMember(String nama, String username, String plainPassword, String email, String noHp) {
        if (nama == null || nama.isBlank() || username == null || username.isBlank() || plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Nama, username, dan password wajib diisi!");
        }
        if (userDAO.isUsernameExist(username.trim())) {
            throw new IllegalArgumentException("Username sudah digunakan, pilih username lain!");
        }
        String hashed = PasswordUtil.hash(plainPassword);
        Member baru = new Member(0, nama.trim(), username.trim(), hashed, email.trim(), noHp.trim());
        return userDAO.insert(baru);
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }
}