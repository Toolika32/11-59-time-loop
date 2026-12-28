package com.escaperoom.servlet;

import com.escaperoom.dao.ScoreDAO;
import com.escaperoom.util.HtmlPage;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/leaderboard")
public class LeaderboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        StringBuilder page = new StringBuilder("<h1>Fewest loops</h1>");
        try {
            StringBuilder table = new StringBuilder("<table><tr><th>Player</th><th>Loops</th><th>Seconds</th></tr>");
            for (String[] row : new ScoreDAO().top10()) {
                table.append("<tr><td>").append(HtmlPage.escape(row[0]))
                     .append("</td><td>").append(row[1]).append("</td><td>").append(row[2]).append("</td></tr>");
            }
            page.append(table).append("</table>");
        } catch (SQLException e) {
            log("Leaderboard failed", e);
            page.append("<p>Cannot reach the database. Check MySQL.</p>");
        }
        page.append("<p><a href='index.html'>Back</a></p>");
        HtmlPage.send(response, page.toString());
    }
}
