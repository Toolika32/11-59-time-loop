package com.escaperoom.util;

import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

public class HtmlPage {
    public static void send(HttpServletResponse response, String body) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().println("<!DOCTYPE html><html><head><meta charset='UTF-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<title>11:59</title><link rel='stylesheet' href='css/style.css'></head>"
            + "<body><main>" + body + "</main></body></html>");
    }

    
    public static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
