
# Chess Engine Design — Milestone M5

## 1. UML Class Diagram

```mermaid
classDiagram
    direction TB

    class Game {
        -Board board
        -List~Move~ history
        -Color sideToMove
        +Game()
        +Game(Board, Color)
        +board() Board
        +sideToMove() Color
        +history() List~Move~
        +legalMoves() List~Move~
        +findLegalMove(String) Optional~Move~
        +play(Move) void
        +undoLastMove() Optional~Move~
    }

    class MoveGenerator {
        -MoveGenerator()
        +legalMoves(Board, Color) List~Move~$
        ~pseudoLegalMoves(Board, Color) List~Move~$
        +isInCheck(Board, Color) boolean$
        +isAttacked(Board, Position, Color) boolean$
    }

    class Board {
        -Piece[][] squares
        +Board()
        +pieceAt(Position) Piece
        +isEmpty(Position) boolean
        +place(Position, Piece) void
        +positionsOf(Color) List~Position~
        +apply(Move) void
        +undo(Move) void
        +kingPosition(Color) Position
        +toString() String
    }

    class Piece {
        <<abstract>>
        -Color color
        -PieceType type
        #Piece(Color, PieceType)
        +color() Color
        +type() PieceType
        +pseudoLegalMoves(Board, Position) List~Move~*
        +attacks(Board, Position, Position) boolean
        #slidingMoves(Board, Position, int[][]) List~Move~
        #steppingMoves(Board, Position, int[][]) List~Move~
        +symbol() char
        +toString() String
    }

    class Move {
        <<record>>
        -Position from
        -Position to
        -Piece moved
        -Piece captured
        -PieceType promotesTo
        +Move(Position, Position, Piece, Piece, PieceType)
        +from() Position
        +to() Position
        +moved() Piece
        +captured() Piece
        +promotesTo() PieceType
        +quiet(Position, Position, Piece) Move$
        +capture(Position, Position, Piece, Piece) Move$
        +promotion(Position, Position, Piece, Piece, PieceType) Move$
        +isCapture() boolean
        +isPromotion() boolean
        +toString() String
        +equals(Object) boolean
        +hashCode() int
    }

    class Position {
        <<record>>
        +int BOARD_SIZE$
        +Position(int, int)
        +file() int
        +rank() int
        +parse(String) Position$
        +offsetOrNull(int, int) Position
        +toString() String
        +equals(Object) boolean
        +hashCode() int
    }

    class Color {
        <<enumeration>>
        WHITE
        BLACK
        +opposite() Color
        +pawnDirection() int
        +pawnStartRank() int
        +promotionRank() int
        +values() Color[]$
        +valueOf(String) Color$
    }

    class PieceType {
        <<enumeration>>
        PAWN
        KNIGHT
        BISHOP
        ROOK
        QUEEN
        KING
        +symbol() char
        +fromSymbol(char) PieceType$
        +values() PieceType[]$
        +valueOf(String) PieceType$
    }

    class King
    class Queen
    class Rook
    class Bishop
    class Knight
    class Pawn

    %% Inheritance relationships

    Piece <|-- King
    Piece <|-- Queen
    Piece <|-- Rook
    Piece <|-- Bishop
    Piece <|-- Knight
    Piece <|-- Pawn

    %% Game relationships

    Game "1" o-- "1" Board : holds
    Game "1" o-- "0..*" Move : history
    Game --> Color : sideToMove
    Game ..> MoveGenerator : delegates

    %% Board relationships

    Board "1" o-- "0..64" Piece : stores
    Board ..> Position : locates pieces
    Board ..> Move : applies and undoes
    Board ..> Color : searches by color
    Board ..> PieceType : identifies king

    Board ..> Queen : creates promotion
    Board ..> Rook : creates promotion
    Board ..> Bishop : creates promotion
    Board ..> Knight : creates promotion

    %% MoveGenerator dependencies

    MoveGenerator ..> Board : examines
    MoveGenerator ..> Piece : queries
    MoveGenerator ..> Move : generates and filters
    MoveGenerator ..> Position : locates king
    MoveGenerator ..> Color : identifies opponent

    %% Piece relationships

    Piece --> Color : color
    Piece --> PieceType : type
    Piece ..> Board : examines squares
    Piece ..> Position : calculates destinations
    Piece ..> Move : generates

    %% Move relationships

    Move --> Position : from and to
    Move --> Piece : moved and captured
    Move --> PieceType : promotesTo
```

