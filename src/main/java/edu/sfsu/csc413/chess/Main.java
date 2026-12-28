
package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.view.PieceGlyphs;
import edu.sfsu.csc413.chess.view.TextBoardRenderer;

import java.util.List;

public final class Main {

    public static void main(String[] args) {

        Game game = new Game();

        TextBoardRenderer renderer =
                new TextBoardRenderer(PieceGlyphs.LETTERS);

        // Display the starting board.
        System.out.println(renderer.render(game.board()));

        // Play White's move and Black's move.
        for (String notation : List.of("e2e4", "e7e5")) {
            game.play(
                    game.findLegalMove(notation).orElseThrow());
        }

        // Display the board after both moves.
        System.out.println(renderer.render(game.board()));

        // Undo Black's last move.
        game.undoLastMove();

        // Display the board after undoing the move.
        System.out.println(renderer.render(game.board()));
    }

    private Main() {
    }
}