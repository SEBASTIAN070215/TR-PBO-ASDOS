package restoran.model;

public class Admin extends User {
    public Admin(int id, String nama, String username, String password,
                 String email, String noHp) {
        super(id, nama, username, password, email, noHp);
    }

    @Override
    public String getRole() { return "ADMIN"; }
}
