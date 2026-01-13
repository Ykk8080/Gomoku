import javax.swing.*;
import java.awt.*;

public class DifficultySelectionDialog extends JDialog {
    private Difficulty selectedDifficulty = null;
    private boolean cancelled = false;

    public DifficultySelectionDialog(JFrame parent) {
        super(parent, "选择游戏难度", true);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        // Title panel
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("请选择AI对手的难度等级");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Radio button panel
        JPanel radioPanel = new JPanel();
        radioPanel.setLayout(new BoxLayout(radioPanel, BoxLayout.Y_AXIS));
        radioPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        ButtonGroup group = new ButtonGroup();
        JRadioButton easyButton = new JRadioButton("简单 - 适合新手玩家");
        JRadioButton normalButton = new JRadioButton("一般 - 适合有一定经验的玩家", true);
        JRadioButton hardButton = new JRadioButton("困难 - 适合高级玩家");

        easyButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        normalButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        hardButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        group.add(easyButton);
        group.add(normalButton);
        group.add(hardButton);

        radioPanel.add(easyButton);
        radioPanel.add(Box.createVerticalStrut(10));
        radioPanel.add(normalButton);
        radioPanel.add(Box.createVerticalStrut(10));
        radioPanel.add(hardButton);

        add(radioPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel();
        JButton okButton = new JButton("确定");
        JButton cancelButton = new JButton("取消");

        okButton.addActionListener(e -> {
            if (easyButton.isSelected()) {
                selectedDifficulty = Difficulty.EASY;
            } else if (normalButton.isSelected()) {
                selectedDifficulty = Difficulty.NORMAL;
            } else if (hardButton.isSelected()) {
                selectedDifficulty = Difficulty.HARD;
            }
            cancelled = false;
            dispose();
        });

        cancelButton.addActionListener(e -> {
            cancelled = true;
            dispose();
        });

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Configure dialog
        pack();
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                cancelled = true;
                dispose();
            }
        });
    }

    public Difficulty getSelectedDifficulty() {
        return selectedDifficulty;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public static Difficulty showDialog(JFrame parent) {
        DifficultySelectionDialog dialog = new DifficultySelectionDialog(parent);
        dialog.setVisible(true);
        if (dialog.isCancelled()) {
            return null;
        }
        return dialog.getSelectedDifficulty();
    }
}
