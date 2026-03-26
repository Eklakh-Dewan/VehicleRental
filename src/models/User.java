package models;

public abstract class User {
    protected String userId;
    protected String name;
    protected String email;
    protected String password;
    protected String role; // "ADMIN" or "BORROWER"

    public User(String userId, String name, String email, String password, String role) {
        this.userId   = userId;
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.role     = role;
    }

    public String getUserId()  { return userId; }
    public String getName()    { return name; }
    public String getEmail()   { return email; }
    public String getPassword(){ return password; }
    public String getRole()    { return role; }
    public void setName(String name)         { this.name = name; }
    public void setPassword(String password) { this.password = password; }
}
