package com.paradox.game;

/** Simple integer grid coordinate. */
public class Pt {
    public int c, r;

    public Pt(int c, int r) {
        this.c = c;
        this.r = r;
    }

    public boolean same(int c, int r) {
        return this.c == c && this.r == r;
    }

    public boolean same(Pt o) {
        return o != null && this.c == o.c && this.r == o.r;
    }
}
