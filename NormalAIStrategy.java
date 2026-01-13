import java.util.ArrayList;
import java.util.List;

public class NormalAIStrategy implements AIStrategy {

    @Override
    public Position calculateBestMove(Board board, Piece pieceType) {
        int boardSize = board.getSize();
        Position bestPosition = null;
        int bestScore = Integer.MIN_VALUE;

        // Get all empty positions
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (board.getPiece(row, col) == Piece.EMPTY) {
                    Position pos = new Position(row, col);
                    int score = evaluatePosition(board, pos, pieceType);
                    if (score > bestScore) {
                        bestScore = score;
                        bestPosition = pos;
                    }
                }
            }
        }

        return bestPosition;
    }

    private int evaluatePosition(Board board, Position pos, Piece pieceType) {
        int score = 0;
        Piece opponentPiece = (pieceType == Piece.BLACK) ? Piece.WHITE : Piece.BLACK;

        // Check all four directions
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int[] dir : directions) {
            // Attack score (higher priority)
            int attackScore = evaluateDirection(board, pos, pieceType, dir[0], dir[1]);
            score += attackScore * 1.2;

            // Defense score
            int defenseScore = evaluateDirection(board, pos, opponentPiece, dir[0], dir[1]);
            score += defenseScore;
        }

        // Add center bonus
        score += getCenterBonus(board, pos);

        return score;
    }

    private int evaluateDirection(Board board, Position pos, Piece piece, int rowDir, int colDir) {
        int score = 0;
        int boardSize = board.getSize();

        // Count consecutive pieces in both directions
        int count = 1; // Include the current position
        boolean leftOpen = true;
        boolean rightOpen = true;

        // Count in positive direction
        int r = pos.getRow() + rowDir;
        int c = pos.getCol() + colDir;
        while (r >= 0 && r < boardSize && c >= 0 && c < boardSize) {
            if (board.getPiece(r, c) == piece) {
                count++;
                r += rowDir;
                c += colDir;
            } else {
                if (board.getPiece(r, c) != Piece.EMPTY) {
                    rightOpen = false;
                }
                break;
            }
        }
        if (r < 0 || r >= boardSize || c < 0 || c >= boardSize) {
            rightOpen = false;
        }

        // Count in negative direction
        r = pos.getRow() - rowDir;
        c = pos.getCol() - colDir;
        while (r >= 0 && r < boardSize && c >= 0 && c < boardSize) {
            if (board.getPiece(r, c) == piece) {
                count++;
                r -= rowDir;
                c -= colDir;
            } else {
                if (board.getPiece(r, c) != Piece.EMPTY) {
                    leftOpen = false;
                }
                break;
            }
        }
        if (r < 0 || r >= boardSize || c < 0 || c >= boardSize) {
            leftOpen = false;
        }

        // Score based on pattern
        if (count >= 5) {
            score = 100000; // Five in a row (win)
        } else if (count == 4) {
            if (leftOpen && rightOpen) {
                score = 10000; // Open four
            } else if (leftOpen || rightOpen) {
                score = 1000; // Half-open four
            }
        } else if (count == 3) {
            if (leftOpen && rightOpen) {
                score = 1000; // Open three
            } else if (leftOpen || rightOpen) {
                score = 100; // Half-open three
            }
        } else if (count == 2) {
            if (leftOpen && rightOpen) {
                score = 100; // Open two
            } else if (leftOpen || rightOpen) {
                score = 10; // Half-open two
            }
        } else if (count == 1) {
            score = 1;
        }

        return score;
    }

    private int getCenterBonus(Board board, Position pos) {
        int center = board.getSize() / 2;
        int distance = Math.abs(pos.getRow() - center) + Math.abs(pos.getCol() - center);
        return Math.max(0, 5 - distance / 2);
    }
}
