package org.example.net;

public final class Protocol {
    public static final String INICIAR = "INICIAR";
    public static final String JOGAR = "JOGAR";
    public static final String JOGADA_FEITA = "JOGADA_FEITA";
    public static final String INVALIDA = "INVALIDA";
    public static final String DESISTIR = "DESISTIR";
    public static final String VITORIA = "VITORIA";

    private Protocol() {}

    public static String descrever(String mensagem) {
        String[] p = mensagem.trim().split("\\s+");
        return switch (p[0]) {
            case JOGADA_FEITA -> "Jogada de " + p[1] + ": " + p[2] + " -> " + p[3];
            case INVALIDA -> "Jogada inválida (" + p[1] + ")";
            case VITORIA -> "Fim de jogo! Vencedor: " + p[1];
            case INICIAR -> "Partida iniciada. Você joga de " + p[1] + ".";
            default -> mensagem;
        };
    }
}
