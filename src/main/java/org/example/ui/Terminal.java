package org.example.ui;

import org.example.game.Board;
import org.example.game.Player;
import org.example.net.Protocol;

import java.io.BufferedReader;
import java.io.IOException;

public final class Terminal {
    private Terminal() {}

    public static String lerComando(BufferedReader console, Board tabuleiro) throws IOException {
        String cor = tabuleiro.getCurrentPlayer() == Player.WHITE ? "brancas" : "pretas";
        System.out.printf("Peças restantes | Brancas %d | Pretas %d%n",
                tabuleiro.getWhitePieces(), tabuleiro.getBlackPieces());
        while (true) {
            System.out.print("Vez das " + cor + " (ex. b3 c4, ajuda ou desistir) > ");
            String entrada = console.readLine();
            if (entrada == null) return null;
            entrada = entrada.trim();
            if (entrada.equalsIgnoreCase("ajuda")) {
                tabuleiro.printTutorial();
                tabuleiro.printBoard();
            } else if (entrada.equalsIgnoreCase("desistir") || entrada.equalsIgnoreCase("surrender")) {
                return Protocol.DESISTIR;
            } else {
                return Protocol.JOGAR + " " + entrada;
            }
        }
    }
}