### Class Diagram Explanation

Game manages the board, the current player's turn, and
the move history. It delegates legal move generation to
MoveGenerator.

MoveGenerator is stateless. It receives the board and
color as parameters and generates legal moves by filtering
out moves that leave the player's king in check.

Board stores the pieces and provides methods to apply
moves, undo moves, and locate the king of a given color.

Piece is an abstract class that defines common behavior
for all six chess piece subclasses. Each subclass provides
its own movement behavior through polymorphism.

Move is a record that stores the starting position,
destination, moved piece, captured piece, and promotion
type.

Position represents a square on the chessboard. Color
represents the two sides, while PieceType identifies
the six types of chess pieces.

## 2. UML Sequence Diagram — Legal Move Generation

```mermaid
sequenceDiagram
    actor Caller
    participant Game
    participant MoveGenerator
    participant Board
    participant Piece

    Caller->>Game: legalMoves()

    Game->>MoveGenerator: legalMoves(board, sideToMove)

    Note over MoveGenerator: Create empty legal move list

    MoveGenerator->>MoveGenerator: pseudoLegalMoves(board, color)

    MoveGenerator->>Board: positionsOf(color)
    Board-->>MoveGenerator: List of positions

    loop Each friendly piece

        MoveGenerator->>Board: pieceAt(from)
        Board-->>MoveGenerator: Piece

        MoveGenerator->>Piece: pseudoLegalMoves(board, from)
        Piece-->>MoveGenerator: Candidate moves

        Note over MoveGenerator: Collect candidate moves

    end

    loop Each candidate move

        MoveGenerator->>Board: apply(move)

        MoveGenerator->>MoveGenerator: isInCheck(board, color)

        MoveGenerator->>Board: kingPosition(color)

        Board->>Board: positionsOf(color)

        loop Search friendly pieces until king is found

            Board->>Board: pieceAt(position)
            Board->>Piece: type()
            Piece-->>Board: PieceType

        end

        Board-->>MoveGenerator: King position or null

        alt King does not exist

            Note over MoveGenerator: inCheck = false

        else King exists

            MoveGenerator->>MoveGenerator: isAttacked(board, king, color.opposite())

            MoveGenerator->>Board: positionsOf(opponent)
            Board-->>MoveGenerator: Opponent positions

            loop Opposing pieces until attack is found

                MoveGenerator->>Board: pieceAt(from)
                Board-->>MoveGenerator: Opposing piece

                MoveGenerator->>Piece: attacks(board, from, king)
                Piece-->>MoveGenerator: Attack result

            end

            Note over MoveGenerator: Set inCheck to attack result

        end

        Note over MoveGenerator,Board: Finally block restores board

        MoveGenerator->>Board: undo(move)

        alt King is in check

            Note over MoveGenerator: Discard candidate move

        else King is safe

            Note over MoveGenerator: Add candidate to legal list

        end

    end

    MoveGenerator-->>Game: List of legal moves

    Game-->>Caller: List of legal moves
```

### Sequence Diagram Explanation

The caller requests legal moves from Game. Game delegates
the request to MoveGenerator by passing the current board
and side to move.

MoveGenerator collects all pseudo-legal moves from the
pieces belonging to the current player.

Each candidate move is temporarily applied to the board.
MoveGenerator then checks whether the player's king is
attacked by an opposing piece.

If the player has no king, the player is considered not
to be in check.

The temporary move is undone using Board.undo() before
the next candidate is evaluated. The finally block ensures
that the board is restored after the king-safety check.

If the king is in check, the candidate move is discarded.
Otherwise, the candidate is added to the legal move list.

After all candidates have been evaluated, MoveGenerator
returns the legal moves to Game, and Game returns them
to the caller.

The board remains unchanged after legal move generation.
