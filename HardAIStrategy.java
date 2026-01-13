import java.util.ArrayList;
import java.util.List;

public class HardAIStrategy implements AIStrategy {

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

        int maxAttackScore = 0;
        int maxDefenseScore = 0;

        for (int[] dir : directions) {
            // Attack score
            int attackScore = evaluateDirection(board, pos, pieceType, dir[0], dir[1]);
            maxAttackScore = Math.max(maxAttackScore, attackScore);
            score += attackScore;

            // Defense score
            int defenseScore = evaluateDirection(board, pos, opponentPiece, dir[0], dir[1]);
            maxDefenseScore = Math.max(maxDefenseScore, defenseScore);
            score += defenseScore * 0.9;
        }

        // Dynamic strategy: prioritize attack if we have a strong position
        if (maxAttackScore >= 10000) {
            score += 50000; // Prioritize winning move
        } else if (maxDefenseScore >= 10000) {
            score += 40000; // Must block opponent's winning move
        }

        // Add strategic position bonus
        score += getStrategicBonus(board, pos);

        // Check for double-threat opportunities
        score += evaluateDoubleThreat(board, pos, pieceType);

        return score;
    }

    private int evaluateDirection(Board board, Position pos, Piece piece, int rowDir, int colDir) {
        int score = 0;
        int boardSize = board.getSize();

        // Count consecutive pieces in both directions
        int count = 1; // Include the current position
        boolean leftOpen = true;
        boolean rightOpen = true;
        int leftSpace = 0;
        int rightSpace = 0;

        // Count in positive direction
        int r = pos.getRow() + rowDir;
        int c = pos.getCol() + colDir;
        while (r >= 0 && r < boardSize && c >= 0 && c < boardSize) {
            if (board.getPiece(r, c) == piece) {
                count++;
                r += rowDir;
                c += colDir;
            } else if (board.getPiece(r, c) == Piece.EMPTY) {
                rightSpace++;
                break;
            } else {
                rightOpen = false;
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
            } else if (board.getPiece(r, c) == Piece.EMPTY) {
                leftSpace++;
                break;
            } else {
                leftOpen = false;
                break;
            }
        }
        if (r < 0 || r >= boardSize || c < 0 || c >= boardSize) {
            leftOpen = false;
        }

        // Advanced scoring based on pattern
        if (count >= 5) {
            score = 100000; // Five in a row (win)
        } else if (count == 4) {
            if (leftOpen && rightOpen) {
                score = 10000; // Open four (must win/block)
            } else if (leftOpen || rightOpen) {
                score = 1000; // Half-open four
            } else {
                score = 100; // Blocked four
            }
        } else if (count == 3) {
            if (leftOpen && rightOpen) {
                score = 1000; // Open three (strong threat)
                if (leftSpace > 0 && rightSpace > 0) {
                    score += 200; // Can extend both ways
                }
            } else if (leftOpen || rightOpen) {
                score = 100; // Half-open three
            } else {
                score = 10; // Blocked three
            }
        } else if (count == 2) {
            if (leftOpen && rightOpen) {
                score = 100; // Open two
                if (leftSpace > 0 && rightSpace > 0) {
                    score += 20; // Can extend both ways
                }
            } else if (leftOpen || rightOpen) {
                score = 10; // Half-open two
            }
        } else if (count == 1) {
            if (leftOpen && rightOpen) {
                score = 1;
            }
        }

        return score;
    }

    private int getStrategicBonus(Board board, Position pos) {
        int center = board.getSize() / 2;
        int distanceFromCenter = Math.abs(pos.getRow() - center) + Math.abs(pos.getCol() - center);
        
        // Higher bonus for positions closer to center
        int centerBonus = Math.max(0, 10 - distanceFromCenter);

        // Extra bonus for star positions
        int[] starPositions = {3, 7, 11};
        for (int star : starPositions) {
            if (pos.getRow() == star && pos.getCol() == star) {
                centerBonus += 5;
            }
        }

        return centerBonus;
    }

    private int evaluateDoubleThreat(Board board, Position pos, Piece pieceType) {
        int score = 0;
        int openThreeCount = 0;
        int openFourCount = 0;

        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int[] dir : directions) {
            int patternScore = evaluateDirection(board, pos, pieceType, dir[0], dir[1]);
            if (patternScore >= 1000 && patternScore < 10000) {
                openThreeCount++;
            } else if (patternScore >= 10000) {
                openFourCount++;
            }
        }

        // Double open-three is very strong
        if (openThreeCount >= 2) {
            score += 5000;
        }

        // Multiple threats
        if (openFourCount >= 2) {
            score += 20000;
        }

        return score;
    }
}
