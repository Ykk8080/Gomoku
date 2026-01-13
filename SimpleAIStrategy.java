import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimpleAIStrategy implements AIStrategy {
    private Random random = new Random();

    @Override
    public Position calculateBestMove(Board board, Piece pieceType) {
        int boardSize = board.getSize();
        Position bestPosition = null;
        int bestScore = Integer.MIN_VALUE;

        // Get all empty positions
        List<Position> emptyPositions = new ArrayList<>();
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (board.getPiece(row, col) == Piece.EMPTY) {
                    emptyPositions.add(new Position(row, col));
                }
            }
        }

        // If no empty position, return null
        if (emptyPositions.isEmpty()) {
            return null;
        }

        // For simple AI, evaluate each position with basic scoring
        for (Position pos : emptyPositions) {
            int score = evaluatePosition(board, pos, pieceType);
            if (score > bestScore) {
                bestScore = score;
                bestPosition = pos;
            } else if (score == bestScore && random.nextBoolean()) {
                // Random selection when scores are equal
                bestPosition = pos;
            }
        }

        return bestPosition;
    }

    private int evaluatePosition(Board board, Position pos, Piece pieceType) {
        int score = 0;
        Piece opponentPiece = (pieceType == Piece.BLACK) ? Piece.WHITE : Piece.BLACK;

        // Simple scoring: count connected pieces in all directions (max 3)
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int[] dir : directions) {
            // Attack score
            int attackCount = countConsecutive(board, pos, pieceType, dir[0], dir[1], 3);
            score += attackCount * attackCount;

            // Defense score (slightly lower priority)
            int defenseCount = countConsecutive(board, pos, opponentPiece, dir[0], dir[1], 3);
            score += defenseCount * defenseCount;
        }

        // Add small bonus for center positions
        int centerBonus = getCenterBonus(board, pos);
        score += centerBonus;

        return score;
    }

    private int countConsecutive(Board board, Position pos, Piece piece, int rowDir, int colDir, int maxCount) {
        int count = 0;
        int boardSize = board.getSize();

        // Count in one direction
        int r = pos.getRow() + rowDir;
        int c = pos.getCol() + colDir;
        while (r >= 0 && r < boardSize && c >= 0 && c < boardSize && 
               board.getPiece(r, c) == piece && count < maxCount) {
            count++;
            r += rowDir;
            c += colDir;
        }

        // Count in opposite direction
        r = pos.getRow() - rowDir;
        c = pos.getCol() - colDir;
        while (r >= 0 && r < boardSize && c >= 0 && c < boardSize && 
               board.getPiece(r, c) == piece && count < maxCount) {
            count++;
            r -= rowDir;
            c -= colDir;
        }

        return count;
    }

    private int getCenterBonus(Board board, Position pos) {
        int center = board.getSize() / 2;
        int distance = Math.abs(pos.getRow() - center) + Math.abs(pos.getCol() - center);
        return Math.max(0, 10 - distance);
    }
}
