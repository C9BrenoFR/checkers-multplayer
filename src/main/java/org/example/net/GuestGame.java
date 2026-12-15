package org.example.net;

import org.example.game.Board;
import org.example.game.MoveStatus;
import org.example.game.Player;
import org.example.ui.Terminal;

import java.io.BufferedReader;
import java.io.IOException;

public final class GuestGame {
    private GuestGame() {}

    public static void executar(Connection conexao, BufferedReader console) throws IOException {
        Board tabuleiro = new Board();
        boolean terminou = false;
        boolean aguardandoVitoria = false;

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
                if (!aguardandoVitoria && tabuleiro.getCurrentPlayer() == eu) {
                    String comando = Terminal.lerComando(console, tabuleiro);
                    if (comando == null) return;
                    conexao.enviar(comando);
                } else if (!aguardandoVitoria) {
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
                    var resultado = tabuleiro.move(p[2] + " " + p[3]);
                    aguardandoVitoria = resultado == MoveStatus.WHITE_WIN || resultado == MoveStatus.BLACK_WIN;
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
