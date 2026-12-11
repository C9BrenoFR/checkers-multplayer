package org.example.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void simpleMoveUpdatesBoard() {
        assertEquals(MoveStatus.OK, board.move("b3 c4"));
        assertEquals(Square.EMPTY_VALID, board.getSquare(2, 1));
        assertEquals(Square.WHITE, board.getSquare(3, 2));
    }

    @Test
    void cannotMoveOpponentPiece() {
        assertEquals(MoveStatus.NOT_YOUR_PIECE, board.move("A6 B5"));
    }

    @Test
    void cannotMoveFromInvalid() {
        assertEquals(MoveStatus.INVALID_ORIGIN, board.move("a3 b4"));
        assertEquals(MoveStatus.INVALID_ORIGIN, board.move("A4 b5"));
    }

    @Test
    void cannotMoveToInvalid(){
        assertEquals(MoveStatus.INVALID_DESTINATION, board.move("b3 b4"));
    }

    @Test
    void regularCannotMoveTwo(){
        assertEquals(MoveStatus.INVALID_MOVEMENT, board.move("b3 d5"));
    }

    @Test
    void regularCannotJumpTeam(){
        assertEquals(MoveStatus.INVALID_MOVEMENT, board.move("a2 c4"));
    }

    @Test
    void kingCannotJumpTeam(){
        board.place(1,0, Square.WHITE_KING);
        assertEquals(MoveStatus.INVALID_MOVEMENT, board.move("a2 c4"));
    }

    @Test
    void kingCannotCaptureTwo(){
        board.place(1,0, Square.WHITE_KING);
        board.place(2,1, Square.BLACK);
        board.place(3,2, Square.BLACK);
        assertEquals(MoveStatus.INVALID_MOVEMENT, board.move("a2 d5"));
    }

    @Test
    void blockInvalidFormat(){
        assertEquals(MoveStatus.INVALID_FORMAT, board.move("a2b3"));
    }

    @Test
    void pieceCannotGoBack(){
        assertEquals(MoveStatus.OK, board.move("b3 c4"));
        assertEquals(MoveStatus.OK, board.move("g6 h5"));
        assertEquals(MoveStatus.INVALID_DIRECTION, board.move("c4 b3"));
    }

    @Test
    void mandatoryCapture(){
        board.place(3,2, Square.BLACK);
        assertEquals(MoveStatus.CAPTURE_REQUIRED, board.move("b3 a4"));
    }

    @Test
    void regularCapture(){
        board.place(3,2, Square.BLACK);
        assertEquals(MoveStatus.OK, board.move("b3 d5"));
        assertEquals(12, board.getBlackPieces());
    }

    @Test
    void kingCapture(){
        board.clearBoard();
        board.place(1,0, Square.WHITE_KING);
        board.place(3,2, Square.BLACK);
        assertEquals(MoveStatus.WHITE_WIN, board.move("a2 d5"));
    }

    @Test
    void hasPromoted(){
        board.clearBoard();
        board.place(1,0, Square.WHITE_KING);
        board.place(1,6, Square.BLACK);
        assertEquals(MoveStatus.OK, board.move("a2 d5"));
        assertEquals(MoveStatus.OK, board.move("g2 h1"));
        assertEquals(Square.BLACK_KING, board.getSquare(0,7));
    }

    @Test
    void whitePiecePromotesOnLastRow() {
        board.clearBoard();
        board.place(6, 1, Square.WHITE);    // b7
        board.place(4, 3, Square.BLACK);
        assertEquals(MoveStatus.OK, board.move("b7 c8"));
        assertEquals(Square.WHITE_KING, board.getSquare(7, 2));
    }

    @Test
    void kingCaptureRemovesPieceAndLandsOnDestination() {
        board.clearBoard();
        board.place(1, 0, Square.WHITE_KING);
        board.place(3, 2, Square.BLACK);    // será capturada
        board.place(7, 0, Square.BLACK);    // mantém a partida viva
        assertEquals(MoveStatus.OK, board.move("a2 d5"));
        assertEquals(Square.EMPTY_VALID, board.getSquare(1, 0));
        assertEquals(Square.EMPTY_VALID, board.getSquare(3, 2));
        assertEquals(Square.WHITE_KING, board.getSquare(4, 3));
        assertEquals(1, board.getBlackPieces());
        assertEquals(Player.BLACK, board.getCurrentPlayer());
    }

    @Test
    void kingMovesBackwardWithoutCapture() {
        board.clearBoard();
        board.place(4, 3, Square.WHITE_KING);
        board.place(7, 0, Square.BLACK);
        assertEquals(MoveStatus.OK, board.move("d5 a2"));   // 3 casas para trás
        assertEquals(Square.WHITE_KING, board.getSquare(1, 0));
    }

    @Test
    void regularPieceCanCaptureBackward() {
        board.clearBoard();
        board.place(4, 3, Square.WHITE);    // d5
        board.place(3, 2, Square.BLACK);    // c4, "atrás" da branca
        board.place(7, 0, Square.BLACK);
        assertEquals(MoveStatus.OK, board.move("d5 b3"));
        assertEquals(Square.EMPTY_VALID, board.getSquare(3, 2));
        assertEquals(Square.WHITE, board.getSquare(2, 1));
    }

    @Test
    void playerWithoutMovesLoses() {
        board.clearBoard();
        board.place(3, 2, Square.WHITE);    // c4
        board.place(0, 1, Square.BLACK);    // b1: preta sem casa para frente
        assertEquals(MoveStatus.WHITE_WIN, board.move("c4 d5"));
    }

    @Test
    void surrenderEndsTheGame() {
        assertEquals(MoveStatus.BLACK_WIN, board.move("SURRENDER"));   // vez das brancas
        assertEquals(MoveStatus.BLACK_WIN, board.move("b3 c4"));       // jogo já acabou
    }

    @Test
    void blackSurrenderGivesWhiteTheWin() {
        assertEquals(MoveStatus.OK, board.move("b3 c4"));
        assertEquals(MoveStatus.WHITE_WIN, board.move("surrender"));
    }

    @Test
    void validMoveSwitchesTurn() {
        assertEquals(Player.WHITE, board.getCurrentPlayer());
        board.move("b3 c4");
        assertEquals(Player.BLACK, board.getCurrentPlayer());
    }

    @Test
    void invalidMoveKeepsTurnAndBoard() {
        assertEquals(MoveStatus.INVALID_DESTINATION, board.move("a2 b3"));  // destino ocupado
        assertEquals(Player.WHITE, board.getCurrentPlayer());
        assertEquals(Square.WHITE, board.getSquare(1, 0));
        assertEquals(Square.WHITE, board.getSquare(2, 1));
    }

    @Test
    void nonDiagonalMoveIsInvalid() {
        assertEquals(MoveStatus.INVALID_MOVEMENT, board.move("b3 b5"));
    }

    @Test
    void malformedInputsAreRejected() {
        assertEquals(MoveStatus.INVALID_FORMAT, board.move(""));
        assertEquals(MoveStatus.INVALID_FORMAT, board.move("b3"));
        assertEquals(MoveStatus.INVALID_FORMAT, board.move("b3 c4 d5"));
        assertEquals(MoveStatus.INVALID_FORMAT, board.move("z9 a1"));
        assertEquals(MoveStatus.INVALID_FORMAT, board.move("b33 c4"));
    }

    @Test
    void acceptsUppercaseAndExtraSpaces() {
        assertEquals(MoveStatus.OK, board.move("  B3    C4 "));
    }
}