package RoboSimJava.pages.components;

import javax.swing.*;
import java.awt.*;

public class SidebarPanel extends JPanel {

    public SidebarPanel() {
        initUI();
        setDoubleBuffered(true);
        setPreferredSize(new Dimension(50, 0));
        setMaximumSize(new Dimension(50, Integer.MAX_VALUE));
    }

    private void initUI() {

    }
}
