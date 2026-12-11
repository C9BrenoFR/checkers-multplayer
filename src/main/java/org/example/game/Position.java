package org.example.game;

public record Position(int row, int col) {
    public Position{
        if(row < 0 || row > 7) throw new IllegalArgumentException("Linha inválida");
        if(col < 0 || col > 7) throw new IllegalArgumentException("Coluna inválida");
    }
}
