package stud.g10;

import core.board.Board;

public class G10Board extends Board {
    public G10Board(String name) {
        super(name);
    }


    public boolean isInCenterArea(char col, char row) {
        return col >= 'D' && col <= 'P' && row >= 'D' && row <= 'P';
    }

    public boolean isInCenterArea(int index) {
        char col = (char) (index % 19 + 'A');
        char row = (char) (index / 19 + 'A');
        return isInCenterArea(col, row);
    }
}