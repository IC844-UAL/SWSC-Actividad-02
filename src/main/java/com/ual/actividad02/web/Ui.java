package com.ual.actividad02.web;

/**
 * Utilidades mínimas para renderizar una página HTML con el mismo estilo.
 */
public final class Ui {
  private Ui() {
  }

  public static String page(String title, String innerHtml) {
    StringBuilder sb = new StringBuilder();
    sb.append("<!doctype html>");
    sb.append("<html lang=\"es\">");
    sb.append("<head>");
    sb.append("<meta charset=\"utf-8\"/>");
    sb.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"/>");
    sb.append("<title>").append(escapeHtml(title)).append("</title>");
    sb.append("<link rel=\"stylesheet\" href=\"style.css\"/>");
    sb.append("</head>");
    sb.append("<body>");
    sb.append("<div class=\"container\">");
    sb.append("<div class=\"topbar\">");
    sb.append("<h1>").append(escapeHtml(title)).append("</h1>");
    sb.append("</div>");
    sb.append(innerHtml);
    sb.append("<div class=\"footer\"><a href=\"./\">Volver al inicio</a></div>");
    sb.append("</div>");
    sb.append("</body>");
    sb.append("</html>");
    return sb.toString();
  }

  public static String escapeHtml(String s) {
    if (s == null) return "";
    return s.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;");
  }
}

