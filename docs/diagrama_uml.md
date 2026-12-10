# Diagrama UML de clases – CrediYa

> Se visualiza directamente en GitHub/GitLab, en VS Code (extensión *Markdown Preview Mermaid Support*)
> o pegando el bloque en <https://mermaid.live>.

## 1. Modelo de dominio

```mermaid
classDiagram
    direction LR

    class Identificable {
        <<interface>>
        +getId() int
        +setId(int)
    }

    class Persona {
        <<abstract>>
        -int id
        -String nombre
        -String documento
        -String correo
        +getTipo()* String
        +getDetalle()* String
        +toString() String
    }

    class Empleado {
        -RolEmpleado rol
        -BigDecimal salario
        +getTipo() String
        +getDetalle() String
    }

    class Cliente {
        -String telefono
        +getTipo() String
        +getDetalle() String
    }

    class Prestamo {
        -int id
        -int clienteId
        -int empleadoId
        -BigDecimal monto
        -BigDecimal interes
        -int cuotas
        -LocalDate fechaInicio
        -BigDecimal montoTotal
        -BigDecimal valorCuota
        -BigDecimal saldoPendiente
        -EstadoPrestamo estado
        +validarAbono(BigDecimal)
        +registrarAbono(BigDecimal)
        +cambiarEstado(EstadoPrestamo)
        +getFechaVencimiento() LocalDate
        +getCuotaSugerida() BigDecimal
        +estaActivo() boolean
        +estaVencido(LocalDate) boolean
        +estaEnMora(LocalDate) boolean
        +valorEnMora(LocalDate) BigDecimal
    }

    class Pago {
        -int id
        -int prestamoId
        -LocalDate fechaPago
        -BigDecimal monto
    }

    class RolEmpleado {
        <<enumeration>>
        ASESOR
        ANALISTA
        COBRADOR
        ADMINISTRADOR
    }

    class EstadoPrestamo {
        <<enumeration>>
        PENDIENTE
        PAGADO
    }

    Identificable <|.. Persona
    Identificable <|.. Prestamo
    Identificable <|.. Pago
    Persona <|-- Empleado
    Persona <|-- Cliente
    Empleado --> RolEmpleado
    Prestamo --> EstadoPrestamo
    Cliente "1" <-- "0..*" Prestamo : solicita
    Empleado "1" <-- "0..*" Prestamo : otorga
    Prestamo "1" <-- "0..*" Pago : abona
```

## 2. Persistencia (Repository + Template Method + Factory)

```mermaid
classDiagram
    direction TB

    class Repositorio~T~ {
        <<interface>>
        +guardar(T) T
        +actualizar(T)
        +buscarPorId(int) Optional~T~
        +listar() List~T~
    }

    class ArchivoRepositorio~T~ {
        <<abstract>>
        -Path archivo
        -Map~Integer,T~ datos
        #encabezado()* String
        #aLinea(T)* String
        #desdeCampos(String[])* T
        +reemplazarTodo(Collection~T~)
    }

    class JdbcRepositorio~T~ {
        <<abstract>>
        -ConexionDB conexionDB
        #tabla()* String
        #columnas()* String[]
        #asignarParametros(PreparedStatement, T)*
        #mapear(ResultSet)* T
        +importar(T)
    }

    class RepositorioDual~T~ {
        -JdbcRepositorio~T~ principal
        -ArchivoRepositorio~T~ espejo
        +sincronizar() int
    }

    class RepositorioFactory {
        -Modo modo
        +crear(AppConfig)$ RepositorioFactory
        +empleados() Repositorio~Empleado~
        +clientes() Repositorio~Cliente~
        +prestamos() Repositorio~Prestamo~
        +pagos() Repositorio~Pago~
    }

    class ConexionDB {
        <<singleton>>
        -ConexionDB instancia$
        -Connection conexion
        +inicializar(AppConfig)$ ConexionDB
        +getConexion() Connection
        +ejecutarScript(Path)
    }

    Repositorio <|.. ArchivoRepositorio
    Repositorio <|.. JdbcRepositorio
    Repositorio <|.. RepositorioDual
    RepositorioDual o-- JdbcRepositorio
    RepositorioDual o-- ArchivoRepositorio
    ArchivoRepositorio <|-- EmpleadoArchivoRepositorio
    ArchivoRepositorio <|-- ClienteArchivoRepositorio
    ArchivoRepositorio <|-- PrestamoArchivoRepositorio
    ArchivoRepositorio <|-- PagoArchivoRepositorio
    JdbcRepositorio <|-- EmpleadoJdbcRepositorio
    JdbcRepositorio <|-- ClienteJdbcRepositorio
    JdbcRepositorio <|-- PrestamoJdbcRepositorio
    JdbcRepositorio <|-- PagoJdbcRepositorio
    JdbcRepositorio --> ConexionDB
    RepositorioFactory ..> RepositorioDual : crea
    RepositorioFactory ..> ArchivoRepositorio : crea
```

