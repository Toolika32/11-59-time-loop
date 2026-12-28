package com.escaperoom.model;

import java.util.*;


public class GameState {
    private static final String[] SPOTS = {"pillow", "mud", "door", "window", "bin", "shelf"};
    public final String player;
    public final Mystery m;
    public final Set<Integer> found = new LinkedHashSet<>();
    public final List<Integer> kept = new ArrayList<>();
    public final Set<Integer> files = new TreeSet<>();     
    public boolean latch, tape, saved, lampOn;
    public int stage = 9, loop = 1;
    public String message = "11:59. Footsteps stop behind you. A gloved hand. Darkness. "
            + "Then a voice: I can send you back, but you cannot take everything with you.";
    public long deadline, started, seconds;

    public GameState(String player, Random r) {
        this.player = player;
        m = new Mystery(r);
    }

    private void restartTimer() { deadline = System.currentTimeMillis() + 60_000; }

    private void die(String why) {
        loop++;
        lampOn = false;
        message = why;
        restartTimer();
    }

    public void checkTime() {
        if ((stage == 1 || stage == 3 || stage == 4) && System.currentTimeMillis() >= deadline) {
            die("11:59. You die again. You wake up, and you remember.");
        }
    }

    public Clue clue(int i) {
        return new Clue(Mystery.TITLES[i], "Your killer left " + m.traits[i][m.killer] + ".");
    }

    public Clue file(int s) {
        int a = kept.get(0), b = kept.get(1);
        return new Clue(Mystery.SUSPECTS[s], Mystery.TITLES[a] + ": " + m.traits[a][s] + ". "
                + Mystery.TITLES[b] + ": " + m.traits[b][s] + ". Keeps a " + m.weapons.get(s) + ".");
    }

    public void act(String action, String value) {
        int before = loop;
        checkTime();
        if (loop != before || value == null) return;
        if (stage == 9 && action.equals("wake")) {
            stage = 1;
            started = System.currentTimeMillis();
            message = "You are alive. It is 11:58. Find out how you died.";
            restartTimer();
        } else if (stage == 1 && action.equals("touch")) {
            search(value);
        } else if (stage == 2 && action.equals("keep")) {
            if (!value.matches("[0-5],[0-5]") || value.charAt(0) == value.charAt(2)) return;
            kept.add(value.charAt(0) - '0');
            kept.add(value.charAt(2) - '0');
            stage = 3;
            message = "Search all three guests, the window latch and the telephone.";
            restartTimer();
        } else if (stage == 3 && action.equals("touch")) {
            investigate(value);
        } else if (stage == 4 && action.equals("stop")) {
            confront(value);
        }
    }

    private void search(String spot) {
        if (spot.equals("lamp")) { lampOn = true; message = "Light. Something glints on the floor."; return; }
        int i = Arrays.asList(SPOTS).indexOf(spot);
        if (i < 0) return;
        if (i == 1 && !lampOn) { message = "Too dark to see the floor. Find a light."; return; }
        found.add(i);
        message = clue(i).text;
        if (found.size() == 6) {
            stage = 2;
            message = "The voice returns: only two memories can cross over. Choose.";
        }
    }

    private void investigate(String spot) {
        int s = Arrays.asList(Mystery.SUSPECTS).indexOf(spot);
        if (s >= 0) { files.add(s); message = file(s).text; }
        else if (spot.equals("latch")) {
            latch = true;
            message = "The killer comes in through the " + Mystery.ENTRIES[m.entry] + ".";
        } else if (spot.equals("phone")) {
            tape = true;
            message = "A recording: Please stop me before I do it. The voice is distorted.";
        }
        if (files.size() == 3 && latch && tape) {
            stage = 4;
            message = "11:58. Hide the weapon, name the killer and choose where to wait.";
            restartTimer();
        }
    }

    private void confront(String value) {
        String[] v = value.split(",");
        if (v.length != 3) return;
        if (!v[0].equals(m.weapons.get(m.killer))) die("You hid the wrong thing. The real weapon finds you.");
        else if (!v[1].equals(Mystery.SUSPECTS[m.killer])) die("You watch the wrong person. Behind you: " + m.traits[2][m.killer] + ".");
        else if (!v[2].equals(Mystery.ENTRIES[m.entry])) die("You wait in the wrong place. You never see them come in.");
        else {
            stage = 5;
            seconds = (System.currentTimeMillis() - started) / 1000;
            message = "12:00. You are alive. " + v[1] + " drops the " + v[0]
                    + " and weeps. The voice that sent you back was " + v[1] + " all along.";
        }
    }
}
