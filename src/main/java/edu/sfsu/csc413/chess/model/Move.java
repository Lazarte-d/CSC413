
package edu.sfsu.csc413.chess.model;

/**
 * A single move: which piece went where,
 * and what happened as a result.
 */
public record Move(
        Position from,
        Position to,
        Piece moved,
        Piece captured,
        PieceType promotesTo) {

    /**
     * A move to an empty square.
     */
    public static Move quiet(
            Position from, Position to, Piece moved) {

        return new Move(from, to, moved, null, null);
    }

    /**
     * A move that removes an enemy piece.
     */
    public static Move capture(
            Position from, Position to,
            Piece moved, Piece captured) {

        return new Move(from, to, moved, captured, null);
    }

    /**
     * A pawn reaching the far rank and promoting.
     */
    public static Move promotion(
            Position from, Position to,
            Piece moved, Piece captured,
            PieceType promotesTo) {

        return new Move(from, to, moved, captured, promotesTo);
    }

    public boolean isCapture() {
        return captured != null;
    }

    public boolean isPromotion() {
        return promotesTo != null;
    }

    /**
     * Returns the move in long algebraic notation.
     */
    @Override
    public String toString() {

        String notation = from.toString() + to.toString();

        if (isPromotion()) {
            notation += Character.toLowerCase(
                    promotesTo.symbol());
        }

        return notation;
    }
}