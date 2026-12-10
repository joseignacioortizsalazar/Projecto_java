# CrediYa S.A.S. – Sistema de gestión de préstamos y cobros

Aplicación de consola en **Java 17** para gestionar empleados, clientes, préstamos y pagos de CrediYa
S.A.S. La información se guarda en **MySQL (JDBC)** y además en **archivos de texto**
(`data/*.txt`). Si MySQL no está disponible, la aplicación sigue funcionando solo con los archivos.

---

## 1. Funcionalidades

| Módulo | Qué permite |
|---|---|
| **Empleados** | Registrar, listar, consultar por ID o documento, filtrar por rol (ASESOR, ANALISTA, COBRADOR, ADMINISTRADOR). |
| **Clientes** | Registrar, listar, buscar por nombre y consultar los préstamos asociados con el saldo total. |
| **Préstamos** | Simular, crear (asociando cliente y empleado), calcular **monto total** y **cuota mensual**, ver el detalle, listar por estado y cambiar el estado (PENDIENTE / PAGADO). |
| **Pagos** | Registrar abonos (actualiza el saldo; al llegar a cero el préstamo pasa a **PAGADO**), ver el histórico por préstamo y el histórico general. |
| **Reportes** | Resumen de cartera, préstamos activos, **vencidos**, **en mora**, **clientes morosos**, top 5 deudores, recaudo por mes, capital colocado por empleado y préstamos mayores a un monto (todo con **lambdas y Stream API**). |

### Reglas de negocio

* **Interés**: el campo `interes` es la **tasa mensual en %**. Por defecto se usa interés simple:
  `monto_total = monto × (1 + tasa/100 × cuotas)` y `cuota = monto_total / cuotas`.
  Con `prestamo.calculo=frances` en la configuración se usa cuota fija con interés compuesto.
* **Abono**: debe ser mayor que 0, no superar el saldo y no tener fecha anterior al inicio del préstamo.
  La última cuota sugerida es el saldo exacto, para que no queden centavos por el redondeo.
* **Vencido**: préstamo PENDIENTE cuya fecha de última cuota (`fecha_inicio + cuotas meses`) ya pasó.
* **En mora**: préstamo PENDIENTE en el que lo pagado es menor que las cuotas ya exigibles
  (la primera cuota vence un mes después del inicio).
* **Cliente moroso**: cliente con al menos un préstamo en mora.
* **Cambio manual a PAGADO** con saldo > 0: se pide confirmación y el saldo queda en cero
  (ajuste o condonación). No se puede volver a PENDIENTE un préstamo sin saldo.
* El documento de empleados y clientes es único. Se validan correo, teléfono y documento.

---

## 2. Estructura del proyecto

```
Projecto_java/
├── config/config.properties      ← conexión MySQL, carpeta de datos, tipo de interés
├── data/                         ← archivos generados (empleados.txt, clientes.txt, prestamos.txt, pagos.txt)
├── docs/diagrama_uml.md          ← diagramas UML (Mermaid)
├── lib/mysql-connector-j-9.1.0.jar
├── sql/
│   ├── crediya_db.sql            ← script del esquema (ajustado)
│   ├── datos_prueba.sql          ← datos de ejemplo
│   └── consultas_reportes.sql    ← consultas SQL equivalentes a los reportes
├── src/main/java/com/crediya/
│   ├── Main.java                 ← arma las dependencias y lanza el menú
│   ├── config/                   ← AppConfig, ConexionDB (Singleton)
│   ├── model/                    ← Persona (abstracta), Empleado, Cliente, Prestamo, Pago, enums
│   ├── exception/                ← CrediYaException y subclases
│   ├── repository/               ← Repositorio<T>, RepositorioDual, RepositorioFactory
│   │   ├── archivo/              ← repositorios sobre archivos .txt
│   │   └── jdbc/                 ← repositorios MySQL (PreparedStatement)
│   ├── service/                  ← lógica de negocio y reportes (Stream API)
│   │   └── calculo/              ← CalculadoraInteres (Strategy)
│   ├── ui/                       ← Consola (entrada validada y tablas)
│   │   └── menu/                 ← menús de cada módulo
│   └── util/                     ← Formato (moneda COP), Validador
├── pom.xml
├── run.sh / run.bat              ← compilar y ejecutar sin Maven
└── README.md
```

---

## 3. Requisitos

* JDK **17** o superior.
* MySQL **8** (opcional: sin él la aplicación funciona solo con archivos).
* Maven 3.6+ (opcional; también se puede usar `run.sh`/`run.bat`).

---

## 4. Configuración de la base de datos

1. Edite `config/config.properties` con su usuario y contraseña:

   ```properties
   db.url=jdbc:mysql://localhost:3306/crediya_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota
   db.usuario=workbench
   db.password=campusland_123
   ```

