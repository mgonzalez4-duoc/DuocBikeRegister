# DuocBikeRegister

Aplicación de escritorio para el **control de acceso de bicicletas y scooters** al estacionamiento de una sede de Duoc UC. El guardia de portería registra a los estudiantes y sus vehículos, marca cada ingreso y salida, y consulta en todo momento cuántos estacionamientos quedan libres.

Proyecto de examen de la asignatura **Desarrollo Orientado a Objetos**.

![Pantalla de inicio](docs/inicio.png)

## Integrantes

- Marcelo González
- Estefano Bessolo

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 22 | Lenguaje del proyecto |
| JavaFX 21 (FXML + CSS) | Interfaz gráfica |
| Maven | Dependencias y compilación |
| MySQL / MariaDB (XAMPP) | Base de datos |
| JDBC (`mysql-connector-j` 9.5.0) | Conexión entre Java y la base de datos |

## Funcionalidades

| Pantalla | Qué permite |
|---|---|
| **Inicio** | Ver los vehículos dentro, los estacionamientos disponibles, los ingresos y salidas del día, los últimos movimientos y las permanencias de más de 12 horas |
| **Control de acceso** | Buscar por RUT o por número de serie y registrar el ingreso o la salida. Muestra la lista de vehículos que están dentro |
| **Estudiantes y vehículos** | Registrar, editar y eliminar estudiantes, y agregar o eliminar sus bicicletas y scooters |
| **Historial de accesos** | Consultar todas las visitas, con búsqueda por nombre, RUT o serie y filtros por fecha y estado |
| **Exportar** | Exportar estudiantes, vehículos o el historial a **CSV** o **JSON**, y generar un respaldo `.sql` de la base de datos |

## Reglas de negocio

| Regla | Descripción |
|---|---|
| RN-01 | El RUT debe ser válido (dígito verificador con módulo 11) |
| RN-02 | No se puede registrar dos veces el mismo RUT |
| RN-03 | Cada estudiante puede tener como máximo 2 vehículos |
| RN-04 | El número de serie de un vehículo es único |
| RN-05 | Un vehículo que ya está dentro no puede volver a ingresar |
| RN-06 | Un vehículo que no está dentro no puede registrar salida |
| RN-07 | Al registrar la salida se guarda la fecha y hora |
| RN-08 | Un estudiante que está dentro no puede ingresar con otro vehículo |
| RN-09 | No se puede ingresar si el estacionamiento está lleno (50 cupos) |
| RN-10 | No se puede eliminar un estudiante o vehículo que está dentro |

## Requisitos

- **JDK 22** o superior.
- **IntelliJ IDEA** (o cualquier IDE compatible con Maven).
- **XAMPP** con MySQL configurado en el **puerto 3307**, usuario `root` **sin contraseña**.
- **MySQL Workbench** (u otro cliente) para ejecutar el script de la base de datos.

> Para cambiar el puerto de MySQL en XAMPP: *Config* de MySQL → `my.ini` → cambiar `port=3306` por `port=3307` en las secciones `[client]` y `[mysqld]`, y reiniciar MySQL.

## Instalación y ejecución

1. **Clonar el repositorio**
   ```
   git clone https://github.com/mgonzalez4-duoc/DuocBikeRegister.git
   ```
2. **Iniciar MySQL** desde el panel de XAMPP.
3. **Crear la base de datos:** en Workbench, conectarse a `localhost:3307` con el usuario `root` y ejecutar el archivo **`Crea_BD_proyecto.sql`** (raíz del repositorio). Crea la base `duoc_bike_register` con sus tres tablas.
4. *(Opcional)* **Cargar datos de prueba:** ejecutar **`datos-demo.sql`**. Agrega 8 estudiantes, 9 vehículos y 9 visitas, todos ficticios.
5. **Abrir el proyecto:** en IntelliJ, abrir la carpeta `DuocBikeRegister` (la que contiene `pom.xml`) y esperar a que Maven descargue las dependencias.
6. **Ejecutar** la clase `cl.duoc.BikeRegister.Launcher`.

La conexión está definida en `config/ConexionBD.java` (`localhost:3307`, usuario `root`, contraseña vacía).

## Estructura del proyecto

```
DuocBikeRegister/src/main/
├── java/cl/duoc/BikeRegister/
│   ├── Launcher.java, App.java   Punto de entrada y ventana principal
│   ├── config/                   Conexión a la base de datos y constantes del negocio
│   ├── model/                    Entidades, excepciones propias, servicios con las reglas de negocio
│   ├── Repository/               Acceso a datos (DAO), exportadores CSV/JSON y respaldo
│   └── controller/               Controladores de cada pantalla
└── resources/cl/duoc/BikeRegister/
    ├── view/                     Pantallas en FXML
    ├── css/                      Hoja de estilos
    └── img/                      Logotipo
```

La aplicación sigue el patrón **MVC** con capas separadas:

```
Vista (FXML) → Controlador → Servicio (reglas de negocio) → DAO → ConexionBD → MySQL
```

## Conceptos de POO aplicados

- **Herencia y clases abstractas:** `Vehiculo` es abstracta; `Bicicleta` y `Scooter` la extienden con sus propios atributos (aro, eléctrico).
- **Polimorfismo:** cada vehículo implementa `getTipo()`, `getDetalle()` y `describir()` a su manera; `VehiculoDAO` crea una `Bicicleta` o un `Scooter` según el tipo guardado.
- **Interfaces:** `Exportable` (lo que se puede exportar) y `Exportador` (cómo se exporta: `ExportadorCsv`, `ExportadorJson`).
- **Encapsulamiento:** atributos privados con getters y setters, y validaciones en los servicios.
- **Composición:** cada `RegistroAcceso` contiene el `Vehiculo` de esa visita.
- **Excepciones propias:** `BikeRegisterException`, con sus hijas `DatosInvalidosException` y `ReglaNegocioException`, llevan el mensaje de error desde la regla hasta la pantalla.

## Base de datos

| Tabla | Contenido |
|---|---|
| `usuarios` | Estudiantes (llave primaria: RUT) |
| `vehiculos` | Bicicletas y scooters de cada estudiante (serie única) |
| `registros_acceso` | Una fila por visita; `fecha_salida` vacía significa que el vehículo sigue dentro |

Las restricciones (`CHECK`, `UNIQUE`, llaves foráneas con `ON DELETE CASCADE`) están en `Crea_BD_proyecto.sql`.
