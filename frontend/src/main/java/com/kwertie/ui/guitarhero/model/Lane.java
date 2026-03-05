package com.kwertie.ui.guitarhero.model;

import java.util.ArrayList;
import java.util.List;

public class Lane {

    private final int index;
    private final List<FallingLetter> notes = new ArrayList<>();

    public Lane(int index) {
        this.index = index;
    }

    public int getIndex() {
        return index;
    }

    public List<FallingLetter> getLetters() {
        return notes;
    }
}