import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class BoardPanel extends JPanel {
    private static final int GRID_SIZE = 30;
    private static final int MARGIN = 20;
    private Board board;
    private GomokuGUI game;
    private boolean enabled;

    public BoardPanel(Board board, GomokuGUI game) {
        this.board = board;
        this.game = game;
        this.enabled = true;

        int boardSize = board.getSize();
        setPreferredSize(new Dimension(
                boardSize * GRID_SIZE + 2 * MARGIN,
                boardSize * GRID_SIZE + 2 * MARGIN
        ));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!enabled) return;

                // 将鼠标点击位置转换为棋盘坐标
                int x = e.getX();
                int y = e.getY();
                
                // 找到最近的网格点
                int gridX = Math.round((float)(x - MARGIN) / GRID_SIZE);
                int gridY = Math.round((float)(y - MARGIN) / GRID_SIZE);
                
                int col = Math.max(0, Math.min(board.getSize() - 1, gridX));
                int row = Math.max(0, Math.min(board.getSize() - 1, gridY));

                if (row >= 0 && row < board.getSize() && col >= 0 && col < board.getSize()) {
                    game.makeMove(row, col);
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw background
        g2d.setColor(new Color(240, 210, 160));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Draw grid lines
        g2d.setColor(Color.BLACK);
        int boardSize = board.getSize();

        for (int i = 0; i <= boardSize; i++) {
            // Vertical lines
            g2d.drawLine(
                    MARGIN + i * GRID_SIZE,
                    MARGIN,
                    MARGIN + i * GRID_SIZE,
                    MARGIN + boardSize * GRID_SIZE
            );
            // Horizontal lines
            g2d.drawLine(
                    MARGIN,
                    MARGIN + i * GRID_SIZE,
                    MARGIN + boardSize * GRID_SIZE,
                    MARGIN + i * GRID_SIZE
            );
        }

        // Draw star points (traditional Gomoku has star points at intersections)
        g2d.setColor(Color.BLACK);
        int[] starPositions = {3, 7, 11};
        for (int x : starPositions) {
            for (int y : starPositions) {
                drawCircle(g2d, MARGIN + x * GRID_SIZE, MARGIN + y * GRID_SIZE, 3);
            }
        }

        // Draw pieces
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != Piece.EMPTY) {
                    int x = MARGIN + col * GRID_SIZE;
                    int y = MARGIN + row * GRID_SIZE;

                    if (piece == Piece.BLACK) {
                        g2d.setColor(Color.BLACK);
                        drawCircle(g2d, x, y, GRID_SIZE / 2 - 2);
                    } else if (piece == Piece.WHITE) {
                        g2d.setColor(Color.WHITE);
                        drawCircle(g2d, x, y, GRID_SIZE / 2 - 2);
                        g2d.setColor(Color.BLACK);
                        g2d.drawOval(x - GRID_SIZE / 2 + 2, y - GRID_SIZE / 2 + 2, GRID_SIZE - 4, GRID_SIZE - 4);
                    }
                }
            }
        }
    }

    private void drawCircle(Graphics2D g2d, int x, int y, int radius) {
        g2d.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
    }

    public void setBoard(Board board) {
        this.board = board;
        repaint();
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}