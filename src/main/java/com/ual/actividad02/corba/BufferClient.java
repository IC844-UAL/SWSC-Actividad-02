package com.ual.actividad02.corba;

import BufferApp.Buffer;
import BufferApp.BufferHelper;
import org.omg.CORBA.ORB;
import org.omg.CosNaming.NameComponent;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;

/**
 * Cliente CORBA del Buffer (se usa desde los servlets).
 */
public final class BufferClient {
  private BufferClient() {
  }

  public static Buffer connect() {
    String host = System.getProperty("corba.orbInitialHost", "localhost");
    String portStr = System.getProperty("corba.orbInitialPort", "1050");

    int port = Integer.parseInt(portStr);
    String[] orbArgs = new String[]{
        "-ORBInitialHost", host,
        "-ORBInitialPort", String.valueOf(port)
    };

    ORB orb = ORB.init(orbArgs, null);

    try {
      org.omg.CORBA.Object nameServiceObj = orb.resolve_initial_references("NameService");
      NamingContextExt ncRef = NamingContextExtHelper.narrow(nameServiceObj);

      NameComponent[] path = ncRef.to_name("Buffer");
      org.omg.CORBA.Object obj = ncRef.resolve(path);
      return BufferHelper.narrow(obj);
    } catch (Exception e) {
      throw new RuntimeException("No se pudo conectar al Buffer CORBA en " + host + ":" + port, e);
    }
  }
}

