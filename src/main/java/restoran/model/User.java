package restoran.model;

public abstract class User {
    private int id;
    private String nama, username, password, email, noHp;

    public User(int id, String nama, String username, String password,
                String email, String noHp) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.email = email;
        this.noHp = noHp;
    }

    public abstract String getRole();

    public int getId() { return id; }
    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank())
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        this.nama = nama;
    }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
    
    public String getPasswordHash() {
        return password;
    }

    public void setPasswordHash(String passwordHash) {
        this.password = passwordHash;
    }
}
