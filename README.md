# Actividad 02 (Servicios y Componentes)

Este proyecto está preparado para compilar con **Maven** (sin Eclipse) y usar **Tomcat embebido** desde código Java.

## Requisitos
- Java 8 (ya lo tienes)
- Herramientas CORBA del JDK (`idlj`, `orbd`) en el `PATH`
- Internet solo la primera vez (para descargar Maven si no está instalado)

## Compilar
En PowerShell, dentro de esta carpeta:

```powershell
.\mvnw.cmd -q clean package
```

## Ejecutar Tomcat (embebido)
```powershell
.\mvnw.cmd -q exec:java@run-web
```
Abrir: `http://localhost:8080/`

## Ejecutar ORB y Servidor CORBA (antes de usar la web)
1. Iniciar el NameService:
```powershell
orbd -ORBInitialPort 1050 -ORBInitialHost localhost
```
2. Lanzar el servidor CORBA:
```powershell
.\mvnw.cmd -q exec:java@run-buffer-server
```

Luego usa las URLs de `index.html`:
- `POST /productor`
- `GET /consumidor`

