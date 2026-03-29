package com.ual.actividad02;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

public class EmbeddedTomcatMain {

  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getProperty("http.port", "8080"));

    String docBase = new File("target/webapp").getAbsolutePath();
    if (!new File(docBase).exists()) {
      docBase = new File("src/main/webapp").getAbsolutePath();
    }

    Tomcat tomcat = new Tomcat();
    tomcat.setPort(port);
    tomcat.setBaseDir("target/tomcat");
    // Evita que Tomcat inyecte un web.xml por defecto en el contexto,
    // lo que puede activar el soporte JSP (y fallar si no hay jasper).
    tomcat.setAddDefaultWebXmlToWebapp(false);

    // Usamos addWebapp para que el contenedor cree el conector y enlace el puerto.
    Context context = tomcat.addWebapp("", docBase);
    context.addWelcomeFile("index.html");

    tomcat.addServlet(context, "productor", new com.ual.actividad02.web.ProductorServlet());
    context.addServletMappingDecoded("/productor", "productor", true);

    tomcat.addServlet(context, "consumidor", new com.ual.actividad02.web.ConsumidorServlet());
    context.addServletMappingDecoded("/consumidor", "consumidor", true);

    System.out.println("Tomcat embebido iniciado en http://localhost:" + port + "/");
    tomcat.start();
    tomcat.getServer().await();
  }
}