## 3. Servicios, Strategy y consola

```mermaid
classDiagram
    direction LR

    class CalculadoraInteres {
        <<interface>>
        +nombre() String
        +montoTotal(BigDecimal, BigDecimal, int) BigDecimal
        +valorCuota(BigDecimal, BigDecimal, int) BigDecimal
    }
    class InteresSimple
    class InteresCompuesto
    CalculadoraInteres <|.. InteresSimple
    CalculadoraInteres <|.. InteresCompuesto

    class EmpleadoService {
        +registrar(...) Empleado
        +listar() List~Empleado~
        +buscar(int) Empleado
        +buscarPorDocumento(String) Optional~Empleado~
    }
    class ClienteService {
        +registrar(...) Cliente
        +listar() List~Cliente~
        +buscar(int) Cliente
        +buscarPorNombre(String) List~Cliente~
    }
    class PrestamoService {
        +simular(BigDecimal, BigDecimal, int) Simulacion
        +crear(...) Prestamo
        +listarPorCliente(int) List~Prestamo~
        +cambiarEstado(int, EstadoPrestamo) Prestamo
    }
    class PagoService {
        +registrarAbono(int, BigDecimal, LocalDate) Pago
        +historial(int) List~Pago~
    }
    class ReporteService {
        +filtrar(Predicate~Prestamo~) List~Prestamo~
        +prestamosActivos() List~Prestamo~
        +prestamosVencidos(LocalDate) List~Prestamo~
        +clientesMorosos(LocalDate) List~Moroso~
        +topDeudores(int) Map
        +recaudoPorMes() TreeMap
        +resumen(LocalDate) Resumen
    }

    PrestamoService --> CalculadoraInteres
    PrestamoService --> ClienteService
    PrestamoService --> EmpleadoService
    PagoService --> PrestamoService
    ReporteService --> PrestamoService
    ReporteService --> PagoService
    ReporteService --> ClienteService
    ReporteService --> EmpleadoService

    class Menu {
        <<abstract>>
        #Consola consola
        +titulo()* String
        #opcion(String, Runnable)
        +ejecutar()
    }
    Menu <|-- MenuPrincipal
    Menu <|-- MenuEmpleados
    Menu <|-- MenuClientes
    Menu <|-- MenuPrestamos
    Menu <|-- MenuPagos
    Menu <|-- MenuReportes
    MenuPrincipal o-- Menu : submenús
    MenuEmpleados --> EmpleadoService
    MenuClientes --> ClienteService
    MenuPrestamos --> PrestamoService
    MenuPagos --> PagoService
    MenuReportes --> ReporteService

    class CrediYaException
    CrediYaException <|-- ValidacionException
    CrediYaException <|-- EntidadNoEncontradaException
    CrediYaException <|-- PersistenciaException
```