2. El usuario necesita permisos sobre `crediya_db`. Por ejemplo, como administrador de MySQL:

   ```sql
   CREATE USER IF NOT EXISTS 'workbench'@'localhost' IDENTIFIED BY 'campusland_123';
   GRANT ALL PRIVILEGES ON crediya_db.* TO 'workbench'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **No es necesario ejecutar el script manualmente**: al iniciar, la aplicación crea la base de datos y
   las tablas si no existen (`db.crear_esquema=true`). Si prefiere hacerlo desde Workbench, ejecute
   `sql/crediya_db.sql` y, si quiere datos de ejemplo, `sql/datos_prueba.sql`.

### Cómo se sincronizan MySQL y los archivos

* **Con MySQL disponible**, cada registro se guarda primero en MySQL (que asigna el `id`) y luego se copia
  al archivo `.txt`. Las consultas se leen de MySQL.
* Al iniciar: si una tabla está **vacía** y su archivo tiene datos, los registros del archivo **se migran
  a MySQL** conservando los ids. En los demás casos el archivo se regenera a partir de MySQL.
* **Sin MySQL**, se muestra un aviso y todo se guarda solo en los archivos.

Los archivos usan una línea por registro con campos separados por `;`:

```
# id;nombre;documento;rol;correo;salario
1;Laura Gómez;1020304050;ASESOR;laura.gomez@crediya.com;3200000
```

---

## 5. Ejecución

**Opción A – script (sin Maven)**

```bash
./run.sh          # Linux / macOS
run.bat           # Windows
```

**Opción B – Maven**

```bash
mvn compile exec:java              # ejecutar
mvn package                        # genera target/crediya.jar con el driver incluido
java -jar target/crediya.jar
```

Ejecute siempre desde la carpeta raíz del proyecto (ahí están `config/`, `sql/` y `data/`).
Cualquier valor de la configuración se puede cambiar al ejecutar, por ejemplo
`java -Ddb.habilitada=false -jar target/crediya.jar` para trabajar solo con archivos.

---

## 6. Ejemplos de uso

### Menú principal

```
═══════════════════════════════════════════════════════════════════
  CREDIYA S.A.S. · Gestión de préstamos y cobros   [MySQL + archivos]
═══════════════════════════════════════════════════════════════════
  1. Módulo de Empleados
  2. Módulo de Clientes
  3. Módulo de Préstamos
  4. Módulo de Pagos
  5. Módulo de Reportes
  0. Salir
```

### Crear un préstamo

```
ID del cliente: 1
ID del empleado que otorga: 1
Monto a prestar: 1000000
Interés mensual (%): 2
Número de cuotas (meses): 12
Fecha de inicio [yyyy-MM-dd, Enter = hoy]: 2026-01-15
  Intereses:       $240.000,00
  Monto total:     $1.240.000,00
  Cuota mensual:   $103.333,33
¿Confirmar el préstamo para Juan Martínez otorgado por Laura Gómez? (s/n): s
✔ Préstamo #1 creado. Vence el 2027-01-15.
```

### Registrar un abono

```
ID del préstamo: 1
  Saldo pendiente: $1.240.000,00 · cuota sugerida: $103.333,33
Valor del abono [Enter = cuota sugerida]:
Fecha del pago [yyyy-MM-dd, Enter = hoy]: 2026-02-15
✔ Pago #1 registrado. Nuevo saldo: $1.136.666,67 · estado PENDIENTE.
```

### Errores controlados

```
✖ Ya existe un empleado con documento 52123456.
✖ Correo inválido: correo-malo
✖ El préstamo #4 ya está pagado.
✖ El abono ($9.999.999,00) supera el saldo pendiente ($1.000.000,00).
```

### Reporte de clientes morosos (con fecha 2026-12-10)

```
+----+-----------------+------------+-------------------+---------------+-------------+
| ID | Cliente         | Teléfono   | Préstamos en mora | Valor en mora | Saldo total |
+----+-----------------+------------+-------------------+---------------+-------------+
|  1 | Juan Martínez   | 3001234567 |                 1 |   $413.333,32 | $620.000,02 |
|  2 | María Rodríguez | 3109876543 |                 1 |   $363.333,32 | $363.333,34 |
+----+-----------------+------------+-------------------+---------------+-------------+
```

---

## 7. Conceptos aplicados

| Concepto | Dónde |
|---|---|
| **Herencia** | `Persona` (abstracta) → `Empleado`, `Cliente`; `ArchivoRepositorio`/`JdbcRepositorio` → repositorios concretos; `Menu` → menús; `CrediYaException` → subclases. |
| **Polimorfismo** | `getTipo()` y `getDetalle()` en `Persona`; `Repositorio<T>` con tres implementaciones; `CalculadoraInteres` con dos fórmulas. |
| **Encapsulamiento** | Atributos privados; el saldo de `Prestamo` solo cambia con `registrarAbono()` o `cambiarEstado()`. |
| **Colecciones** | `TreeMap` en repositorios de archivo, `EnumMap`, `LinkedHashMap`, `List`, `Optional`. |
| **Archivos** | `java.nio.file.Files` con UTF-8, lectura y escritura por líneas. |
| **JDBC** | `PreparedStatement`, llaves generadas, `try-with-resources`, `SQLException` envuelta en `PersistenciaException`. |
| **Lambdas / Streams** | `ReporteService` (`filter`, `groupingBy`, `reducing`, `sorted`, `limit`), tablas de consola con `Function<T, Object>`, opciones de menú como `Runnable`. |
| **SOLID** | **S**: cada capa tiene una sola responsabilidad. **O**: nuevas fórmulas de interés sin tocar `PrestamoService`. **L**: cualquier `Repositorio<T>` es intercambiable. **I**: interfaces pequeñas. **D**: los servicios dependen de `Repositorio<T>`, no de JDBC ni de archivos. |
| **Patrones** | Singleton (`ConexionDB`), Factory (`RepositorioFactory`), Repository, Strategy (`CalculadoraInteres`), Template Method (repositorios base). |
| **Excepciones** | Jerarquía propia no comprobada; el menú las captura y muestra el mensaje sin cerrar la aplicación. |

El diagrama de clases está en [docs/diagrama_uml.md](docs/diagrama_uml.md).
