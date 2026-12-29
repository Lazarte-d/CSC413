
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates the moves a side may play in a given position.
 * This class holds no state.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Returns all legal moves for the given color,
     * excluding moves that leave its king in check.
     */
    public static List<Move> legalMoves(Board board, Color color) {

        List<Move> legal = new ArrayList<>();

        for (Move move : pseudoLegalMoves(board, color)) {

            board.apply(move);

            boolean inCheck;

            try {
                inCheck = isInCheck(board, color);
            } finally {
                board.undo(move);
            }

            if (!inCheck) {
                legal.add(move);
            }
        }

        return legal;
    }

    /**
     * Generates every pseudo-legal move for the given color.
     * Package-private so it is accessible within the engine.
     */
    static List<Move> pseudoLegalMoves(Board board, Color color) {

        List<Move> moves = new ArrayList<>();

        for (Position from : board.positionsOf(color)) {

            moves.addAll(
                    board.pieceAt(from)
                            .pseudoLegalMoves(board, from));
        }

        return moves;
    }

    /**
     * Returns true if any piece of the attacker's color
     * attacks the target position.
     */
    public static boolean isAttacked(
            Board board, Position target, Color attacker) {

        for (Position from : board.positionsOf(attacker)) {

            if (board.pieceAt(from).attacks(board, from, target)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns true if the given color's king is attacked.
     * A color without a king is not in check.
     */
    public static boolean isInCheck(Board board, Color color) {

        Position king = board.kingPosition(color);

        if (king == null) {
            return false;
        }

        return isAttacked(board, king, color.opposite());
    }
}
