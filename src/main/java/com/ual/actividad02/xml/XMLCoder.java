package com.ual.actividad02.xml;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;

/**
 * Empaqueta una noticia en XML con la estructura:
 * <news>
 *   <date>dd/mm/yyyy</date>
 *   <interest>High|Medium|Low</interest>
 *   <shortDescription>...</shortDescription>
 *   <longDescription>...</longDescription>
 *   <tags>...</tags>
 * </news>
 */
public final class XMLCoder {
  private XMLCoder() {
  }

  public static String encodeNews(
      String date,
      String interest,
      String shortDescription,
      String longDescription,
      String tags
  ) throws Exception {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    Document doc = factory.newDocumentBuilder().newDocument();

    Element root = doc.createElement("news");
    doc.appendChild(root);

    Element dateEl = doc.createElement("date");
    dateEl.setTextContent(date);
    root.appendChild(dateEl);

    Element interestEl = doc.createElement("interest");
    interestEl.setTextContent(interest);
    root.appendChild(interestEl);

    Element shortEl = doc.createElement("shortDescription");
    shortEl.setTextContent(shortDescription);
    root.appendChild(shortEl);

    Element longEl = doc.createElement("longDescription");
    longEl.setTextContent(longDescription);
    root.appendChild(longEl);

    Element tagsEl = doc.createElement("tags");
    tagsEl.setTextContent(tags);
    root.appendChild(tagsEl);

    TransformerFactory transformerFactory = TransformerFactory.newInstance();
    Transformer transformer = transformerFactory.newTransformer();
    transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
    transformer.setOutputProperty(OutputKeys.INDENT, "no");

    StringWriter writer = new StringWriter();
    transformer.transform(new DOMSource(doc), new StreamResult(writer));
    return writer.toString();
  }
}

