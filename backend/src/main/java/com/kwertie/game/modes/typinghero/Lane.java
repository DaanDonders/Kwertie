package com.kwertie.game.modes.typinghero;

import java.util.ArrayList;
import java.util.List;

public class Lane {

    private int index;
    private final List<FallingLetter> letters = new ArrayList<>();

    public Lane(int i) {
        this.index = i;
    }

    public int getIndex() {
        return index;
    }

    public List<FallingLetter> getLetters() {
        return letters;
    }
}
