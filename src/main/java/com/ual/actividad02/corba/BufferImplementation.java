package com.ual.actividad02.corba;

import BufferApp._BufferImplBase;
import org.omg.CORBA.StringHolder;
import org.omg.CORBA.ORB;

import com.ual.actividad02.xml.XMLSemanticValidator;
import com.ual.actividad02.xml.XMLSyntacticValidator;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Implementacion del buffer CORBA.
 * - FIFO: put agrega al final, get/read usan la cabecera.
 * - Politicas aproximadas segun el enunciado:
 *   * size < 3: solo put
 *   * 3 <= size <= 5: put, get, read
 *   * size > 5: get, read (put deshabilitado)
 */
public class BufferImplementation extends _BufferImplBase {
  private final Object lock = new Object();
  private final Queue<String> buffer = new ArrayDeque<String>();

  private int maxElementos = 10;
  private ORB orb;

  public void setOrb(ORB orb) {
    this.orb = orb;
  }

  @Override
  public boolean put(String elemento) {
    if (elemento == null) return false;

    synchronized (lock) {
      int size = buffer.size();
      if (size >= maxElementos) {
        return false;
      }

      // El buffer valida que el XML sea correcto antes de almacenarlo.
      try {
        XMLSyntacticValidator.validate(elemento);
        XMLSemanticValidator.validate(elemento);
      } catch (Exception e) {
        return false;
      }

      buffer.add(elemento);
      return true;
    }
  }

  @Override
  public boolean get(StringHolder elemento) {
    synchronized (lock) {
      int size = buffer.size();
      if (size < 3) {
        if (elemento != null) {
          elemento.value = "";
        }
        return false; // En fase "poca informacion", no se observa ni consume.
      }

      if (buffer.isEmpty()) {
        if (elemento != null) {
          elemento.value = "";
        }
        return false;
      }

      String v = buffer.remove();
      if (elemento != null) {
        elemento.value = v;
      }
      return true;
    }
  }

  @Override
  public boolean read(StringHolder elemento) {
    synchronized (lock) {
      int size = buffer.size();
      if (size < 3) {
        if (elemento != null) {
          elemento.value = "";
        }
        return false;
      }
      if (buffer.isEmpty()) {
        if (elemento != null) {
          elemento.value = "";
        }
        return false;
      }

      String v = buffer.peek();
      if (elemento != null) {
        elemento.value = v;
      }
      return true;
    }
  }

  @Override
  public boolean setLimit(int limit) {
    if (limit <= 0) {
      return false;
    }
    synchronized (lock) {
      this.maxElementos = limit;
      // Si el nuevo limite es menor que el tamano actual, no borramos nada:
      // simplemente bloqueamos futuros put() hasta que baje por debajo del limite.
      return true;
    }
  }

  @Override
  public void shutdown() {
    try {
      if (orb != null) {
        orb.shutdown(false);
      }
    } catch (Exception ignored) {
      // Si falla, no importa: es un cierre de servicio.
    }
  }
}

