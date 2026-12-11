package org.example.game;

public enum Square {
    EMPTY_VALID('.'),
    EMPTY_INVALID('░'),
    WHITE('○'),
    WHITE_KING('◎'),
    BLACK('●'),
    BLACK_KING('◉');

    private final char symbol;

    Square(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    public boolean isKing() {
        return this == WHITE_KING || this == BLACK_KING;
    }

    public Player owner() {
        return switch (this) {
            case WHITE, WHITE_KING -> Player.WHITE;
            case BLACK, BLACK_KING -> Player.BLACK;
            case EMPTY_VALID, EMPTY_INVALID -> null;
        };
    }

    public boolean belongsTo(Player player) {
        return owner() == player;
    }

    public Square promoted() {
        return switch (this) {
            case WHITE, WHITE_KING -> WHITE_KING;
            case BLACK, BLACK_KING -> BLACK_KING;
            case EMPTY_VALID -> EMPTY_VALID;
            case EMPTY_INVALID -> EMPTY_INVALID;
        };
    }

    public static Square fromSymbol(char c) {
        for (Square s : values()) {
            if (s.symbol == c) return s;
        }
        throw new IllegalArgumentException("Unknown symbol: " + c);
    }
}