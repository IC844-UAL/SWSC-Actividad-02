package com.ual.actividad02.xml;

import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

/**
 * Valida únicamente que el XML esté bien formado (sintaxis).
 */
public final class XMLSyntacticValidator {
  private XMLSyntacticValidator() {
  }

  public static void validate(String xml) throws Exception {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setNamespaceAware(true);

    // Evita cargar DTD externas para reducir riesgos/bloqueos.
    try {
      factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
    } catch (Exception ignored) {
      // Algunas implementaciones no soportan ese feature.
    }

    factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
  }
}

