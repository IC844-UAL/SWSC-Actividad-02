package com.ual.actividad02.corba;

import BufferApp.Buffer;
import BufferApp.BufferHelper;
import org.omg.CORBA.ORB;
import org.omg.CosNaming.NameComponent;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;

/**
 * Servidor CORBA para el Buffer.
 *
 * Requiere que el NameService esté iniciado (orbd).
 */
public class BufferServerMain {
  public static void main(String[] args) {
    try {
      String[] orbArgs = args;
      if (orbArgs == null || orbArgs.length == 0) {
        String host = System.getProperty("corba.orbInitialHost", "localhost");
        String portStr = System.getProperty("corba.orbInitialPort", "1050");
        orbArgs = new String[]{
            "-ORBInitialHost", host,
            "-ORBInitialPort", portStr
        };
      }

      ORB orb = ORB.init(orbArgs, null);

      BufferImplementation servant = new BufferImplementation();
      servant.setOrb(orb);

      // En modo oldImplBase, se enlaza el servant mediante orb.connect(...)
      orb.connect(servant);
      org.omg.CORBA.Object ref = servant;
      Buffer bufferRef = BufferHelper.narrow(ref);

      // Bind en NameService bajo el nombre "Buffer"
      org.omg.CORBA.Object nsObj = orb.resolve_initial_references("NameService");
      NamingContextExt ncRef = NamingContextExtHelper.narrow(nsObj);

      NameComponent[] path = ncRef.to_name("Buffer");
      ncRef.rebind(path, ref);

      System.out.println("Buffer CORBA listo. (Nombre: Buffer)");
      System.out.println("Esperando solicitudes...");
      orb.run();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}

