package com.ual.actividad02.xml;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Desempaqueta el XML <news> y extrae campos de noticia.
 */
public final class XMLDecoder {
  private XMLDecoder() {
  }

  public static Message decode(String xml) throws Exception {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setNamespaceAware(false);
    Document doc = factory.newDocumentBuilder()
        .parse(new java.io.ByteArrayInputStream(xml.getBytes("UTF-8")));

    String date = text(doc, "date");
    String interest = text(doc, "interest");
    String shortDescription = text(doc, "shortDescription");
    String longDescription = text(doc, "longDescription");
    String tags = text(doc, "tags");

    return new Message(date, interest, shortDescription, longDescription, tags);
  }

  private static String text(Document doc, String tag) {
    NodeList nodes = doc.getElementsByTagName(tag);
    return nodes.getLength() > 0 ? nodes.item(0).getTextContent() : "";
  }
}

