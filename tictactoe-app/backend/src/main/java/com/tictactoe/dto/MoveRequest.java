package com.tictactoe.dto;

// The JSON body sent by React when a move is committed: { "x": 0, "y": 2 }
public class MoveRequest {

    private int x;
    private int y;

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
}
