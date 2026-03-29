package com.ual.actividad02.web;

import com.ual.actividad02.corba.BufferClient;
import com.ual.actividad02.xml.Message;
import com.ual.actividad02.xml.XMLDecoder;

import BufferApp.Buffer;

import javax.servlet.annotation.WebServlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.omg.CORBA.StringHolder;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/consumidor")
public class ConsumidorServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    response.setContentType("text/html; charset=UTF-8");
    PrintWriter out = response.getWriter();

    String accion = request.getParameter("accion");
    if (accion == null || accion.trim().isEmpty()) {
      accion = "get";
    }

    String modo = request.getParameter("modo");
    if (modo == null || modo.trim().isEmpty()) {
      modo = "ambos";
    }

    try {
      Buffer buffer = BufferClient.connect();

      // Settings: actualizar limite del buffer dinamicamente
      if ("setLimit".equalsIgnoreCase(accion)) {
        String limitStr = request.getParameter("limit");
        int limit = 0;
        try {
          limit = Integer.parseInt(limitStr);
        } catch (Exception ignored) {
          limit = 0;
        }

        boolean okLimit = buffer.setLimit(limit);
        String status = okLimit ? "ok" : "error";
        String msg = okLimit
            ? "Limit updated to " + limit
            : "Invalid limit. Please use a number greater than 0.";
        String redirectUrl = "settings.html?status="
            + URLEncoder.encode(status, StandardCharsets.UTF_8.name())
            + "&msg=" + URLEncoder.encode(msg, StandardCharsets.UTF_8.name());
        response.sendRedirect(redirectUrl);
        return;
      }

      StringHolder xmlHolder = new StringHolder();
      boolean ok;
      if ("read".equalsIgnoreCase(accion)) {
        ok = buffer.read(xmlHolder);
      } else {
        ok = buffer.get(xmlHolder);
      }

      if (!ok) {
        String html = resultOnlyBody(
            "<div class=\"card\">"
                + "<h2 class=\"result-title\">No se pudo leer del buffer</h2>"
                + "<span class=\"badge warn\">Sin datos</span>"
                + "<div class=\"note\">Puede que falten elementos (politicas del buffer) o que la operacion no este permitida en este estado.</div>"
                + "</div>"
        );
        out.println(html);
        return;
      }

      String xml = xmlHolder.value;
      Message msg = XMLDecoder.decode(xml);

      String badge = "<span class=\"badge ok\">OK</span>";
      String inner;
      if ("elemento".equalsIgnoreCase(modo)) {
        inner = "<table class=\"fields\">"
            + "<tr><td>Short</td><td>" + Ui.escapeHtml(msg.getShortDescription()) + "</td></tr>"
            + "</table>";
      } else {
        inner = "<table class=\"fields\">"
            + "<tr><td>Date</td><td>" + Ui.escapeHtml(msg.getDate()) + "</td></tr>"
            + "<tr><td>Interest</td><td>" + Ui.escapeHtml(msg.getInterest()) + "</td></tr>"
            + "<tr><td>Short</td><td>" + Ui.escapeHtml(msg.getShortDescription()) + "</td></tr>"
            + "<tr><td>Long</td><td>" + Ui.escapeHtml(msg.getLongDescription()) + "</td></tr>"
            + "<tr><td>Tags</td><td>" + Ui.escapeHtml(msg.getTags()) + "</td></tr>"
            + "</table>";
      }

      String html = resultOnlyBody(
          "<div class=\"card\">"
              + "<h2 class=\"result-title\">Noticia obtenida</h2>"
              + badge
              + inner
              + "<div class=\"note\">XML recibido:</div>"
              + "<pre class=\"code\">" + Ui.escapeHtml(xml) + "</pre>"
              + "</div>"
      );
      out.println(html);
    } catch (Exception e) {
      if ("setLimit".equalsIgnoreCase(accion)) {
        String redirectUrl = "settings.html?status=error&msg="
            + URLEncoder.encode("Could not update limit.", StandardCharsets.UTF_8.name());
        response.sendRedirect(redirectUrl);
        return;
      }
      String html = resultOnlyBody(
          "<div class=\"card\">"
              + "<h2 class=\"result-title\">Error al procesar la operacion</h2>"
              + "<pre class=\"code\">" + Ui.escapeHtml(String.valueOf(e)) + "</pre>"
              + "</div>"
      );
      out.println(html);
    }
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    doGet(request, response);
  }

  private static String resultOnlyBody(String innerHtml) {
    StringBuilder sb = new StringBuilder();
    sb.append("<!doctype html>");
    sb.append("<html lang=\"es\">");
    sb.append("<head>");
    sb.append("<meta charset=\"utf-8\"/>");
    sb.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"/>");
    sb.append("<link rel=\"stylesheet\" href=\"style.css\"/>");
    sb.append("</head>");
    sb.append("<body>");
    sb.append("<div class=\"container\">");
    sb.append(innerHtml);
    sb.append("</div>");
    sb.append("</body>");
    sb.append("</html>");
    return sb.toString();
  }
}

