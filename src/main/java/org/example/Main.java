package org.example;

import org.example.game.Board;
import org.example.net.*;
import org.example.ui.Terminal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {
    private static final int PORTA = 5000;

    public static void main(String[] args) throws IOException {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.println("""

                    ===== DAMAS =====
                    1 - Jogar neste computador
                    2 - Hospedar partida
                    3 - Entrar por IP
                    4 - Como jogar
                    0 - Sair
                    """);
            System.out.print("Escolha uma opção > ");
            String opcao = console.readLine();
            if (opcao == null) return;
            switch (opcao.trim()) {
                case "1" -> jogarLocal(console);
                case "2" -> jogarEmRede(console, true);
                case "3" -> jogarEmRede(console, false);
                case "4" -> new Board().printTutorial();
                case "0" -> { return; }
                default -> System.out.println("Opção inválida. Digite um número de 0 a 4.");
            }
        }
    }

    private static void jogarLocal(BufferedReader console) throws IOException {
        GameSession sessao = new GameSession();
        Board tabuleiro = sessao.tabuleiro();
        tabuleiro.printBoard();
        while (!sessao.terminou()) {
            String comando = Terminal.lerComando(console, tabuleiro);
            if (comando == null) return;
            var resposta = sessao.tratar(tabuleiro.getCurrentPlayer(), comando);
            for (String mensagem : resposta.paraRemetente()) {
                System.out.println(Protocol.descrever(mensagem));
                if (mensagem.startsWith(Protocol.JOGADA_FEITA)) tabuleiro.printBoard();
            }
        }
    }

    private static void jogarEmRede(BufferedReader console, boolean host) throws IOException {
        String ip = "";
        if (host) {
            System.out.println("Aguardando convidado na porta " + PORTA + "...");
        } else {
            System.out.print("IP do anfitrião > ");
            ip = console.readLine();
            if (ip == null || ip.isBlank()) return;
        }
        try (Conexao rede = host ? Conexao.hospedar(PORTA) : Conexao.entrar(ip.trim(), PORTA)) {
            if (host) HostGame.executar(rede, console);
            else GuestGame.executar(rede, console);
        } catch (IOException e) {
            System.out.println("Falha na conexão. Verifique o IP e a porta " + PORTA + ". " + e.getMessage());
        }
    }
}
