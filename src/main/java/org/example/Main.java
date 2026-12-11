package org.example;

import org.example.game.Board;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {
        Board board = new Board();
        board.printTutorial();
        board.printBoard();
    }
}
