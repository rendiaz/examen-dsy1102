# Examen Final Transversal – DSY1102

## BiciLog

BiciLog es un servicio de transporte en bicicleta que envía documentos y paquetes.
Hasta ahora llevaba todo en planillas, y eso causaba códigos repetidos y errores en los cobros.

Este proyecto es una aplicación de escritorio que permite registrar las solicitudes de envío, calcular cuánto cuesta cada una y guardar todo en una base de datos.

## Integrantes
- Renata Díaz 
- Bruno Villegas

## Qué puede hacer la aplicación
- Registrar solicitudes y remitentes
- Ver todas las solicitudes en una tabla
- Buscar por código o por nombre del remitente
- Editar y eliminar solicitudes
- Calcular el valor de cada envío

## Variantes asignadas 
- R3: límite de solicitudes activas por tipo de envío
- I1: colores y diseño acordes a BiciLog

## Con qué está hecho
Java 21, JavaFX, Maven y MySQL.

## Cómo usarlo

### Requisitos previos
1. Tener instalado **Java 21** (JDK).
2. Tener instalado **MySQL** (y MySQL Workbench para administrarlo).

### Pasos para la ejecución
1. **Preparar la Base de Datos:** Abre MySQL Workbench, crea un nuevo script y ejecuta el contenido del archivo `schema.sql` que está en la raíz del proyecto. Esto creará la base de datos y los datos de prueba.
2. **Configurar credenciales:** Abre el archivo `ConexionBD.java` (en la carpeta `conexion`) y asegúrate de que el usuario y la contraseña coincidan con los de tu MySQL.
3. **Ejecutar el proyecto:** Abre una terminal en la carpeta del proyecto y escribe:
   ```bash
   mvn clean javafx:run
