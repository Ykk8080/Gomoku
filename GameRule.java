public class GameRule {
    private static final int WIN_COUNT = 5;

    public boolean checkWin(Board board, int lastRow, int lastCol, Piece piece) {
        if (piece == Piece.EMPTY) {
            return false;
        }

        // Check horizontal direction
        if (checkDirection(board, lastRow, lastCol, piece, 0, 1)) {
            return true;
        }

        // Check vertical direction
        if (checkDirection(board, lastRow, lastCol, piece, 1, 0)) {
            return true;
        }

        // Check diagonal direction (top-left to bottom-right)
        if (checkDirection(board, lastRow, lastCol, piece, 1, 1)) {
            return true;
        }

        // Check diagonal direction (top-right to bottom-left)
        if (checkDirection(board, lastRow, lastCol, piece, 1, -1)) {
            return true;
        }

        return false;
    }

    private boolean checkDirection(Board board, int row, int col, Piece piece, int rowDir, int colDir) {
        int count = 1;

        // Check in one direction
        int currentRow = row + rowDir;
        int currentCol = col + colDir;
        while (isValidPosition(board, currentRow, currentCol) && board.getPiece(currentRow, currentCol) == piece) {
            count++;
            currentRow += rowDir;
            currentCol += colDir;
        }

        // Check in the opposite direction
        currentRow = row - rowDir;
        currentCol = col - colDir;
        while (isValidPosition(board, currentRow, currentCol) && board.getPiece(currentRow, currentCol) == piece) {
            count++;
            currentRow -= rowDir;
            currentCol -= colDir;
        }

        return count >= WIN_COUNT;
    }

    private boolean isValidPosition(Board board, int row, int col) {
        return row >= 0 && row < board.getSize() && col >= 0 && col < board.getSize();
    }

    public boolean isBoardFull(Board board) {
        for (int i = 0; i < board.getSize(); i++) {
            for (int j = 0; j < board.getSize(); j++) {
                if (board.getPiece(i, j) == Piece.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }
}
