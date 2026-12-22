package RoboSimJava.pages;

import javax.swing.*;
import java.awt.*;

public class MainPanel extends JPanel {

    public MainPanel() {
        initMainPanel();
    }

    public void initMainPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel basePanel = new JPanel(new GridLayout(2, 2));
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;

        // информация о пользователе
        JPanel infoPanel = new JPanel();
        infoPanel.setMinimumSize(new Dimension(200, 200));
        infoPanel.setBackground(new Color(182, 106, 106));
        basePanel.add(infoPanel, gbc);

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 1;
        gbc.gridy = 0;

        // задачи в процессе реализации
        JPanel taskPanel = new JPanel();
        taskPanel.setMinimumSize(new Dimension(200, 200));
        taskPanel.setBackground(new Color(121, 164, 89));
        basePanel.add(taskPanel, gbc);

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 1;

        // новые задачи
        JPanel updatePanel = new JPanel();
        updatePanel.setMinimumSize(new Dimension(200, 200));
        updatePanel.setBackground(new Color(50, 158, 156));
        basePanel.add(updatePanel, gbc);

        
        gbc.gridx = 1;
        gbc.gridy = 1;

        // горячие задачи
        JPanel hotTaskPanel = new JPanel();
        hotTaskPanel.setMinimumSize(new Dimension(200, 200));
        hotTaskPanel.setBackground(new Color(44, 18, 18));
        basePanel.add(hotTaskPanel, gbc);

        add(basePanel, BorderLayout.CENTER);
    }
}
