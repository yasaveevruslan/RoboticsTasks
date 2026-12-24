package RoboSimJava.function;

import RoboSimJava.Main;

import java.sql.*;

public final class Database {

    private static final String URL =
            "jdbc:mysql://localhost:3306/TaskManager"
                    + "?useUnicode=true&characterEncoding=utf8"
                    + "&useSSL=false"
                    + "&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=Europe/Moscow";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static User checkLogin(String login, String password) throws SQLException {
        String sql = "SELECT id, name, surname, login, password, role, image "
                + "FROM `user` WHERE login = ? AND password = ?";

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setName(rs.getString("name"));
                    u.setSurname(rs.getString("surname"));
                    u.setLogin(rs.getString("login"));
                    u.setPassword(rs.getString("password"));
                    u.setRole(rs.getString("role"));
                    u.setImage(rs.getString("image"));
                    return u;
                }
            }
        }
        return null;
    }

    public static void updateUserProfile(int id, String name, String surname, String image)
            throws SQLException {
        String sql = "UPDATE `user` SET name = ?, surname = ?, image = ? WHERE id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, surname);
            ps.setString(3, image);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

}
