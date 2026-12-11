package org.example.game;

public class Board {
    // ============
    //  Constantes
    // ============
    public static final int SIZE = 8;

    // ===========
    //  Atributos
    // ===========
    private final Square[][] board = new Square[SIZE][SIZE];
    private Player currentPlayer;
    private int whitePieces;
    private int blackPieces;

    // ==================
    //  Métodos Privados
    // ==================
    private boolean isPlayableSquare(int row, int col){
        return (row + col) % 2 == 1;
    }

    private Position parsePosition(String s) {
        if (s.length() != 2) return null;

        int col = Character.toLowerCase(s.charAt(0)) - 'a';
        int row = s.charAt(1) - '1';

        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) return null;
        return new Position(row, col);
    }

    private Move convertMove(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 2) return null;

        Position from = parsePosition(parts[0]);
        Position to = parsePosition(parts[1]);
        if (from == null || to == null) return null;

        return new Move(from, to);
    }

    private Square squareAt(Position p) {
        return board[p.row()][p.col()];
    }

    private void setSquare(Position p, Square square) {
        board[p.row()][p.col()] = square;
    }

    private MoveStatus validateRegular(Move move) {
        int direction = (currentPlayer == Player.WHITE) ? 1 : -1;

        if (move.distance() == 1) {
            return (move.dRow() == direction) ? MoveStatus.OK : MoveStatus.INVALID_DIRECTION;
        }

        if (move.distance() == 2) {
            Square middle = squareAt(move.at(1));
            boolean hasOpponent = middle.owner() != null && middle.owner() != currentPlayer;
            return hasOpponent ? MoveStatus.OK : MoveStatus.INVALID_MOVEMENT;
        }

        return MoveStatus.INVALID_MOVEMENT;
    }

    private MoveStatus validateKing(Move move) {
        int opponents = 0;

        for (int i = 1; i < move.distance(); i++) {
            Square s = squareAt(move.at(i));
            if (s.owner() == currentPlayer) return MoveStatus.INVALID_MOVEMENT;
            if (s.owner() != null) opponents++;
        }

        return (opponents <= 1) ? MoveStatus.OK : MoveStatus.INVALID_MOVEMENT;
    }

    private MoveStatus validateBasic(Move move) {
        Square origin = squareAt(move.from());
        Square destination = squareAt(move.to());

        if (origin.owner() == null) return MoveStatus.INVALID_ORIGIN;
        if (origin.owner() != currentPlayer) return MoveStatus.NOT_YOUR_PIECE;
        if (destination != Square.EMPTY_VALID) return MoveStatus.INVALID_DESTINATION;
        if (!move.isDiagonal()) return MoveStatus.INVALID_MOVEMENT;

        return origin.isKing() ? validateKing(move) : validateRegular(move);
    }

    private MoveStatus validateMove(Move move) {
        MoveStatus status = validateBasic(move);
        if (status != MoveStatus.OK) return status;

        if (!isCapture(move) && hasAnyMove(true)) return MoveStatus.CAPTURE_REQUIRED;

        return MoveStatus.OK;
    }

    private boolean isCapture(Move move) {
        for (int i = 1; i < move.distance(); i++) {
            Square s = squareAt(move.at(i));
            if (s.owner() != null && s.owner() != currentPlayer) return true;
        }
        return false;
    }

    private boolean hasAnyMove(boolean onlyCaptures) {
        for (int fromRow = 0; fromRow < SIZE; fromRow++) {
            for (int fromCol = 0; fromCol < SIZE; fromCol++) {
                if (!board[fromRow][fromCol].belongsTo(currentPlayer)) continue;

                for (int toRow = 0; toRow < SIZE; toRow++) {
                    for (int toCol = 0; toCol < SIZE; toCol++) {
                        Move candidate = new Move(new Position(fromRow, fromCol),
                                new Position(toRow, toCol));

                        if (validateBasic(candidate) != MoveStatus.OK) continue;
                        if (!onlyCaptures || isCapture(candidate)) return true;
                    }
                }
            }
        }
        return false;
    }

    private void processMovement(Move move) {
        for (int i = 1; i < move.distance(); i++) {
            Position p = move.at(i);
            Square s = squareAt(p);
            if (s.owner() != null) {
                if (s.owner() == Player.WHITE) whitePieces--;
                else blackPieces--;
                setSquare(p, Square.EMPTY_VALID);
            }
        }

        Square piece = squareAt(move.from());
        setSquare(move.from(), Square.EMPTY_VALID);

        int lastRow = (currentPlayer == Player.WHITE) ? SIZE - 1 : 0;
        if (move.to().row() == lastRow) piece = piece.promoted();

        setSquare(move.to(), piece);

        currentPlayer = (currentPlayer == Player.WHITE) ? Player.BLACK : Player.WHITE;
    }

    // ==================
    //  Métodos Públicos
    // ==================
    public Board(){
        currentPlayer = Player.WHITE;
        whitePieces = 12;
        blackPieces = 12;

        for(int i = 0; i < 5; i++){
            for (int j = 0; j < SIZE; j++) {
                if(i <= 2) {
                    board[i][j] = (isPlayableSquare(i,j)) ? Square.WHITE : Square.EMPTY_INVALID;
                    board[i+5][j] = (isPlayableSquare(i+5,j)) ? Square.BLACK : Square.EMPTY_INVALID;
                }else {
                    board[i][j] = (isPlayableSquare(i,j)) ? Square.EMPTY_VALID : Square.EMPTY_INVALID;
                }
            }
        }
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Square getSquare(int row, int col) {
        return board[row][col];
    }

    public int getWhitePieces() {
        return whitePieces;
    }

    public int getBlackPieces() {
        return blackPieces;
    }

    public MoveStatus move(String input){
        if (whitePieces == 0 || blackPieces == 0) return (whitePieces == 0) ? MoveStatus.BLACK_WIN : MoveStatus.WHITE_WIN;

        if (input.trim().equalsIgnoreCase("surrender")) {
            if (currentPlayer == Player.WHITE){
                whitePieces = 0;
                return MoveStatus.BLACK_WIN;
            }else {
                blackPieces = 0;
                return  MoveStatus.WHITE_WIN;
            }
        }

        Move move = convertMove(input);
        if (move == null) return MoveStatus.INVALID_FORMAT;

        MoveStatus validation = validateMove(move);

        if (validation == MoveStatus.OK) {
            processMovement(move);

            if (!hasAnyMove(false)) {
                if (currentPlayer == Player.WHITE) whitePieces = 0;
                else blackPieces = 0;
            }
        }

        if (whitePieces == 0 || blackPieces == 0) validation = (whitePieces == 0) ? MoveStatus.BLACK_WIN : MoveStatus.WHITE_WIN;

        return validation;
    }

    public void printBoard() {
        System.out.println("  ┌───┬───┬───┬───┬───┬───┬───┬───┐");
        for (int i = 0; i < SIZE; i++) {
            System.out.print((i + 1) + " │");
            for (int j = 0; j < SIZE; j++) {
                System.out.print(" " + board[i][j].symbol() + " │");
            }
            System.out.println();
            System.out.println((i < SIZE - 1)
                    ? "  ├───┼───┼───┼───┼───┼───┼───┼───┤"
                    : "  └───┴───┴───┴───┴───┴───┴───┴───┘");
        }
        System.out.println("    A   B   C   D   E   F   G   H");
    }

    public void printTutorial(){
        System.out.println("""

            ===== COMO JOGAR =====

            SÍMBOLOS
              %c  Peça branca
              %c  Dama branca
              %c  Peça preta
              %c  Dama preta
              %c  Casa vazia onde é possível jogar
              %c  Casa que nunca recebe peças (não jogável)

            COMO ESCOLHER UMA JOGADA
              Digite a casa de ORIGEM, um espaço e a casa de DESTINO.
              Cada casa é uma LETRA (coluna A-H) seguida de um NÚMERO (linha 1-8).
              Alternativamente, você pode digitar "surrender" para desistir do jogo.
              Em ambos os casos, maiúsculas e minúsculas funcionam igual.

              Exemplo:  b3 c4
              Move a peça que está em B3 para C4.
            
            REGRAS BÁSICAS
              - As brancas começam.
              - As peças andam na diagonal, uma casa por vez, só para frente,
                mas podem capturar em qualquer direção.
              - Para capturar, pule sobre uma peça adversária (a captura é obrigatória).
              - Ao chegar na última linha do adversário, a peça vira dama
                e passa a andar na diagonal para qualquer direção.
              - Vence quem capturar todas as peças do adversário
                ou deixá-lo sem jogadas possíveis.

            ======================
            """.formatted(
                Square.WHITE.symbol(),
                Square.WHITE_KING.symbol(),
                Square.BLACK.symbol(),
                Square.BLACK_KING.symbol(),
                Square.EMPTY_VALID.symbol(),
                Square.EMPTY_INVALID.symbol()
        ));
    }

    // ===============================
    //  Auxiliares para testes
    //  (package-private: só o pacote org.example.game enxerga)
    // ===============================


    void clearBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                board[row][col] = isPlayableSquare(row, col) ? Square.EMPTY_VALID : Square.EMPTY_INVALID;
            }
        }
        whitePieces = 0;
        blackPieces = 0;
    }


    void place(int row, int col, Square square) {
        board[row][col] = square;
        if (square.owner() == Player.WHITE) whitePieces++;
        else if (square.owner() == Player.BLACK) blackPieces++;
    }

}
