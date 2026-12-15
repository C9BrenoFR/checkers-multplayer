package org.example.net;

import org.example.game.Board;
import org.example.game.Player;

import java.io.BufferedReader;
import java.io.IOException;

public final class GuestGame {
    private GuestGame() {}

    public static void executar(Connection conexao, BufferedReader console) throws IOException {
        Board tabuleiro = new Board();
        boolean terminou = false;

        try {
            String primeira = conexao.receber();
            if (primeira == null || !primeira.startsWith(Protocol.INICIAR)) {
                System.out.println("O host não iniciou a partida.");
                return;
            }
            Player eu = Player.valueOf(primeira.trim().split("\\s+")[1]);
            System.out.println(Protocol.descrever(primeira));
            tabuleiro.printBoard();

            while (!terminou) {
                if (tabuleiro.getCurrentPlayer() == eu) {
                    System.out.print("Sua jogada: ");
                    String entrada = console.readLine();
                    if (entrada == null) return;
                    entrada = entrada.trim();
                    conexao.enviar(entrada.equalsIgnoreCase("surrender")
                            ? Protocol.DESISTIR : Protocol.JOGAR + " " + entrada);
                } else {
                    System.out.println("Aguardando o adversário...");
                }

                String linha = conexao.receber();
                if (linha == null) {
                    System.out.println("O host desconectou.");
                    return;
                }
                System.out.println(Protocol.descrever(linha));

                String[] p = linha.trim().split("\\s+");
                if (p[0].equals(Protocol.JOGADA_FEITA)) {
                    tabuleiro.move(p[2] + " " + p[3]);
                    tabuleiro.printBoard();
                } else if (p[0].equals(Protocol.VITORIA)) {
                    terminou = true;
                }
            }
        } catch (IOException e) {
            System.out.println("Conexão perdida: " + e.getMessage());
        }
    }
}
