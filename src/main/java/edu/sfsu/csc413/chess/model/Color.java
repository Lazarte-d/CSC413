
package edu.sfsu.csc413.chess.model;

public enum Color {

    WHITE,
    BLACK;

    /** The side whose turn it is after this one moves. */
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /** The direction pawns of this color advance. */
    public int pawnDirection() {
        return this == WHITE ? 1 : -1;
    }

    /** The rank pawns of this color start on (0-based). */
    public int pawnStartRank() {
        return this == WHITE ? 1 : 6;
    }

    /** The rank a pawn must reach to promote (0-based). */
    public int promotionRank() {
        return this == WHITE ? 7 : 0;
    }
}
