package org.example.ui;

import org.example.game.*;
import org.example.net.*;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JanelaJogo extends JFrame {
    private final GameSession sessao = new GameSession();
    private final Board tabuleiro = sessao.tabuleiro();
    private final JButton[][] casas = new JButton[8][8];
    private final JLabel placar = new JLabel("", SwingConstants.CENTER);
    private final JLabel aviso = new JLabel("", SwingConstants.CENTER);
    private final JButton desistir = new JButton("Desistir");
    private final ExecutorService envio = Executors.newSingleThreadExecutor();
    private Conexao conexao;
    private Player jogador;
    private String origem;
    private boolean aguardando;
    private boolean encerrada;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String[] modos = {"Jogar localmente", "Hospedar", "Entrar por IP"};
            int modo = JOptionPane.showOptionDialog(null, "Como deseja jogar?", "Damas",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, modos, modos[0]);
            if (modo < 0) return;
            String ip = modo == 2 ? JOptionPane.showInputDialog("IP de quem hospedou a partida") : "";
            if (ip == null || (modo == 2 && ip.isBlank())) return;
            JanelaJogo janela = new JanelaJogo();
            janela.setVisible(true);
            if (modo != 0) janela.conectar(modo == 1, ip.trim());
        });
    }

    public JanelaJogo() {
        super("Damas • Partida local");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel grade = new JPanel(new GridLayout(8, 8));
        for (int linha = 0; linha < 8; linha++) {
            for (int coluna = 0; coluna < 8; coluna++) {
                String nome = coordenada(linha, coluna);
                JButton casa = new JButton();
                casa.setPreferredSize(new Dimension(64, 64));
                casa.setMargin(new Insets(0, 0, 0, 0));
                casa.setFont(new Font("Dialog", Font.PLAIN, 44));
                casa.setBorderPainted(false);
                casa.setToolTipText(nome);
                casa.addActionListener(e -> clicar(nome));
                casas[linha][coluna] = casa;
                grade.add(casa);
            }
        }
        placar.setFont(new Font("Dialog", Font.BOLD, 16));
        placar.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        rodape.add(aviso);
        rodape.add(desistir, BorderLayout.EAST);
        desistir.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Desistir da partida?", "Damas",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION && podeJogar()) {
                jogar(Protocol.DESISTIR);
            }
        });
        add(placar, BorderLayout.NORTH);
        add(grade);
        add(rodape, BorderLayout.SOUTH);
        atualizar("Selecione uma peça.");
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private String coordenada(int linha, int coluna) {
        return "" + (char) ('a' + coluna) + (linha + 1);
    }

    private boolean podeJogar() {
        return !encerrada && !aguardando && (jogador == null || jogador == tabuleiro.getCurrentPlayer());
    }

    private void atualizar(String mensagem) {
        String vez = tabuleiro.getCurrentPlayer() == Player.WHITE ? "brancas" : "pretas";
        placar.setText("Brancas  " + tabuleiro.getWhitePieces()
                + (encerrada ? "     •     Fim de jogo     •     " : "     •     Vez das " + vez + "     •     ")
                + "Pretas  " + tabuleiro.getBlackPieces());
        aviso.setText(mensagem);
        desistir.setEnabled(podeJogar());
        for (int l = 0; l < 8; l++) {
            for (int c = 0; c < 8; c++) {
                Square peca = tabuleiro.getSquare(l, c);
                JButton casa = casas[l][c];
                Color fundo = peca == Square.EMPTY_INVALID ? new Color(0xF6EBD6) : new Color(0x658579);
                casa.setBackground(coordenada(l, c).equals(origem) ? new Color(0xE2AE46) : fundo);
                casa.setForeground(peca.owner() == Player.WHITE ? Color.WHITE : new Color(0x151C25));
                casa.setText(peca.owner() == null ? "" : peca.isKing() ? "◉" : "●");
            }
        }
    }

    private void clicar(String casa) {
        if (!podeJogar()) return;
        Square peca = tabuleiro.getSquare(casa.charAt(1) - '1', casa.charAt(0) - 'a');
        if (peca.belongsTo(tabuleiro.getCurrentPlayer())) {
            origem = casa.equals(origem) ? null : casa;
            atualizar(origem == null ? "Selecione uma peça." : "Origem " + origem + " • Escolha o destino.");
        } else if (origem != null) {
            jogar(Protocol.JOGAR + " " + origem + " " + casa);
        } else {
            atualizar("Escolha uma peça da cor da vez.");
        }
    }

    private void jogar(String comando) {
        origem = null;
        if (jogador == Player.BLACK) {
            aguardando = true;
            atualizar("Aguardando confirmação...");
            envio.execute(() -> conexao.enviar(comando));
        } else {
            processar(tabuleiro.getCurrentPlayer(), comando);
        }
    }

    // O anfitrião valida os comandos dos dois jogadores.
    private void processar(Player autor, String comando) {
        GameSession.Reply resposta = sessao.tratar(autor, comando);
        if (conexao != null) {
            var mensagens = autor == jogador ? resposta.paraAdversario() : resposta.paraRemetente();
            envio.execute(() -> mensagens.forEach(conexao::enviar));
        }
        if (autor == Player.BLACK && jogador == Player.WHITE && resposta.paraAdversario().isEmpty()) return;
        for (String mensagem : resposta.paraRemetente()) mostrar(mensagem);
    }

    private void mostrar(String mensagem) {
        if (mensagem.startsWith(Protocol.VITORIA)) {
            encerrada = true;
            atualizar(mensagem.endsWith("WHITE") ? "As brancas venceram!" : "As pretas venceram!");
        } else if (mensagem.startsWith(Protocol.INVALIDA)) {
            atualizar(mensagem.endsWith("CAPTURE_REQUIRED") ? "A captura é obrigatória." : "Jogada inválida. Tente novamente.");
        } else {
            atualizar(podeJogar() ? "Selecione uma peça." : "Aguardando o adversário...");
        }
    }

    private void conectar(boolean host, String ip) {
        jogador = host ? Player.WHITE : Player.BLACK;
        setTitle(host ? "Damas • Você joga de brancas" : "Damas • Você joga de pretas");
        aguardando = true;
        atualizar(host ? "Esperando convidado na porta 5000..." : "Conectando...");
        // A leitura bloqueante fica fora da thread de eventos do Swing.
        new Thread(() -> {
            try (Conexao rede = host ? Conexao.hospedar(5000) : Conexao.entrar(ip, 5000)) {
                if (host) rede.enviar(Protocol.INICIAR + " BLACK");
                else if (!(Protocol.INICIAR + " BLACK").equals(rede.receber())) {
                    throw new IOException("Resposta inicial inválida");
                }
                SwingUtilities.invokeLater(() -> {
                    conexao = rede;
                    aguardando = false;
                    atualizar(host ? "Selecione uma peça." : "Aguardando o adversário...");
                });
                String linha;
                while ((linha = rede.receber()) != null) {
                    String mensagem = linha;
                    SwingUtilities.invokeLater(() -> receber(mensagem));
                }
                desconectar("O adversário se desconectou.");
            } catch (IOException e) {
                desconectar("Falha na conexão. Verifique o IP e a porta 5000.");
            }
        }).start();
    }

    private void receber(String mensagem) {
        if (encerrada) return;
        if (jogador == Player.WHITE) {
            processar(Player.BLACK, mensagem);
            return;
        }
        aguardando = false;
        if (mensagem.startsWith(Protocol.JOGADA_FEITA + " ")) {
            String[] partes = mensagem.split(" ");
            if (partes.length != 4) {
                desconectar("Resposta inválida do anfitrião.");
                return;
            }
            tabuleiro.move(partes[2] + " " + partes[3]);
        }
        mostrar(mensagem);
    }

    private void desconectar(String motivo) {
        SwingUtilities.invokeLater(() -> {
            if (encerrada) return;
            encerrada = true;
            atualizar(motivo);
        });
    }
}
