package restoran.model;

public class Member extends User {
    public Member(int id, String nama, String username, String password,
                 String email, String noHp) {
        super(id, nama, username, password, email, noHp);
    }

    @Override
    public String getRole() { return "MEMBER"; }
}
