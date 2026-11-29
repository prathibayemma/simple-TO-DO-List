import java.io.IOException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class TodoGUI extends JFrame {
    private static final Color BACKGROUND = new Color(247, 245, 252);
    private static final Color PURPLE = new Color(132, 105, 202);
    private static final Color DARK = new Color(48, 43, 62);
    private static final Color MUTED = new Color(137, 132, 150);
    private static final Color BORDER = new Color(235, 231, 244);

    private final TodoManager manager;
    private final JTextField taskInput = new JTextField();
    private final JPanel taskListPanel = new JPanel();
    private final JLabel totalValue = new JLabel("0");
    private final JLabel completedValue = new JLabel("0");
    private final JLabel remainingValue = new JLabel("0");
    private final JLabel emptyState = new JLabel("", SwingConstants.CENTER);
    private final List<JButton> filterButtons = new ArrayList<>();

    private String activeFilter = "All";

    public TodoGUI(TodoManager manager) {
        this.manager = manager;

        setTitle("My To-Do List");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(620, 620));
        setSize(900, 760);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(0, 22));
        content.setBackground(BACKGROUND);
        content.setBorder(new EmptyBorder(34, 48, 30, 48));
        setContentPane(content);

        content.add(createHeader(), BorderLayout.NORTH);
        content.add(createMainContent(), BorderLayout.CENTER);
        content.add(createStatistics(), BorderLayout.SOUTH);

        updateFilterStyles();
        refreshTasks();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("A LITTLE MORE FOCUS, EVERY DAY");
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 10));
        eyebrow.setForeground(PURPLE);

        JLabel title = new JLabel("My To-Do List");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(DARK);
        title.setBorder(new EmptyBorder(7, 0, 2, 0));

        JLabel subtitle = new JLabel("Make space for what matters.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);

        titleBlock.add(eyebrow);
        titleBlock.add(title);
        titleBlock.add(subtitle);
        header.add(titleBlock, BorderLayout.CENTER);
        return header;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setOpaque(false);
        main.add(createInputCard(), BorderLayout.NORTH);
        main.add(createTasksCard(), BorderLayout.CENTER);
        return main;
    }

    private JPanel createInputCard() {
        RoundedPanel card = new RoundedPanel(Color.WHITE, 20);
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(16, 18, 16, 16));

        taskInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        taskInput.setForeground(DARK);
        taskInput.setCaretColor(PURPLE);
        taskInput.setToolTipText("What would you like to get done?");
        taskInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(11, 13, 11, 13)));
        taskInput.addActionListener(event -> addTask());

        JButton addButton = createButton("+  Add Task", true);
        addButton.addActionListener(event -> addTask());

        card.add(taskInput, BorderLayout.CENTER);
        card.add(addButton, BorderLayout.EAST);
        return card;
    }

    private JPanel createTasksCard() {
        RoundedPanel card = new RoundedPanel(Color.WHITE, 20);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 20, 16, 20));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);

        JLabel sectionTitle = new JLabel("Your tasks");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        sectionTitle.setForeground(DARK);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        filters.setOpaque(false);
        for (String filter : new String[] { "All", "Active", "Completed" }) {
            JButton button = createFilterButton(filter);
            filterButtons.add(button);
            filters.add(button);
        }

        cardHeader.add(sectionTitle, BorderLayout.WEST);
        cardHeader.add(filters, BorderLayout.EAST);
        card.add(cardHeader, BorderLayout.NORTH);

        taskListPanel.setOpaque(false);
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));

        emptyState.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emptyState.setForeground(MUTED);

        JScrollPane scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(scrollPane, BorderLayout.CENTER);

        clearCompletedButton(card);
        return card;
    }

    private void clearCompletedButton(RoundedPanel card) {
        JButton clearButton = createButton("Clear completed", false);
        clearButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clearButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        clearButton.addActionListener(event -> clearCompleted());
        card.add(clearButton, BorderLayout.SOUTH);
    }

    private JPanel createStatistics() {
        RoundedPanel stats = new RoundedPanel(Color.WHITE, 20);
        stats.setLayout(new GridBagLayout());
        stats.setBorder(new EmptyBorder(15, 20, 15, 20));

        addStatistic(stats, 0, "TOTAL TASKS", totalValue);
        addStatistic(stats, 1, "COMPLETED", completedValue);
        addStatistic(stats, 2, "REMAINING", remainingValue);
        return stats;
    }

    private void addStatistic(JPanel panel, int column, String caption, JLabel value) {
        JPanel item = new JPanel();
        item.setOpaque(false);
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));

        value.setFont(new Font("Segoe UI", Font.BOLD, 21));
        value.setForeground(PURPLE);
        value.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(caption);
        label.setFont(new Font("Segoe UI", Font.BOLD, 9));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setBorder(new EmptyBorder(3, 0, 0, 0));

        item.add(value);
        item.add(label);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 5, 0, 5);
        panel.add(item, constraints);
    }

    private JButton createFilterButton(String filter) {
        JButton button = new JButton(filter);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(7, 10, 7, 10));
        button.addActionListener(event -> {
            activeFilter = filter;
            updateFilterStyles();
            refreshTasks();
        });
        return button;
    }

    private JButton createButton(String text, boolean primary) {
        Color background = primary ? PURPLE : new Color(244, 241, 250);
        Color foreground = primary ? Color.WHITE : PURPLE;
        JButton button = new RoundedButton(text, background, 12);
        button.setFont(new Font("Segoe UI", Font.BOLD, primary ? 13 : 11));
        button.setForeground(foreground);
        button.setBorder(new EmptyBorder(11, 17, 11, 17));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        return button;
    }

    private void addTask() {
        String name = taskInput.getText().trim();
        if (name.isEmpty()) {
            taskInput.requestFocusInWindow();
            return;
        }

        try {
            manager.addTask(name);
            taskInput.setText("");
            activeFilter = "All";
            updateFilterStyles();
            refreshTasks();
            taskInput.requestFocusInWindow();
        } catch (IOException exception) {
            showSaveError(exception);
        }
    }

    private void clearCompleted() {
        try {
            manager.clearCompleted();
            refreshTasks();
        } catch (IOException exception) {
            showSaveError(exception);
        }
    }

    private void refreshTasks() {
        taskListPanel.removeAll();
        int total = 0;
        int completed = 0;
        int shown = 0;

        for (Task task : manager.getTasks()) {
            total++;
            if (task.isCompleted()) {
                completed++;
            }

            if (!matchesFilter(task)) {
                continue;
            }

            taskListPanel.add(createTaskRow(task));
            taskListPanel.add(Box.createVerticalStrut(8));
            shown++;
        }

        totalValue.setText(String.valueOf(total));
        completedValue.setText(String.valueOf(completed));
        remainingValue.setText(String.valueOf(total - completed));

        if (shown == 0) {
            emptyState.setText(total == 0
                    ? "Nothing on your list yet. Add a task to get started."
                    : "No " + activeFilter.toLowerCase() + " tasks to show.");
            taskListPanel.add(Box.createVerticalGlue());
            taskListPanel.add(emptyState);
            taskListPanel.add(Box.createVerticalGlue());
        }

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    private boolean matchesFilter(Task task) {
        if ("Active".equals(activeFilter)) {
            return !task.isCompleted();
        }
        if ("Completed".equals(activeFilter)) {
            return task.isCompleted();
        }
        return true;
    }

    private JPanel createTaskRow(Task task) {
        RoundedPanel row = new RoundedPanel(new Color(250, 249, 253), 13);
        row.setLayout(new BorderLayout(10, 0));
        row.setBorder(new EmptyBorder(10, 12, 10, 10));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox checkbox = new JCheckBox();
        checkbox.setSelected(task.isCompleted());
        checkbox.setOpaque(false);
        checkbox.setFocusPainted(false);
        checkbox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        checkbox.addActionListener(event -> {
            try {
                manager.setCompleted(task, checkbox.isSelected());
                refreshTasks();
            } catch (IOException exception) {
                checkbox.setSelected(task.isCompleted());
                showSaveError(exception);
            }
        });

        JLabel name = new JLabel(task.getName());
        name.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        name.setForeground(task.isCompleted() ? MUTED : DARK);
        if (task.isCompleted()) {
            name.setText("<html><strike>" + escapeHtml(task.getName()) + "</strike></html>");
        } else {
            name.setText("<html>" + escapeHtml(task.getName()) + "</html>");
        }

        JButton deleteButton = new JButton("×");
        deleteButton.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        deleteButton.setForeground(MUTED);
        deleteButton.setFocusPainted(false);
        deleteButton.setBorderPainted(false);
        deleteButton.setContentAreaFilled(false);
        deleteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteButton.setToolTipText("Delete task");
        deleteButton.addActionListener(event -> {
            try {
                manager.deleteTask(task);
                refreshTasks();
            } catch (IOException exception) {
                showSaveError(exception);
            }
        });

        row.add(checkbox, BorderLayout.WEST);
        row.add(name, BorderLayout.CENTER);
        row.add(deleteButton, BorderLayout.EAST);
        return row;
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private void updateFilterStyles() {
        for (JButton button : filterButtons) {
            boolean selected = button.getText().equals(activeFilter);
            button.setForeground(selected ? Color.WHITE : MUTED);
            button.setOpaque(selected);
            button.setBackground(selected ? PURPLE : new Color(244, 241, 250));
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(selected ? PURPLE : new Color(244, 241, 250), 1, true),
                    new EmptyBorder(6, 9, 6, 9)));
        }
    }

    private void showSaveError(IOException exception) {
        JOptionPane.showMessageDialog(
                this,
                "Your change could not be saved. Please check that the application can write to your user folder.\n\n"
                        + exception.getMessage(),
                "Could not save tasks",
                JOptionPane.ERROR_MESSAGE);
    }

    private static class RoundedPanel extends JPanel {
        private final Color background;
        private final int radius;

        RoundedPanel(Color background, int radius) {
            this.background = background;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class RoundedButton extends JButton {
        private final Color background;
        private final int radius;

        RoundedButton(String text, Color background, int radius) {
            super(text);
            this.background = background;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }
}
