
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
     * Returns all legal moves for the given color.
     * King-safety filtering will be added in M5.
     */
    public static List<Move> legalMoves(Board board, Color color) {

        return pseudoLegalMoves(board, color);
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
}