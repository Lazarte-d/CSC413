
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One game of chess: the board, whose turn it is,
 * and the moves played so far.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    private Color sideToMove;

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE);
    }

    /**
     * Starts a game from a given position.
     */
    public Game(Board board, Color sideToMove) {
        this.board = board;
        this.sideToMove = sideToMove;
    }

    // Step 2: Accessors

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    public List<Move> history() {
        return List.copyOf(history);
    }

    // Step 3: Generate available moves

    public List<Move> legalMoves() {

        List<Move> moves = new ArrayList<>();

        for (Position from : board.positionsOf(sideToMove)) {

            moves.addAll(
                    board.pieceAt(from)
                            .pseudoLegalMoves(board, from));
        }

        return moves;
    }

    // Step 4: Find a move by its notation

    public Optional<Move> findLegalMove(String notation) {

        for (Move move : legalMoves()) {

            if (move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }

        return Optional.empty();
    }

    // Step 5: Play a move and switch turns

    public void play(Move move) {

        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException(
                    "Illegal move: " + move);
        }

        board.apply(move);

        history.add(move);

        sideToMove = sideToMove.opposite();
    }

    // Step 6: Undo the most recent move

    public Optional<Move> undoLastMove() {

        if (history.isEmpty()) {
            return Optional.empty();
        }

        Move move = history.removeLast();

        board.undo(move);

        sideToMove = sideToMove.opposite();

        return Optional.of(move);
    }
}
