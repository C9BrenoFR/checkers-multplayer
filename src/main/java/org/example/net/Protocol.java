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
            case JOGADA_FEITA -> "Jogada das " + cor(p[1]) + ": " + p[2] + " -> " + p[3];
            case INVALIDA -> erro(p[1]);
            case VITORIA -> "Fim de jogo! Vitória das " + cor(p[1]) + ".";
            case INICIAR -> "Partida iniciada. Você joga de " + cor(p[1]) + ".";
            default -> mensagem;
        };
    }

    private static String cor(String jogador) {
        return jogador.equals("WHITE") ? "brancas" : "pretas";
    }

    private static String erro(String motivo) {
        return switch (motivo) {
            case "INVALID_FORMAT" -> "Use duas casas separadas por espaço, como b3 c4.";
            case "INVALID_ORIGIN" -> "Escolha uma casa com uma peça.";
            case "INVALID_DESTINATION" -> "Escolha uma casa livre e jogável.";
            case "INVALID_DIRECTION" -> "Essa peça não pode andar nessa direção.";
            case "NOT_YOUR_PIECE" -> "Escolha uma peça da sua cor.";
            case "NOT_YOUR_TURN" -> "Aguarde a sua vez.";
            case "CAPTURE_REQUIRED" -> "Há uma captura obrigatória.";
            default -> "Jogada inválida. Tente novamente.";
        };
    }
}
