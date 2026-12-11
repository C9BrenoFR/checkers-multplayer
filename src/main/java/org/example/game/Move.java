package org.example.game;

public record Move(Position from, Position to) {
    public int dRow() { return to.row() - from.row(); }
    public int dCol() { return to.col() - from.col(); }

    public int distance() { return Math.abs(dRow()); }
    public int stepRow() { return Integer.signum(dRow()); }
    public int stepCol() { return Integer.signum(dCol()); }

    public boolean isDiagonal() { return Math.abs(dRow()) == Math.abs(dCol()); }

    public Position at(int i) {
        return new Position(from.row() + i * stepRow(), from.col() + i * stepCol());
    }
}
