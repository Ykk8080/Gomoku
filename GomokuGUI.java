import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GomokuGUI extends JFrame {
    private Board board;
    private Player player1;
    private Player player2;
    private Player currentPlayer;
    private GameRule gameRule;
    private BoardPanel boardPanel;
    private JLabel statusLabel;
    private JButton restartButton;
    private JButton exitButton;
    private Difficulty difficulty;
    private boolean isAIThinking = false;

    public GomokuGUI() {
        // Show difficulty selection dialog
        difficulty = DifficultySelectionDialog.showDialog(null);
        if (difficulty == null) {
            // User cancelled, exit
            System.exit(0);
        }

        // Initialize game components
        this.board = new Board();
        this.player1 = new Player("玩家1", Piece.BLACK);
        this.player2 = createAIPlayer(difficulty);
        this.currentPlayer = player1;
        this.gameRule = new GameRule();
        this.boardPanel = new BoardPanel(board, this);

        // Set up the JFrame
        setTitle("五子棋");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        // Create status panel
        JPanel statusPanel = new JPanel();
        statusLabel = new JLabel("玩家1 (O) - 到你了");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        statusPanel.add(statusLabel);

        // Create control panel
        JPanel controlPanel = new JPanel();
        restartButton = new JButton("重新开始");
        exitButton = new JButton("退出");

        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restartGame();
            }
        });

        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        controlPanel.add(restartButton);
        controlPanel.add(exitButton);

        // Add components to frame
        add(statusPanel, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        // Pack and display the frame
        pack();
        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    public void makeMove(int row, int col) {
        if (isAIThinking) {
            return; // Ignore clicks during AI thinking
        }

        if (board.placePiece(row, col, currentPlayer.getPieceType())) {
            boardPanel.repaint();

            if (gameRule.checkWin(board, row, col, currentPlayer.getPieceType())) {
                statusLabel.setText(String.format("恭喜 %s (%c) 获胜!", currentPlayer.getName(), currentPlayer.getPieceType().getSymbol()));
                JOptionPane.showMessageDialog(this, String.format("恭喜 %s (%c) 获胜!", currentPlayer.getName(), currentPlayer.getPieceType().getSymbol()),
                        "游戏结束", JOptionPane.INFORMATION_MESSAGE);
                boardPanel.setEnabled(false);
            } else if (gameRule.isBoardFull(board)) {
                statusLabel.setText("棋盘已满，平局！");
                JOptionPane.showMessageDialog(this, "棋盘已满，平局！", "游戏结束", JOptionPane.INFORMATION_MESSAGE);
                boardPanel.setEnabled(false);
            } else {
                // Switch player
                currentPlayer = (currentPlayer == player1) ? player2 : player1;
                statusLabel.setText(String.format("%s (%c) - 到你了", currentPlayer.getName(), currentPlayer.getPieceType().getSymbol()));

                // If current player is AI, trigger AI move
                if (currentPlayer.isAI()) {
                    triggerAIMove();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "无效落子，请重试！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void restartGame() {
        board = new Board();
        boardPanel.setBoard(board);
        currentPlayer = player1;
        player2 = createAIPlayer(difficulty);
        isAIThinking = false;
        statusLabel.setText("玩家1 (O) - 到你了");
        boardPanel.setEnabled(true);
        repaint();
    }

    private void triggerAIMove() {
        isAIThinking = true;
        boardPanel.setEnabled(false);
        statusLabel.setText("电脑 (X) - 思考中...");

        // Use SwingWorker to execute AI calculation in background
        SwingWorker<Position, Void> worker = new SwingWorker<Position, Void>() {
            @Override
            protected Position doInBackground() throws Exception {
                // AI calculates best move
                AIPlayer aiPlayer = (AIPlayer) currentPlayer;
                return aiPlayer.calculateMove(board);
            }

            @Override
            protected void done() {
                try {
                    Position aiMove = get();
                    if (aiMove != null) {
                        // Execute AI move
                        if (board.placePiece(aiMove.getRow(), aiMove.getCol(), currentPlayer.getPieceType())) {
                            boardPanel.repaint();

                            // Check win condition
                            if (gameRule.checkWin(board, aiMove.getRow(), aiMove.getCol(), currentPlayer.getPieceType())) {
                                statusLabel.setText(String.format("恭喜 %s (%c) 获胜!", currentPlayer.getName(), currentPlayer.getPieceType().getSymbol()));
                                JOptionPane.showMessageDialog(GomokuGUI.this, 
                                    String.format("恭喜 %s (%c) 获胜!", currentPlayer.getName(), currentPlayer.getPieceType().getSymbol()),
                                    "游戏结束", JOptionPane.INFORMATION_MESSAGE);
                                boardPanel.setEnabled(false);
                                isAIThinking = false;
                                return;
                            }

                            // Check board full
                            if (gameRule.isBoardFull(board)) {
                                statusLabel.setText("棋盘已满，平局！");
                                JOptionPane.showMessageDialog(GomokuGUI.this, "棋盘已满，平局！", "游戏结束", JOptionPane.INFORMATION_MESSAGE);
                                boardPanel.setEnabled(false);
                                isAIThinking = false;
                                return;
                            }

                            // Switch back to player
                            currentPlayer = player1;
                            statusLabel.setText(String.format("%s (%c) - 到你了", currentPlayer.getName(), currentPlayer.getPieceType().getSymbol()));
                            boardPanel.setEnabled(true);
                        }
                    }
                    isAIThinking = false;
                } catch (Exception e) {
                    e.printStackTrace();
                    isAIThinking = false;
                    boardPanel.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private Player createAIPlayer(Difficulty difficulty) {
        AIStrategy strategy;
        switch (difficulty) {
            case EASY:
                strategy = new SimpleAIStrategy();
                break;
            case NORMAL:
                strategy = new NormalAIStrategy();
                break;
            case HARD:
                strategy = new HardAIStrategy();
                break;
            default:
                strategy = new NormalAIStrategy();
        }
        return new AIPlayer("电脑", Piece.WHITE, strategy);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new GomokuGUI();
            }
        });
    }
}
