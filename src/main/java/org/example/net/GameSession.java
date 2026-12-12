package org.example.net;

import org.example.game.Board;
import org.example.game.MoveStatus;
import org.example.game.Player;

import java.util.ArrayList;
import java.util.List;

public final class GameSession {

    public record Reply(List<String> paraRemetente, List<String> paraAdversario) {}

    private final Board tabuleiro = new Board();
    private boolean encerrada = false;
    private Player vencedor = null;

    public Board tabuleiro() { return tabuleiro; }
    public boolean terminou() { return encerrada; }
    public Player vencedor() { return vencedor; }

    public Reply tratar(Player remetente, String linha) {
        linha = (linha == null) ? "" : linha.trim();

        if (encerrada) return recusar(Protocol.INVALIDA + " JOGO_ENCERRADO");

        String[] partes = linha.split("\\s+", 2);
        String comando = partes[0].toUpperCase();
        String argumentos = partes.length > 1 ? partes[1] : "";

        if (comando.equals(Protocol.DESISTIR)) {
            return encerrar(adversarioDe(remetente), List.of());
        }

        if (!comando.equals(Protocol.JOGAR) || argumentos.isBlank()
                || argumentos.trim().equalsIgnoreCase("surrender")) {
            return recusar(Protocol.INVALIDA + " " + MoveStatus.INVALID_FORMAT);
        }

        if (remetente != tabuleiro.getCurrentPlayer()) {
            return recusar(Protocol.INVALIDA + " " + MoveStatus.NOT_YOUR_TURN);
        }

        String jogada = argumentos.trim().toLowerCase().replaceAll("\\s+", " ");
        MoveStatus resultado = tabuleiro.move(jogada);

        return switch (resultado) {
            case OK -> ambos(List.of(Protocol.JOGADA_FEITA + " " + remetente + " " + jogada));
            case WHITE_WIN, BLACK_WIN -> encerrar(
                    resultado == MoveStatus.WHITE_WIN ? Player.WHITE : Player.BLACK,
                    List.of(Protocol.JOGADA_FEITA + " " + remetente + " " + jogada));
            default -> recusar(Protocol.INVALIDA + " " + resultado);
        };
    }

    private Player adversarioDe(Player jogador) {
        return jogador == Player.WHITE ? Player.BLACK : Player.WHITE;
    }

    private Reply recusar(String mensagem) {
        return new Reply(List.of(mensagem), List.of());
    }

    private Reply ambos(List<String> mensagens) {
        return new Reply(mensagens, mensagens);
    }

    private Reply encerrar(Player ganhador, List<String> antes) {
        encerrada = true;
        vencedor = ganhador;
        List<String> mensagens = new ArrayList<>(antes);
        mensagens.add(Protocol.VITORIA + " " + ganhador);
        return ambos(mensagens);
    }
}
