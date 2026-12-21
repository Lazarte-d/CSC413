
package edu.sfsu.csc413.chess.model;

public record Position(int file, int rank) {

    public static final int BOARD_SIZE = 8;

    public Position {
        if (file < 0 || file >= BOARD_SIZE ||
                rank < 0 || rank >= BOARD_SIZE) {

            throw new IllegalArgumentException(
                    "Invalid board position"
            );
        }
    }

    public static Position parse(String notation) {

        if (notation == null || notation.length() != 2) {
            throw new IllegalArgumentException(
                    "Invalid position: " + notation
            );
        }

        int file = notation.charAt(0) - 'a';
        int rank = notation.charAt(1) - '1';

        return new Position(file, rank);
    }

    public Position offsetOrNull(int df, int dr) {

        int newFile = file + df;
        int newRank = rank + dr;

        if (newFile < 0 || newFile >= BOARD_SIZE ||
                newRank < 0 || newRank >= BOARD_SIZE) {
            return null;
        }

        return new Position(newFile, newRank);
    }

    @Override
    public String toString() {
        char fileLetter = (char) ('a' + file);
        return String.valueOf(fileLetter) + (rank + 1);
    }
}
