package RoboSimJava;

import RoboSimJava.function.Database;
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

    private String currentSection = "HOME";
    private static final int AVATAR_SIZE = 64; // ← размер аватара, меняйте здесь

    private JLabel profileAvatarLabel;
    private JLabel profileNameLabel;
    private JLabel profileRoleLabel;
    private JButton profileEditButton;
    private ImageIcon profileAvatarIcon;

    private static final String[][] sections = {
            {"/icons/home.png", "Главная", "Home", "Startseite"},
            {"/icons/calendar.png", "Календарь", "Calendar", "Kalender"},
            {"/icons/result.png", "Результат", "Result", "Ergebnis"},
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

        topPanel.add(createProfileBlock(), BorderLayout.WEST);  // ← профиль слева
        topPanel.add(addHeader(), BorderLayout.EAST);          // шапка справа

        add(topPanel, BorderLayout.NORTH);

        add(createContentPanel(), BorderLayout.CENTER);

        sidebar = createCollapsibleSidebar(index -> {
            switch (index) {
                case 0 -> contentCardLayout.show(contentPanel, "HOME");
                case 1 -> contentCardLayout.show(contentPanel, "CALENDAR");
                case 2 -> contentCardLayout.show(contentPanel, "RESULT");
                case 3 -> contentCardLayout.show(contentPanel, "SETTINGS");
            }
            currentSection = switch (index) {
                case 0 -> "HOME";
                case 1 -> "CALENDAR";
                case 2 -> "RESULT";
                case 3 -> "SETTINGS";
                default -> "HOME";
            };
            contentCardLayout.show(contentPanel, currentSection);
        });
        add(sidebar, BorderLayout.WEST);
        contentCardLayout.show(contentPanel, currentSection);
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
            this.dispose();

            new LoginFrame().setVisible(true);
        }
    }


    private JPanel createCollapsibleSidebar(java.util.function.IntConsumer onSectionClick) {

        final Color bgColor = Main.checkTheme ? Main.frameColorDark : Main.frameColorLight;
        final Color textColor = Main.checkTheme ? Main.textColorDark : Main.textColorLight;
        final Color hoverColor = Main.checkTheme
                ? new Color(80, 80, 80)
                : new Color(220, 220, 220);

        final Font fontItem = new Font("Segoe UI", Font.PLAIN, 22);
        final int WIDTH_EXPANDED = 220;
        final int WIDTH_COLLAPSED = 56;
        final int ICON_SIZE = 22;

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
            final String title = sections[i][1 + Main.indexLanguage];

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
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (onSectionClick != null) onSectionClick.accept(index);
                    for (JPanel p : itemPanels) p.setBackground(bgColor);
                    item.setBackground(Main.checkTheme ? new Color(90, 90, 90) : new Color(210, 210, 210));
                    activeIndex[0] = index;

                    if (onSectionClick != null) onSectionClick.accept(index);
                }

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    item.setBackground(hoverColor);
                    if (activeIndex[0] != index) item.setBackground(hoverColor);
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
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

        final ImageIcon menuOpen = loadIcon("/icons/menu.png", 22);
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
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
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

        contentPanel.add(createMainPanel(), "HOME");
        contentPanel.add(createCalendarPanel(), "CALENDAR");
        contentPanel.add(createStubPanel("Результат", "Содержимое раздела «Результат»"), "RESULT");
        contentPanel.add(createStubPanel("Настройки", "Содержимое раздела «Настройки»"), "SETTINGS");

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

    private JPanel createMainPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel(switch (Main.indexLanguage) {
            case 1 -> "Main";
            case 2 -> "Mein";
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
            case 1 -> "Calendar";
            case 2 -> "Kalender";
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
        Main.indexLanguage = index;
        currentSection = detectCurrentSection();
        rebuild();
    }

    private void changeColorObject() {
        currentSection = detectCurrentSection();
        rebuild();
    }

    private void rebuild() {
        getContentPane().removeAll();
        initWindow();
        revalidate();
        repaint();
    }

    private String detectCurrentSection() {
        for (int i = 0; i < contentPanel.getComponentCount(); i++) {
            Component c = contentPanel.getComponent(i);
            if (c.isVisible()) {
                // имя карточки = имя, под которым добавляли
                return switch (i) {
                    case 0 -> "HOME";
                    case 1 -> "CALENDAR";
                    case 2 -> "RESULT";
                    case 3 -> "SETTINGS";
                    default -> "HOME";
                };
            }
        }
        return currentSection;
    }

    private JPanel createProfileBlock() {
        final Color bgColor   = Main.checkTheme ? Main.frameColorDark  : Main.frameColorLight;
        final Color textColor = Main.checkTheme ? Main.textColorDark   : Main.textColorLight;

        JPanel block = new JPanel(new BorderLayout(12, 0));
        block.setBackground(bgColor);
        block.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        profileAvatarIcon = loadAvatar(Main.currentUser == null ? null : Main.currentUser.getImage());

        profileAvatarLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int w = getWidth();
                int h = getHeight();
                int d = Math.min(w, h);          // диаметр = меньшая сторона
                int x = (w - d) / 2;
                int y = (h - d) / 2;

                if (profileAvatarIcon != null) {
                    // Круглая обрезка
                    java.awt.Shape oldClip = g2.getClip();
                    g2.setClip(new java.awt.geom.Ellipse2D.Float(x, y, d, d));

                    // «cover»-масштабирование: картинка заполняет круг без искажений
                    Image img = profileAvatarIcon.getImage();
                    int imgW = img.getWidth(null);
                    int imgH = img.getHeight(null);
                    if (imgW > 0 && imgH > 0) {
                        double scale = Math.max((double) d / imgW, (double) d / imgH);
                        int drawW = (int) Math.ceil(imgW * scale);
                        int drawH = (int) Math.ceil(imgH * scale);
                        int drawX = x + (d - drawW) / 2;
                        int drawY = y + (d - drawH) / 2;
                        g2.drawImage(img, drawX, drawY, drawW, drawH, null);
                    }
                    g2.setClip(oldClip);
                } else {
                    // Заглушка: круг + первая буква
                    g2.setColor(Main.checkTheme ? new Color(90, 90, 90)
                            : new Color(210, 210, 210));
                    g2.fillOval(x, y, d, d);
                    g2.setColor(textColor);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(16, d / 3)));
                    String initial = (Main.currentUser != null
                            && Main.currentUser.getName() != null
                            && !Main.currentUser.getName().isEmpty())
                            ? Main.currentUser.getName().substring(0, 1).toUpperCase()
                            : "?";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(initial,
                            x + (d - fm.stringWidth(initial)) / 2,
                            y + (d + fm.getAscent() - fm.getDescent()) / 2);
                }

                // Тонкая обводка круга (по желанию — чтобы аватар «читался» на любом фоне)
                g2.setColor(Main.checkTheme ? new Color(70, 70, 70) : new Color(190, 190, 190));
                g2.drawOval(x, y, d - 1, d - 1);

                g2.dispose();
            }
        };
        profileAvatarLabel.setOpaque(false);
        profileAvatarLabel.setPreferredSize(new Dimension(AVATAR_SIZE, AVATAR_SIZE));
        profileAvatarLabel.setMinimumSize(new Dimension(AVATAR_SIZE, AVATAR_SIZE));
        profileAvatarLabel.setMaximumSize(new Dimension(AVATAR_SIZE, AVATAR_SIZE));
        profileAvatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        profileAvatarLabel.setVerticalAlignment(SwingConstants.CENTER);

        // Оборачиваем в панель, чтобы BorderLayout не растягивал аватар
        JPanel avatarWrap = new JPanel(new BorderLayout());
        avatarWrap.setBackground(bgColor);
        avatarWrap.setPreferredSize(new Dimension(AVATAR_SIZE, AVATAR_SIZE));
        avatarWrap.setMaximumSize(new Dimension(AVATAR_SIZE, AVATAR_SIZE));
        avatarWrap.setMinimumSize(new Dimension(AVATAR_SIZE, AVATAR_SIZE));
        avatarWrap.add(profileAvatarLabel, BorderLayout.CENTER);
        block.add(avatarWrap, BorderLayout.WEST);

        // --- ФИ + роль + кнопка ---
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        profileNameLabel = new JLabel(Main.currentUser == null
                ? "—" : Main.currentUser.getFullName());
        profileNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        profileNameLabel.setForeground(textColor);
        profileNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        profileRoleLabel = new JLabel(Main.currentUser == null
                ? "" : Main.currentUser.getRoleLabel());
        profileRoleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        profileRoleLabel.setForeground(Main.checkTheme
                ? new Color(170, 170, 170) : new Color(110, 110, 110));
        profileRoleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        profileEditButton = new JButton(switch (Main.indexLanguage) {
            case 1  -> "Edit";
            case 2  -> "Bearbeiten";
            default -> "Редактировать";
        });
        profileEditButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        profileEditButton.setFocusPainted(false);
        profileEditButton.setBackground(Main.checkTheme
                ? Main.buttonColorDark : Main.buttonColorLight);
        profileEditButton.setForeground(textColor);
        profileEditButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileEditButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        profileEditButton.addActionListener(e -> openProfileEditor());

        textPanel.add(profileNameLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 2)));
        textPanel.add(profileRoleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        textPanel.add(profileEditButton);

        block.add(textPanel, BorderLayout.CENTER);
        return block;
    }

    private ImageIcon loadAvatar(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) return null;
        try {
            java.net.URL url = getClass().getResource(imagePath);
            if (url != null) return new ImageIcon(url);
            java.io.File f = new java.io.File(imagePath);
            if (f.exists()) return new ImageIcon(f.getAbsolutePath());
        } catch (Exception ex) {
            System.err.println("Не удалось загрузить аватар: " + imagePath
                    + " — " + ex.getMessage());
        }
        return null;
    }

    private void updateProfileUI() {
        if (Main.currentUser == null) return;

        if (profileNameLabel != null) {
            profileNameLabel.setText(Main.currentUser.getFullName());
        }
        if (profileRoleLabel != null) {
            profileRoleLabel.setText(Main.currentUser.getRoleLabel());
        }
        if (profileAvatarLabel != null) {
            profileAvatarIcon = loadAvatar(Main.currentUser.getImage());
            profileAvatarLabel.repaint();
        }
    }

    private void openProfileEditor() {
        if (Main.currentUser == null) return;

        final Color bg    = Main.checkTheme ? Main.frameColorDark  : Main.frameColorLight;
        final Color text  = Main.checkTheme ? Main.textColorDark   : Main.textColorLight;
        final Color btnBg = Main.checkTheme ? Main.buttonColorDark : Main.buttonColorLight;

        JDialog dlg = new JDialog(this, "Редактирование профиля", true);
        dlg.setSize(400, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(bg);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(bg);
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField    = new JTextField(Main.currentUser.getName(), 20);
        JTextField surnameField = new JTextField(Main.currentUser.getSurname(), 20);

        final String[] chosenImage = {Main.currentUser.getImage()};

        JLabel preview = new JLabel();
        preview.setPreferredSize(new Dimension(80, 80));
        preview.setHorizontalAlignment(SwingConstants.CENTER);
        preview.setBorder(BorderFactory.createLineBorder(Main.checkTheme
                ? new Color(80, 80, 80) : new Color(200, 200, 200)));
        updatePreview(preview, chosenImage[0]);

        JButton chooseBtn = new JButton("Выбрать фото…");
        chooseBtn.setFocusPainted(false);
        chooseBtn.setBackground(btnBg);
        chooseBtn.setForeground(text);
        chooseBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Изображения", "png", "jpg", "jpeg", "gif"));
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                chosenImage[0] = fc.getSelectedFile().getAbsolutePath();
                updatePreview(preview, chosenImage[0]);
            }
        });

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(labeled("Имя:", text), gbc);
        gbc.gridx = 1;
        form.add(nameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(labeled("Фамилия:", text), gbc);
        gbc.gridx = 1;
        form.add(surnameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(preview, gbc);
        gbc.gridx = 1;
        form.add(chooseBtn, gbc);

        dlg.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.setBackground(bg);

        JButton cancel = new JButton("Отмена");
        cancel.setFocusPainted(false);
        cancel.setBackground(btnBg);
        cancel.setForeground(text);
        cancel.addActionListener(e -> dlg.dispose());

        JButton save = new JButton("Сохранить");
        save.setFocusPainted(false);
        save.setBackground(btnBg);
        save.setForeground(text);
        save.addActionListener(e -> {
            String newName    = nameField.getText().trim();
            String newSurname = surnameField.getText().trim();
            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Имя не может быть пустым");
                return;
            }
            try {
                Database.updateUserProfile(
                        Main.currentUser.getId(), newName, newSurname, chosenImage[0]);
                Main.currentUser.setName(newName);
                Main.currentUser.setSurname(newSurname);
                Main.currentUser.setImage(chosenImage[0]);
                updateProfileUI();
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg,
                        "Не удалось сохранить: " + ex.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttons.add(cancel);
        buttons.add(save);
        dlg.add(buttons, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    private JLabel labeled(String s, Color c) {
        JLabel l = new JLabel(s);
        l.setForeground(c);
        return l;
    }

    private void updatePreview(JLabel preview, String path) {
        ImageIcon ic = loadAvatar(path);
        if (ic == null) {
            preview.setIcon(null);
            preview.setText("нет фото");
        } else {
            Image scaled = ic.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            preview.setIcon(new ImageIcon(scaled));
            preview.setText("");
        }
    }
}
