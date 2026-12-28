
package edu.sfsu.csc413.chess.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The pawn moves forward, captures diagonally,
 * and promotes upon reaching the far rank.
 */
public class Pawn extends Piece {

    private static final PieceType[] PROMOTION_CHOICES = {
            PieceType.QUEEN,
            PieceType.ROOK,
            PieceType.BISHOP,
            PieceType.KNIGHT
    };

    public Pawn(Color color) {
        super(color, PieceType.PAWN);
    }

    @Override
    public List<Move> pseudoLegalMoves(Board board, Position from) {

        List<Move> moves = new ArrayList<>();

        int direction = color().pawnDirection();

        // Move forward one square.
        Position oneForward = from.offsetOrNull(0, direction);

        if (oneForward != null && board.isEmpty(oneForward)) {

            addPawnMove(moves, from, oneForward, null);

            // Move forward two squares from the starting rank.
            if (from.rank() == color().pawnStartRank()) {

                Position twoForward =
                        from.offsetOrNull(0, 2 * direction);

                if (twoForward != null &&
                        board.isEmpty(twoForward)) {

                    moves.add(Move.quiet(from, twoForward, this));
                }
            }
        }

        // Capture diagonally forward.
        for (int df : new int[]{-1, 1}) {

            Position target = from.offsetOrNull(df, direction);

            if (target != null) {

                Piece captured = board.pieceAt(target);

                if (captured != null &&
                        captured.color() != color()) {

                    addPawnMove(moves, from, target, captured);
                }
            }
        }

        return moves;
    }

    /**
     * Adds a normal move, capture, or four promotion moves.
     */
    private void addPawnMove(
            List<Move> moves,
            Position from,
            Position to,
            Piece captured) {

        if (to.rank() == color().promotionRank()) {

            for (PieceType promotion : PROMOTION_CHOICES) {

                moves.add(Move.promotion(
                        from, to, this, captured, promotion));
            }

        } else if (captured != null) {

            moves.add(Move.capture(
                    from, to, this, captured));

        } else {

            moves.add(Move.quiet(from, to, this));
        }
    }

    /**
     * A pawn attacks diagonally forward,
     * regardless of whether the square is occupied.
     */
    @Override
    public boolean attacks(
            Board board, Position from, Position target) {

        int fileDifference = target.file() - from.file();
        int rankDifference = target.rank() - from.rank();

        return Math.abs(fileDifference) == 1
                && rankDifference == color().pawnDirection();
    }
}
