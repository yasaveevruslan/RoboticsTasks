package RoboSimJava;

import RoboSimJava.function.Database;
import RoboSimJava.pages.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;


public class Main {

    public static boolean isAuth = false;
    public static int idUser = -1;
    public static boolean checkTheme = false;
    public static int indexLanguage = 0;

    public static final Color frameColorDark = new Color(95, 44, 105);
    public static final Color textColorDark = new Color(57, 123, 197);
    public static final Color buttonColorLight = new Color(182, 143, 190);
    public static final Color frameColorLight = new Color(194, 21, 229);
    public static final Color textColorLight = new Color(40, 63, 113);
    public static final Color buttonColorDark = new Color(131, 61, 145);


    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeLater(LoginFrame::new);
        try (Connection c = Database.getConnection()) {
            System.out.println("Подключено: " + c.getMetaData().getDatabaseProductVersion());
            System.out.println("БД: " + c.getCatalog());
        }
        int[] r = Database.checkLogin("gorr03", "12347890");
        System.out.println(r == null ? "Неверные данные" : "id=" + r[0] + ", role=" + r[1]);
    }
}