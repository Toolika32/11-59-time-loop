# 11:59
Run: set the password in DBConnection.java, `mvn clean package`, copy `target\time-loop.war` to Tomcat's webapps.
No SQL changes if the room404 version already works (new install: run database.sql).

Story: you are murdered at 11:59 and sent back. Find six traces, keep two, compare three guests,
then hide the weapon, name the killer and wait where they enter.

Flow: game.js -> GameServlet (JSON) -> GameState and Mystery -> ScoreDAO -> MySQL.
The killer is chosen in Java and never sent to the browser.
