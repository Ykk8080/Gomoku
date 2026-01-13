public interface AIStrategy {
    /**
     * Calculate the best move for the AI player
     * @param board The game board
     * @param pieceType The piece type of the AI player
     * @return The best position to place the piece
     */
    Position calculateBestMove(Board board, Piece pieceType);
}
