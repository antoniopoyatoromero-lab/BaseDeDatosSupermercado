# BaseDeDatosSupermercado

Aplicación de escritorio para gestionar un supermercado: productos, clientes y compras. Está hecha con JavaFX y usa JDBC y el patrón MVC.

# Instalación 🔧

1. Importa `B.D/supermercado.sql` en MySQL, por ejemplo desde MySQL Workbench.
2. Copia `connection.xml.dist` como `connection.xml` en la raíz del proyecto y escribe tu usuario y tu contraseña de MySQL.
3. Ejecuta `supermercado.Main` desde IntelliJ, o lanza `mvn clean javafx:run`.

# Funcionalidades 📋

* **Productos:** CRUD completo y búsqueda por nombre, categoría, precio máximo y stock mínimo.
* **Clientes:** CRUD, búsqueda por nombre e historial de compras (carga *eager*).
* **Compras:**
  * Alta de una compra con varios productos en una **transacción**. Inserta la compra y sus líneas, descuenta el stock y actualiza la fecha de acceso del cliente. Si algo falla, se hace *rollback*.
  * Borrado también transaccional, que devuelve el stock.
  * Filtro por fechas, empleado e importe.
* **Consultas avanzadas:** productos más vendidos, ventas por categoría, gasto por cliente (JOIN, LEFT JOIN y GROUP BY) y clientes que han comprado un producto (JOIN de 3 tablas).
* **Control de integridad:** no se puede borrar un producto que aparece en compras ni un cliente que tiene compras. También se comprueban el stock, las claves duplicadas y los rangos de los datos.

# Estructura (MVC) 🗂️

```
supermercado
├── model        -> Producto, Cliente, Compra, LineaCompra, Estadistica
├── dao          -> ProductoDAO, ClienteDAO, CompraDAO, LineaCompraDAO
├── dataAccess   -> ConnectionDB (Singleton), ConnectionProperties, XMLManager
├── controller   -> un controlador por cada vista
├── utils        -> Utils (diálogos y validaciones)
resources/supermercado -> vistas .fxml + estilos.css
B.D              -> script SQL para MySQL
```

# Construido con 🛠️

* Java 25 y Maven: lenguaje y gestor de dependencias.
* JavaFX: interfaz gráfica.
* JDBC: API para conectarse a la base de datos.
* MySQL Connector/J: driver de la base de datos.
* JAXB: lectura del archivo de configuración `connection.xml`.

# Autores ✒️

Creado por Antonio Poyato Romero, Iván Berral Jiménez y Daniel Guinot Carrasco
