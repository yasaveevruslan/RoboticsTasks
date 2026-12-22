package RoboSimJava.function;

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

    public static int[] checkLogin(String login, String password) throws SQLException {
        String sql = "SELECT id, role FROM `user` WHERE login = ? AND password = ?";

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String role = rs.getString("role");
                    int roleCode = switch (role) {
                        case "superadmin" -> 2;
                        case "admin" -> 1;
                        default -> 0;
                    };
                    return new int[]{id, roleCode};
                }
            }
        }
        return null;
    }

}
