# Clon de Cinemex - Proyecto final de POO

Aplicación de escritorio en **Java 21 + JavaFX** que simula la compra de boletos de Cinemex.
El catálogo de películas se obtiene de **The Movie Database (TMDB)** y la cartelera, los cines,
las funciones y las compras se guardan en **MySQL**.

- **Alumno:** Carlo Aram Zamora García (matrícula 261718-0)
- **Materia:** Programación Orientada a Objetos
- **Profesor:** Emmanuel Lopez Guerrero
- Documentación de la Entrega 1 (análisis y diseño UML): [`docs/Entrega1_Analisis_y_Diseno_UML.docx`](docs/Entrega1_Analisis_y_Diseno_UML.docx)
- Diagrama de clases actualizado: [`docs/diagrama-clases.md`](docs/diagrama-clases.md)

## Atribución de TMDB

<!-- Coloca aquí el logotipo oficial de TMDB descargado de https://www.themoviedb.org/about/logos-attribution
     como docs/img/tmdb_logo.svg (o .png) y la imagen aparecerá en este README. -->
![Logotipo de TMDB](docs/img/tmdb_logo.svg)

**This product uses the TMDB API but is not endorsed or certified by TMDB.**

## Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Construcción | Maven (patrón MVC) |
| Interfaz gráfica | JavaFX 21 (FXML + CSS) |
| Base de datos | MySQL 8 (Docker o nube) |
| Catálogo | API de TMDB con `java.net.http.HttpClient` y Gson |
| Pruebas | JUnit 5 |

## Requisitos previos

