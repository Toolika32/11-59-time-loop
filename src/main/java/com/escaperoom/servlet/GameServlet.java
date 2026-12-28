package com.escaperoom.servlet;

import com.escaperoom.dao.ScoreDAO;
import com.escaperoom.model.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/game")
public class GameServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = String.valueOf(req.getParameter("action"));
        String value = req.getParameter("value");
        synchronized (session) {   // one move at a time: no double scores
            if (action.equals("start") && value != null && !value.trim().isEmpty()) {
                String name = value.trim();
                if (name.length() > 30) name = name.substring(0, 30);
                session.setAttribute("game", new GameState(name, new Random()));
            } else {
                GameState g = (GameState) session.getAttribute("game");
                if (g != null) {
                    g.act(action, value);
                    if (g.stage == 5 && !g.saved) save(g);
                }
            }
            send(session, res);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession();
        synchronized (session) { send(session, res); }
    }

    private void save(GameState g) {
        try {
            new ScoreDAO().save(g.player, g.loop, g.seconds);
            g.saved = true;
        } catch (SQLException e) {
            log("Could not save score", e);
            g.message = "You escaped, but the score was not saved. Check MySQL.";
        }
    }

    private void send(HttpSession session, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");
        GameState g = (GameState) session.getAttribute("game");
        if (g == null) { res.getWriter().print("{\"stage\":0}"); return; }
        g.checkTime();
        List<String> cards = new ArrayList<>();
        
        for (int i : g.stage <= 2 ? g.found : g.kept) cards.add(card(i, g.clue(i)));
        for (int s : g.files) cards.add(card(6 + s, g.file(s)));
        long left = Math.max(0, (g.deadline - System.currentTimeMillis() + 999) / 1000);
        res.getWriter().print("{\"stage\":" + g.stage + ",\"loop\":" + g.loop
            + ",\"left\":" + left + ",\"lamp\":" + g.lampOn + ",\"message\":\"" + g.message
            + "\",\"clues\":[" + String.join(",", cards) + "]}");
    }

    private String card(int id, Clue c) {
        return "{\"id\":" + id + ",\"title\":\"" + c.title + "\",\"text\":\"" + c.text + "\"}";
    }
}
