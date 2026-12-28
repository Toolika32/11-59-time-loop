package com.escaperoom.model;

import java.util.*;


public class Mystery {
    public static final String[] SUSPECTS = {"Mira", "Victor", "Nina"};
    public static final String[] ENTRIES = {"door", "window", "wardrobe"};
    public static final String[] TITLES = {"Scent", "Footprint", "Sound", "Thread", "Ink", "Habit"};
    public static final String[] WEAPONS = {"opener", "scarf", "candlestick"};
    private static final String[][] TRAITS = {
        {"rose perfume", "cigar smoke", "peppermint"},
        {"pointed heels", "heavy boots", "soft slippers"},
        {"a jingling bracelet", "a ticking pocket watch", "rattling keys"},
        {"a red thread", "a green thread", "a blue thread"},
        {"purple ink", "black ink", "brown ink"},
        {"humming a tune", "cracking knuckles", "two soft taps"}};

    public final String[][] traits = new String[6][];   
    public final List<String> weapons;
    public final int killer, entry;

    public Mystery(Random r) {
        for (int i = 0; i < 6; i++) traits[i] = shuffle(TRAITS[i], r).toArray(new String[0]);
        weapons = shuffle(WEAPONS, r);
        killer = r.nextInt(3);
        entry = r.nextInt(3);
    }

    private static List<String> shuffle(String[] a, Random r) {
        List<String> list = new ArrayList<>(Arrays.asList(a));
        Collections.shuffle(list, r);
        return list;
    }
}
