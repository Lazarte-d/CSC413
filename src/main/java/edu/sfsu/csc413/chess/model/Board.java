
package edu.sfsu.csc413.chess.model;

import java.util.ArrayList;
import java.util.List;

public class Board {

    private final Piece[][] squares;

    public Board() {
        squares = new Piece[8][8];
    }

    public Piece pieceAt(Position position) {
        return squares[position.file()][position.rank()];
    }

    public boolean isEmpty(Position position) {
        return pieceAt(position) == null;
    }

    public void place(Position position, Piece piece) {
        squares[position.file()][position.rank()] = piece;
    }

    public List<Position> positionsOf(Color color) {

        List<Position> positions = new ArrayList<>();

        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {

                Piece piece = squares[file][rank];

                if (piece != null && piece.color() == color) {
                    positions.add(new Position(file, rank));
                }
            }
        }

        return positions;
    }

    // M3: Apply a move to the board.
    public void apply(Move move) {

        Piece piece = move.moved();

        if (move.isPromotion()) {
            piece = promotedPiece(
                    move.promotesTo(), piece.color());
        }

        place(move.from(), null);
        place(move.to(), piece);
    }

    // M3: Restore the board before the move.
    public void undo(Move move) {

        place(move.from(), move.moved());
        place(move.to(), move.captured());
    }

    /*
     * Use a private switch to avoid making the model package
     * depend on the factory package. The trade-off is
     * duplicating a small amount of piece-creation logic.
     */
    private Piece promotedPiece(PieceType type, Color color) {

        return switch (type) {
            case QUEEN -> new Queen(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case KNIGHT -> new Knight(color);
            default -> throw new IllegalArgumentException(
                    "Invalid promotion type: " + type);
        };
    }

    /**
     * Returns the position of the given color's king,
     * or null if that color has no king.
     */
    public Position kingPosition(Color color) {

        for (Position position : positionsOf(color)) {

            Piece piece = pieceAt(position);

            if (piece.type() == PieceType.KING) {
                return position;
            }
        }

        return null;
    }

    @Override
    public String toString() {

        StringBuilder fen = new StringBuilder();

        for (int rank = 7; rank >= 0; rank--) {

            int empty = 0;

            for (int file = 0; file < 8; file++) {

                Piece piece = squares[file][rank];

                if (piece == null) {
                    empty++;
                } else {

                    if (empty > 0) {
                        fen.append(empty);
                        empty = 0;
                    }

                    fen.append(piece.symbol());
                }
            }

            if (empty > 0) {
                fen.append(empty);
            }

            if (rank > 0) {
                fen.append('/');
            }
        }

        return fen.toString();
    }
}
