package RoboSimJava.pages;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.Consumer;

public class CalendarPanel extends JPanel {

    private Consumer<LocalDate> onDateSelected;

    private JLabel titleLabel;
    private JPanel gridPanel;
    private final JLabel[] dayLabels = new JLabel[42];

    private YearMonth currentMonth = YearMonth.now();
    private LocalDate selectedDate = LocalDate.now();

    public CalendarPanel()
    {
        initCalendarPanel();
    }


    private void initCalendarPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel header = new JPanel(new BorderLayout());

        JButton prev = new JButton("<");
        prev.setFocusPainted(false);
        prev.setCursor(new Cursor(Cursor.HAND_CURSOR));
        prev.addActionListener(e -> changeMonth(-1));

        JButton next = new JButton(">");
        next.setFocusPainted(false);
        next.setCursor(new Cursor(Cursor.HAND_CURSOR));
        next.addActionListener(e -> changeMonth(1));

        titleLabel = new JLabel("", SwingConstants.CENTER);

        header.add(prev, BorderLayout.WEST);
        header.add(titleLabel, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        gridPanel = new JPanel(new GridLayout(7, 7, 2, 2));
        DayOfWeek[] order = {
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
        };
        Locale locale = Locale.forLanguageTag("ru"); // при желании — из Main.indexLanguage
        for (DayOfWeek d : order) {
            JLabel lbl = new JLabel(
                    d.getDisplayName(TextStyle.SHORT, locale),
                    SwingConstants.CENTER);
            gridPanel.add(lbl);
        }


        for (int i = 0; i < 42; i++) {
            final JLabel cell = new JLabel("", SwingConstants.CENTER);
            cell.setOpaque(true);
            cell.setCursor(new Cursor(Cursor.HAND_CURSOR));
            dayLabels[i] = cell;
            gridPanel.add(cell);

            cell.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    Object tag = cell.getClientProperty("date");
                    if (tag instanceof LocalDate d) {
                        selectedDate = d;
                        if (d.getMonth() != currentMonth.getMonth()
                                || d.getYear() != currentMonth.getYear()) {
                            currentMonth = YearMonth.from(d);
                        }
                        render();
                        if (onDateSelected != null) onDateSelected.accept(d);
                    }
                }
            });
        }

        add(gridPanel, BorderLayout.CENTER);
        render();
    }

    public void setOnDateSelected(Consumer<LocalDate> cb) {
        this.onDateSelected = cb;
    }

    public LocalDate getSelectedDate() { return selectedDate; }

    public void setSelectedDate(LocalDate date) {
        this.selectedDate = date;
        this.currentMonth = YearMonth.from(date);
        render();
    }

    /** Переключение месяца (можно вызывать извне). */
    public void changeMonth(int delta) {
        currentMonth = currentMonth.plusMonths(delta);
        render();
    }

    private void render() {
        Locale locale = Locale.forLanguageTag("ru");
        titleLabel.setText(
                currentMonth.getMonth().getDisplayName(TextStyle.FULL, locale)
                        + " " + currentMonth.getYear());

        LocalDate first = currentMonth.atDay(1);
        int shift = first.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        if (shift < 0) shift += 7;

        LocalDate today = LocalDate.now();

        for (int i = 0; i < 42; i++) {
            LocalDate date = first.plusDays(i - shift);
            JLabel cell = dayLabels[i];

            boolean inMonth = date.getMonth() == currentMonth.getMonth()
                    && date.getYear() == currentMonth.getYear();

            if (!inMonth) {
                // ← вот ключевое: стираем число и убираем возможность клика
                cell.setText("");
                cell.putClientProperty("date", null);
                cell.setCursor(Cursor.getDefaultCursor());
                continue;
            }

            boolean isToday = date.equals(today);
            boolean isSel   = date.equals(selectedDate);
            boolean weekend = date.getDayOfWeek() == DayOfWeek.SATURDAY
                    || date.getDayOfWeek() == DayOfWeek.SUNDAY;

            cell.setText(String.valueOf(date.getDayOfMonth()));
            cell.putClientProperty("date", date);
            cell.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
    }
}
