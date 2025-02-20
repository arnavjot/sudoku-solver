package com.arnavjot;

/** How many digits a generated puzzle starts with. Fewer givens = harder. */
public enum Difficulty {
    EASY(40),
    MEDIUM(32),
    HARD(26);

    /** The generator removes digits until this many are left (or no more can go without a second solution). */
    public final int targetGivens;

    Difficulty(int targetGivens) {
        this.targetGivens = targetGivens;
    }

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
