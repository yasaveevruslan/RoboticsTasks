package RoboSimJava;

import RoboSimJava.pages.CalendarPanel;
import RoboSimJava.pages.LoginFrame;
import RoboSimJava.pages.MainPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Window extends JFrame {

    private static JPanel headerPanel, menuPanel, topPanel, contentPanel, sidebar;
    private static JButton themeButton, exitButton;
    private static JComboBox languageButton;

    private CardLayout contentCardLayout;

    private static final String[][] sections = {
            {"/icons/home.png",     "Главная", "Home", "Startseite"},
            {"/icons/calendar.png",    "Календарь", "Calendar", "Kalender"},
            {"/icons/result.png",   "Результат", "Result", "Ergebnis"},
            {"/icons/settings.png", "Настройки", "Settings", "Einstellung"}
    };

    private final Font font = new Font("Segoe UI", Font.PLAIN, 14);

    public Window() {
        initWindow();
        setVisible(true);
        initBaseUI();
    }

    private void initWindow() {
        setTitle("Основное окно");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Main.checkTheme ? Main.frameColorDark : Main.frameColorLight);
        topPanel.add(addHeader(), BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        add(createContentPanel(), BorderLayout.CENTER);

        sidebar = createCollapsibleSidebar(index -> {
            switch (index) {
                case 0 -> contentCardLayout.show(contentPanel, "HOME");
                case 1 -> contentCardLayout.show(contentPanel, "CALENDAR");
                case 2 -> contentCardLayout.show(contentPanel, "RESULT");
                case 3 -> contentCardLayout.show(contentPanel, "SETTINGS");
            }
        });
        add(sidebar, BorderLayout.WEST);
    }

    private JPanel addHeader() {
        headerPanel = new JPanel();
        menuPanel = new JPanel();

        headerPanel.setBackground(Main.checkTheme ? Main.frameColorDark : Main.frameColorLight);
        menuPanel.setBackground(Main.checkTheme ? Main.frameColorDark : Main.frameColorLight);

        menuPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        menuPanel.setOpaque(false);

        String[] themeName = {"Тема", "Theme", "Betreff"};
        themeButton = new JButton(themeName[Main.indexLanguage]);
        themeButton.setFont(font);
        themeButton.setFocusPainted(false);
        themeButton.setBackground(Main.checkTheme ? Main.buttonColorDark : Main.buttonColorLight);
        themeButton.setForeground(Main.checkTheme ? Main.textColorDark : Main.textColorLight);
        menuPanel.add(themeButton);

        themeButton.addActionListener(e -> {
            Main.checkTheme = !Main.checkTheme;
            changeColorObject();
        });

        String[] language = {"ру", "en", "de"};
        languageButton = new JComboBox(language);
        languageButton.setSelectedIndex(Main.indexLanguage);
        languageButton.setFont(font);
        languageButton.setBackground(Main.checkTheme ? Main.buttonColorDark : Main.buttonColorLight);
        languageButton.setForeground(Main.checkTheme ? Main.textColorDark : Main.textColorLight);
        languageButton.setFocusable(false);
        menuPanel.add(languageButton);

        languageButton.addActionListener(e -> {
            Main.indexLanguage = languageButton.getSelectedIndex();
            changeLanguage(languageButton.getSelectedIndex());
        });

        String[] exitName = {"Выход", "Exit", "exet"};
        exitButton = new JButton(exitName[Main.indexLanguage]);
        exitButton.setFont(font);
        exitButton.setFocusPainted(false);
        exitButton.setBackground(Main.checkTheme ? Main.buttonColorDark : Main.buttonColorLight);
        exitButton.setForeground(Main.checkTheme ? Main.textColorDark : Main.textColorLight);
        menuPanel.add(exitButton);

        exitButton.addActionListener(e -> {
            handleWindowExiting();
        });

        headerPanel.add(menuPanel);


        return headerPanel;
    }


    private void initBaseUI() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClosing();
            }
        });
    }

    protected void handleWindowClosing() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Точно хотите закрыть?",
                "Закрыть",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    protected void handleWindowExiting() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Точно хотите выйти?",
                "Выйти",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            Main.isAuth = false;
            Main.idUser = -1;
            this.dispose();

            new LoginFrame().setVisible(true);
        }
    }


    private JPanel createCollapsibleSidebar(java.util.function.IntConsumer onSectionClick) {

        final Color bgColor    = Main.checkTheme ? Main.frameColorDark  : Main.frameColorLight;
        final Color textColor  = Main.checkTheme ? Main.textColorDark   : Main.textColorLight;
        final Color hoverColor = Main.checkTheme
                ? new Color(80, 80, 80)
                : new Color(220, 220, 220);

        final Font fontItem = new Font("Segoe UI", Font.PLAIN, 22);
        final int WIDTH_EXPANDED  = 220;
        final int WIDTH_COLLAPSED = 56;
        final int ICON_SIZE       = 22;

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(bgColor);
        sidebar.setPreferredSize(new Dimension(WIDTH_EXPANDED, 0));
        sidebar.setMinimumSize(new Dimension(WIDTH_COLLAPSED, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1,
                Main.checkTheme ? new Color(60, 60, 60) : new Color(200, 200, 200)));

        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(bgColor);
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));


        java.util.List<JLabel> textLabels = new java.util.ArrayList<>();

        java.util.List<JPanel> itemPanels = new java.util.ArrayList<>();
        final int[] activeIndex = {0};

        for (int i = 0; i < sections.length; i++) {
            final int index = i;
            final String iconPath = sections[i][0];
            final String title    = sections[i][1 + Main.indexLanguage];

            JPanel item = new JPanel(new BorderLayout(12, 0));
            item.setBackground(bgColor);
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            item.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 12));
            item.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel iconLabel = new JLabel(loadIcon(iconPath, ICON_SIZE));
            iconLabel.setPreferredSize(new Dimension(ICON_SIZE, ICON_SIZE));
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

            JLabel textLabel = new JLabel(title);
            textLabel.setFont(fontItem);
            textLabel.setForeground(textColor);

            item.add(iconLabel, BorderLayout.WEST);
            item.add(textLabel, BorderLayout.CENTER);
            itemPanels.add(item);

            item.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (onSectionClick != null) onSectionClick.accept(index);
                    for (JPanel p : itemPanels) p.setBackground(bgColor);
                    item.setBackground(Main.checkTheme ? new Color(90, 90, 90) : new Color(210, 210, 210));
                    activeIndex[0] = index;

                    if (onSectionClick != null) onSectionClick.accept(index);
                }
                @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                    item.setBackground(hoverColor);
                    if (activeIndex[0] != index) item.setBackground(hoverColor);
                }
                @Override public void mouseExited(java.awt.event.MouseEvent e) {
                    item.setBackground(bgColor);
                    if (activeIndex[0] != index) item.setBackground(bgColor);
                }
            });

            textLabels.add(textLabel);
            itemsPanel.add(item);
            itemsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        itemsPanel.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(bgColor);
        sidebar.add(scroll, BorderLayout.CENTER);

        final ImageIcon menuOpen  = loadIcon("/icons/menu.png", 22);
        final ImageIcon menuClose = loadIcon("/icons/menu.png", 22); // замените на menu_collapsed.png при наличии

        JPanel togglePanel = new JPanel(new BorderLayout(12, 0));
        togglePanel.setBackground(bgColor);
        togglePanel.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 12));
        togglePanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel menuIconLabel = new JLabel(menuOpen);
        menuIconLabel.setPreferredSize(new Dimension(22, 22));
        menuIconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        String[] menuName = {"Меню", "Menu", "Mener"};
        JLabel menuTextLabel = new JLabel(menuName[Main.indexLanguage]);
        menuTextLabel.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        menuTextLabel.setForeground(textColor);

        togglePanel.add(menuIconLabel, BorderLayout.WEST);
        togglePanel.add(menuTextLabel, BorderLayout.CENTER);

        final boolean[] collapsed = {false};

        togglePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                collapsed[0] = !collapsed[0];

                menuIconLabel.setIcon(collapsed[0] ? menuClose : menuOpen);

                menuTextLabel.setVisible(!collapsed[0]);

                for (JLabel t : textLabels) t.setVisible(!collapsed[0]);

                for (Component c : itemsPanel.getComponents()) {
                    if (c instanceof JPanel) {
                        ((JPanel) c).setBorder(BorderFactory.createEmptyBorder(
                                0, collapsed[0] ? 14 : 16, 0, 12));
                    }
                }

                togglePanel.setBorder(BorderFactory.createEmptyBorder(
                        8, collapsed[0] ? 17 : 16, 8, 12));

                int target = collapsed[0] ? WIDTH_COLLAPSED : WIDTH_EXPANDED;
                final int startWidth = sidebar.getWidth();
                final long duration = 150;
                final long startTime = System.currentTimeMillis();

                javax.swing.Timer timer = new javax.swing.Timer(10, null);
                timer.addActionListener(ev -> {
                    long elapsed = System.currentTimeMillis() - startTime;
                    double t = Math.min(1.0, (double) elapsed / duration);
                    int w = (int) (startWidth + (target - startWidth) * t);
                    sidebar.setPreferredSize(new Dimension(w, sidebar.getHeight()));
                    sidebar.getParent().revalidate();
                    sidebar.getParent().repaint();
                    if (t >= 1.0) ((javax.swing.Timer) ev.getSource()).stop();
                });
                timer.start();
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                togglePanel.setBackground(hoverColor);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                togglePanel.setBackground(bgColor);
            }
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(bgColor);
        topBar.add(togglePanel, BorderLayout.CENTER);
        sidebar.add(topBar, BorderLayout.NORTH);

        return sidebar;
    }


    private JPanel createContentPanel() {
        contentCardLayout = new CardLayout();
        contentPanel = new JPanel(contentCardLayout);
        contentPanel.setBackground(Main.checkTheme ? Main.frameColorDark : Main.frameColorLight);

        contentPanel.add(createMainPanel(),      "HOME");
        contentPanel.add(createCalendarPanel(), "CALENDAR");
        contentPanel.add(createStubPanel("Результат",       "Содержимое раздела «Результат»"),       "RESULT");
        contentPanel.add(createStubPanel("Настройки",    "Содержимое раздела «Настройки»"),    "SETTINGS");

        return contentPanel;
    }

    private JPanel createStubPanel(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Main.checkTheme ? Main.frameColorDark : Main.frameColorLight);

        JLabel header = new JLabel(title, SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(Main.checkTheme ? Main.textColorDark : Main.textColorLight);

        JLabel sub = new JLabel(subtitle, SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(Main.checkTheme ? Main.textColorDark : Main.textColorLight);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(p.getBackground());
        header.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(Box.createVerticalGlue());
        center.add(header);
        center.add(Box.createRigidArea(new Dimension(0, 8)));
        center.add(sub);
        center.add(Box.createVerticalGlue());

        p.add(center, BorderLayout.CENTER);
        return p;
    }

    private JPanel createMainPanel(){
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel(switch (Main.indexLanguage) {
            case 1  -> "Main";
            case 2  -> "Mein";
            default -> "Главная";
        });
        p.add(title, BorderLayout.NORTH);

        MainPanel panel = new MainPanel();

        p.add(panel, BorderLayout.CENTER);
        return p;
    }

    private JPanel createCalendarPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel(switch (Main.indexLanguage) {
            case 1  -> "Calendar";
            case 2  -> "Kalender";
            default -> "Календарь";
        });
        p.add(title, BorderLayout.NORTH);

        CalendarPanel calendar = new CalendarPanel();
        calendar.setOnDateSelected(date -> {
            System.out.println("Выбрана дата: " + date);
        });
        p.add(calendar, BorderLayout.CENTER);

        JPanel events = new JPanel(new BorderLayout());
        events.setPreferredSize(new Dimension(260, 0));
        JLabel eventsTitle = new JLabel("События дня");
        events.add(eventsTitle, BorderLayout.NORTH);
        p.add(events, BorderLayout.EAST);

        return p;
    }


    private ImageIcon loadIcon(String path, int size) {
        java.net.URL url = getClass().getResource(path);
        if (url == null) {
            System.err.println("Иконка не найдена: " + path);
            return null;
        }
        ImageIcon raw = new ImageIcon(url);
        Image scaled = raw.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private void changeLanguage(int index) {
        languageButton.setSelectedIndex(Main.indexLanguage);
        getContentPane().removeAll();
        initWindow();
        revalidate();
        repaint();
    }

    private void changeColorObject() {
        getContentPane().removeAll();
        initWindow();
        revalidate();
        repaint();
    }
}