1. JDK 21 y Maven 3.9 o superior.
2. Docker (si vas a usar MySQL en contenedor) o un servidor MySQL 8 en la nube.
3. Una cuenta en [themoviedb.org](https://www.themoviedb.org) con su llave de API.

## Configuración

Las credenciales **no se suben a GitHub**: están en `config.properties`, que está en el `.gitignore`.

1. Copia `config.properties.example` como `config.properties` y llena:
   - `db.url`, `db.usuario`, `db.contrasena`: datos de MySQL.
   - `tmdb.token` (token de lectura, se usa como `Authorization: Bearer`) **o** `tmdb.api_key`.
2. Se ejecuta siempre desde la carpeta raíz del proyecto, que es donde se busca `config.properties`.

### Base de datos con Docker

```bash
cp .env.example .env            # cambia las contraseñas
./scripts/levantar-mysql.sh     # o: docker compose up -d
```

La primera vez, el contenedor ejecuta `sql/schema.sql` (tablas) y `sql/data.sql` (usuarios, cines, salas y asientos de prueba).
Para borrar todo y empezar de cero: `./scripts/levantar-mysql.sh reset`.
Usa en `config.properties` el mismo usuario y contraseña que pusiste en `.env`.

### Base de datos en la nube

Si se usa un servicio en la nube, se ejecutan `sql/schema.sql` y `sql/data.sql` en ese servidor y se pone su URL en `db.url`.
**Proveedor usado:** _(escribir aquí el proveedor, por ejemplo Aiven o Railway, si se usa)_.

## Cómo ejecutar

```bash
mvn clean javafx:run     # abre la aplicación
mvn test                 # corre las pruebas unitarias
```

## Usuarios de prueba (vienen en `data.sql`)

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@cinemex.com` | `Admin123!` |
| Cliente | `cliente@correo.com` | `Cliente123!` |

Las contraseñas se guardan con hash PBKDF2 y sal aleatoria (RNF02). También se pueden registrar clientes nuevos desde la aplicación.

## Cómo usarla (flujo de la demostración)

1. Entra como **administrador**, abre **Catálogo TMDB**, elige una película y pulsa **Importar a la cartelera**.
2. En **Administración → Funciones** programa una función (película, cine, sala, fecha, hora y precio).
3. Cierra sesión (o sigue como visitante): en **Cartelera** aparece la película; abre su detalle → **Ver funciones y comprar**.
4. Elige cine, función y asientos. Para pagar debes iniciar sesión como cliente.
5. Paga con la tarjeta de prueba `4111 1111 1111 1111` (aprobada). Una tarjeta que termine en `0002` se rechaza para probar ese caso.
6. Revisa tus boletos en **Mis compras**.

## Endpoints de TMDB usados

| Funcionalidad | Endpoint | Dónde se usa |
|---|---|---|
| Películas populares | `/3/movie/popular` | Catálogo TMDB → Populares |
| En cartelera | `/3/movie/now_playing` (`region=MX`) | Catálogo TMDB → En cartelera |
| Próximos estrenos | `/3/movie/upcoming` (`region=MX`) | Catálogo TMDB → Próximamente |
| Buscar película | `/3/search/movie` | Barra de búsqueda del catálogo |
| Detalle | `/3/movie/{id}` (`append_to_response=release_dates`) | Pantalla de detalle (sinopsis, duración, géneros, póster, clasificación de México) |
| Géneros | `/3/genre/movie/list` | Filtro por género; se guarda en la tabla `genero` |

- Todas las peticiones usan `language=es-MX`. Los pósters se arman con `https://image.tmdb.org/t/p/w500` + `poster_path`.
- **Paginación:** botones Anterior/Siguiente con "Página x de y".
- **Segundo plano:** las llamadas a la API y a MySQL corren en `Tareas` (basada en `javafx.concurrent.Task`) para no congelar la interfaz.
- **Errores:** sin internet, llave inválida, límite de peticiones o búsqueda sin resultados muestran un mensaje en pantalla (`TmdbException` con mensajes para el usuario).
- **Filtro por género:** TMDB no filtra por género en estos endpoints, así que el filtro se aplica a las películas de la página que se está viendo.
- **TMDB vs. base de datos:** TMDB es el catálogo; MySQL es la cartelera del cine. Solo una película importada (con `tmdb_id` **único**) puede tener funciones.

## Estructura del proyecto (MVC)

```
src/main/java/mx/cinemex/
├── App.java                 Punto de entrada de JavaFX
├── modelo/                  MODELO: clases del diagrama UML (Usuario, Cliente, Pelicula, Funcion, Compra...)
│   └── tmdb/                Objetos que arma Gson con las respuestas de TMDB
├── dao/                     Acceso a MySQL con JDBC (un DAO por entidad)
├── servicio/                Lógica de negocio: ServicioCartelera, ServicioCompra, ServicioAdministracion...
├── tmdb/TmdbCliente.java    Cliente HTTP de la API (devuelve objetos del modelo, no JSON)
├── controlador/             CONTROLADORES: uno por pantalla FXML
├── vista/                   Componentes visuales hechos en código (tarjeta de película, boleto)
├── util/                    Sesión, navegación, tareas en segundo plano, validaciones, seguridad...
└── excepcion/               Excepciones propias

src/main/resources/
├── vista/                   VISTAS: archivos .fxml
└── estilos/cinemex.css      Estilos

sql/                         schema.sql y data.sql
docs/                        Documentación y diagramas
```

**Flujo MVC:** la vista (FXML) llama a un método del controlador → el controlador pide el trabajo a un servicio en segundo plano
→ el servicio usa el modelo y los DAO / `TmdbCliente` → el controlador actualiza la vista con el resultado.

## Reglas de negocio y requisitos y dónde se cumplen

| Regla | Dónde |
|---|---|
| RN01 una función = una película y una sala | Clase `Funcion`, llaves foráneas en `funcion`; `ServicioAdministracion` evita funciones empalmadas en una sala |
| RN02 / RN08 / RNF04 no vender un asiento dos veces | `ServicioCompra.validarAsientos()` + llave única `(id_funcion, id_asiento)` en `boleto` + transacción en `CompraDAO` |
| RN03 compra de un cliente registrado | `ServicioCompra.crearCompra()` y llave foránea `compra.id_cliente` |
| RN06 / RNF06 solo funciones disponibles | `Funcion.verificarDisponibilidad()` y `FuncionDAO.listarDisponibles()` |
| RN07 confirmar solo con pago aprobado | `Compra.confirmarCompra()` |
| RN09 solo el administrador modifica datos | `ServicioAdministracion.exigirAdministrador()` |
| RN10 total = suma de boletos | `Compra.calcularTotal()` |
| RNF02 contraseñas protegidas | `Seguridad` (PBKDF2) |

## Cambios respecto al diseño

Al programar fue necesario ajustar el diseño de la Entrega 1. Todos los cambios están reflejados en [`docs/diagrama-clases.md`](docs/diagrama-clases.md).

| Cambio | Por qué |
|---|---|
| `Pelicula` ahora tiene `tmdbId` y `posterPath` | El catálogo viene de TMDB: `tmdbId` (único) evita duplicar películas y `posterPath` sirve para mostrar el póster. |
| El atributo `contraseña` de `Usuario` se llama `contrasena` y guarda un **hash** | Evitar la ñ en el código y cumplir RNF02. Se agregó `Seguridad` para el hash. |
| `Usuario` tiene `sesionActiva` y el método abstracto `getRol()` | `iniciarSesion()` y `cerrarSesion()` necesitan un estado, y `getRol()` permite guardar Cliente y Administrador en la misma tabla `usuario`. |
| `Sala` tiene una referencia a su `Cine` | Para mostrar el cine de una función sin hacer consultas extra (navegación inversa de la composición). |
| `Funcion.calcularPrecio(Asiento)` aplica 25% extra a asientos VIP; `consultarAsientosDisponibles(Set)` recibe los ids vendidos | Dar uso al tipo de asiento. Los vendidos se consultan en la BD (el asiento no guarda disponibilidad, como se decidió en el diseño), por lo que `Funcion` los recibe ya consultados. |
| `Pago.procesarPago(numeroTarjeta)` recibe la tarjeta; la simulación usa el algoritmo de Luhn y rechaza tarjetas terminadas en `0002` | Poder simular tanto un pago aprobado como uno rechazado. **No se guarda el número de tarjeta.** |
| `Cliente.registrarse(contrasena)` valida y guarda el hash; `Cliente.realizarCompra(servicio, funcion, asientos)` devuelve la compra pendiente | La persistencia se hace en servicios y DAO, no dentro del modelo. El pago se procesa después con `ServicioCompra.procesarCompra()`. |
| Los métodos de `Administrador` reciben un `ServicioAdministracion`; `administrarCines/Salas/Funciones` devuelven las listas a gestionar | Para no meter SQL en el modelo. La clase **nueva** `ServicioAdministracion` hace las altas, bajas y cambios y verifica RN09. |
| `Compra.rechazarCompra()` | Marcar la compra cuando el pago es rechazado. Las compras rechazadas no se guardan en la BD. |
| `Boleto` tiene un constructor `(Funcion, Asiento)` que calcula su precio | El boleto toma su precio de la función y del tipo de asiento. |
| Clases nuevas: `ServicioAutenticacion`, `ServicioGeneros`, `MapaAsientos`, `TmdbCliente`, DAOs, utilidades y excepciones | Infraestructura necesaria para la capa de datos, la API y la interfaz; no cambian el modelo de dominio. |
| Tabla `genero` además de `Pelicula.genero` (texto) | La entrega pide guardar el catálogo de géneros de TMDB; la película conserva su género como texto como estaba en el diseño. |
| Estados (`estado`) como constantes `String` en cada clase | Se respetó el tipo `String` del diseño. |

## Pruebas

`mvn test` ejecuta pruebas unitarias de las reglas de negocio (`Pago`, `Compra`, `Funcion`), de `Seguridad` y de `Validaciones`.

## Pendientes / mejoras posibles

- Generar el código QR del boleto (en el diseño quedó fuera de alcance).
- Pantalla para que el cliente edite sus datos (`Usuario.actualizarDatos()` ya existe en el modelo).
