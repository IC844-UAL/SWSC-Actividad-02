package com.ual.actividad02.web;

import com.ual.actividad02.corba.BufferClient;
import com.ual.actividad02.xml.XMLCoder;
import com.ual.actividad02.xml.XMLSemanticValidator;
import com.ual.actividad02.xml.XMLSyntacticValidator;

import BufferApp.Buffer;

import javax.servlet.annotation.WebServlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/productor")
public class ProductorServlet extends HttpServlet {

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    response.setContentType("text/html; charset=UTF-8");
    PrintWriter out = response.getWriter();

    String date = request.getParameter("date");
    String interest = request.getParameter("interest");
    String shortDescription = request.getParameter("shortDescription");
    String longDescription = request.getParameter("longDescription");
    String tags = request.getParameter("tags");

    if (isBlank(date) || isBlank(interest) || isBlank(shortDescription) || isBlank(longDescription) || isBlank(tags)) {
      String html = Ui.page(
          "Productor - Error",
          "<div class=\"card\">"
              + "<h2 class=\"result-title\">Error: faltan parametros</h2>"
              + "<div class=\"note\">Se requieren los 5 campos de la noticia.</div>"
              + "</div>"
      );
      out.println(html);
      return;
    }

    try {
      String xmlMensaje = XMLCoder.encodeNews(date, interest, shortDescription, longDescription, tags);

      // Requisito: validar en el servlet antes de llamar a CORBA.
      XMLSyntacticValidator.validate(xmlMensaje);
      XMLSemanticValidator.validate(xmlMensaje);

      Buffer buffer = BufferClient.connect();
      boolean ok = buffer.put(xmlMensaje);
      String rechazoHtml = "";

      String badge = ok
          ? "<span class=\"badge ok\">OK</span>"
          : "<span class=\"badge warn\">Rechazado</span>";

      if (!ok) {
        rechazoHtml = "<div class=\"note\" style=\"margin-top:12px;\">"
            + "<b>Motivo del rechazo:</b> El Buffer rechazo la noticia. "
            + "Suele ocurrir cuando se alcanza el limite de capacidad o por politicas internas del buffer."
            + "</div>";
      }

      String html = Ui.page(
          "Productor - Resultado",
          "<div class=\"card\">"
              + "<h2 class=\"result-title\">Operacion con el Buffer</h2>"
              + badge
              + "<table class=\"fields\">"
              + "<tr><td>Date</td><td>" + Ui.escapeHtml(date) + "</td></tr>"
              + "<tr><td>Interest</td><td>" + Ui.escapeHtml(interest) + "</td></tr>"
              + "<tr><td>Short</td><td>" + Ui.escapeHtml(shortDescription) + "</td></tr>"
              + "<tr><td>Long</td><td>" + Ui.escapeHtml(longDescription) + "</td></tr>"
              + "<tr><td>Tags</td><td>" + Ui.escapeHtml(tags) + "</td></tr>"
              + "</table>"
              + rechazoHtml
              + "<div class=\"note\">XML enviado al Buffer:</div>"
              + "<pre class=\"code\">" + Ui.escapeHtml(xmlMensaje) + "</pre>"
              + "</div>"
      );

      out.println(html);
    } catch (Exception e) {
      String detalle = String.valueOf(e);
      String motivo = "Error general al procesar la noticia.";
      if (detalle.contains("SAXParseException") || detalle.contains("cvc-")) {
        motivo = "La noticia no cumple la estructura/valores del esquema XSD.";
      }
      String html = Ui.page(
          "Productor - Error",
          "<div class=\"card\">"
              + "<h2 class=\"result-title\">Error al procesar la operacion</h2>"
              + "<div class=\"note\"><b>Motivo:</b> " + Ui.escapeHtml(motivo) + "</div>"
              + "<pre class=\"code\">" + Ui.escapeHtml(String.valueOf(e)) + "</pre>"
              + "</div>"
      );
      out.println(html);
    }
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    // Por compatibilidad: si el usuario usa GET, lo tratamos como POST.
    doPost(request, response);
  }

  private static boolean isBlank(String s) {
    return s == null || s.trim().isEmpty();
  }
}

