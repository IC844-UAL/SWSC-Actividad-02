package com.ual.actividad02.xml;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.File;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.StringReader;

/**
 * Valida semántica con XSD.
 */
public final class XMLSemanticValidator {
  private XMLSemanticValidator() {
  }

  public static void validate(String xml) throws Exception {
    SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);

    // 1) Intento por classpath (WAR / JAR).
    InputStream xsdStream = XMLSemanticValidator.class.getResourceAsStream("/xsd/mensaje.xsd");

    // 2) Fallback para ejecucion local (mvn exec).
    if (xsdStream == null) {
      File f1 = new File("target/classes/xsd/mensaje.xsd");
      if (f1.exists()) {
        xsdStream = new FileInputStream(f1);
      }
    }
    if (xsdStream == null) {
      File f2 = new File("src/main/resources/xsd/mensaje.xsd");
      if (f2.exists()) {
        xsdStream = new FileInputStream(f2);
      }
    }

    if (xsdStream == null) {
      throw new IllegalStateException("No se encontró el XSD: /xsd/mensaje.xsd");
    }

    Schema schema = schemaFactory.newSchema(new StreamSource(xsdStream));
    Validator validator = schema.newValidator();
    validator.validate(new StreamSource(new StringReader(xml)));
  }
}

