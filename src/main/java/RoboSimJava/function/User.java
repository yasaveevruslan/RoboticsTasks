package RoboSimJava.function;

public class User {
    private int id;
    private String name;
    private String surname;
    private String login;
    private String password;
    private String role;   // "superadmin" / "admin" / "user"
    private String image;  // путь/URL или null

    // геттеры/сеттеры — как в прошлом ответе
    public int getId() { return id; }
    public String getName() { return name; }
    public String getSurname() { return surname; }
    public String getLogin() { return login; }
    public String getRole() { return role; }
    public String getImage() { return image; }
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setSurname(String s) { this.surname = s; }
    public void setLogin(String l) { this.login = l; }
    public void setPassword(String p) { this.password = p; }
    public void setRole(String r) { this.role = r; }
    public void setImage(String i) { this.image = i; }

    public String getFullName() {
        return (name == null ? "" : name) + " " + (surname == null ? "" : surname);
    }

    public String getRoleLabel() {
        return switch (role) {
            case "superadmin" -> "Суперадмин";
            case "admin"      -> "Администратор";
            default           -> "Пользователь";
        };
    }
}