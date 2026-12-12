package org.example.net;

import org.example.game.Player;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

public final class HostGame {
    private static final Player EU = Player.WHITE;
    private static final Player CONVIDADO = Player.BLACK;

    private HostGame() {}

    public static void executar(Connection conexao, BufferedReader console) throws IOException {
        GameSession sessao = new GameSession();
        conexao.enviar(Protocol.INICIAR + " " + CONVIDADO);
        System.out.println(Protocol.descrever(Protocol.INICIAR + " " + EU));
        sessao.tabuleiro().printBoard();

        try {
            while (!sessao.terminou()) {
                Player vez = sessao.tabuleiro().getCurrentPlayer();
                Player remetente;
                GameSession.Reply resposta;

                if (vez == EU) {
                    System.out.print("Sua jogada: ");
                    String entrada = console.readLine();
                    if (entrada == null) return;
                    entrada = entrada.trim();
                    remetente = EU;
                    resposta = sessao.tratar(EU, entrada.equalsIgnoreCase("surrender")
                            ? Protocol.DESISTIR : Protocol.JOGAR + " " + entrada);
                } else {
                    System.out.println("Aguardando o adversário...");
                    String linha = conexao.receber();
                    if (linha == null) {
                        System.out.println("O adversário desconectou. Você venceu por W.O.");
                        return;
                    }
                    remetente = CONVIDADO;
                    resposta = sessao.tratar(CONVIDADO, linha);
                }

                entregarAoHost(remetente == EU ? resposta.paraRemetente() : resposta.paraAdversario(), sessao);
                entregarAoConvidado(remetente == EU ? resposta.paraAdversario() : resposta.paraRemetente(), conexao);
            }
        } catch (IOException e) {
            System.out.println("Conexão perdida: " + e.getMessage());
        }
    }

    private static void entregarAoHost(List<String> mensagens, GameSession sessao) {
        for (String m : mensagens) {
            System.out.println(Protocol.descrever(m));
            if (m.startsWith(Protocol.JOGADA_FEITA)) sessao.tabuleiro().printBoard();
        }
    }

    private static void entregarAoConvidado(List<String> mensagens, Connection conexao) throws IOException {
        for (String m : mensagens) conexao.enviar(m);
    }
}
