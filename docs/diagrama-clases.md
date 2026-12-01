# Diagrama de clases actualizado

Este diagrama refleja el código de la Entrega 2. Los cambios respecto al diagrama de la Entrega 1
(archivo `Entrega1_Analisis_y_Diseno_UML.docx`) están explicados en la sección
**"Cambios respecto al diseño"** del [README](../README.md).

## Modelo de dominio

```mermaid
classDiagram
    direction TB

    class Usuario {
        <<abstract>>
        -int idUsuario
        -String nombre
        -String correo
        -String contrasena
        -boolean sesionActiva
        +getRol() String
        +iniciarSesion(correo, contrasena) boolean
        +cerrarSesion()
        +actualizarDatos(nombre, correo)
    }
    class Cliente {
        -ArrayList~Compra~ historialCompras
        +registrarse(contrasena)
        +realizarCompra(servicio, funcion, asientos) Compra
        +consultarCompras() List~Compra~
    }
    class Administrador {
        +registrarPelicula(servicio, pelicula)
        +modificarPelicula(servicio, pelicula)
        +desactivarPelicula(servicio, pelicula)
        +administrarCines(servicio) List~Cine~
        +administrarSalas(servicio, cine) List~Sala~
        +administrarFunciones(servicio) List~Funcion~
    }
    class Pelicula {
        -int idPelicula
        -int tmdbId
        -String nombre
        -String sinopsis
        -int duracion
        -String clasificacion
        -String genero
        -String posterPath
        -boolean disponible
        +mostrarDetalles() String
        +modificarInformacion(...)
        +cambiarDisponibilidad(boolean)
    }
    class Cine {
        -int idCine
        -String nombre
        -String direccion
        -String ciudad
        +agregarSala(Sala)
        +consultarSalas() List~Sala~
    }
    class Sala {
        -int idSala
        -String nombre
        -int capacidad
        -String tipoSala
        +agregarAsiento(Asiento)
        +consultarAsientos() List~Asiento~
    }
    class Asiento {
        -int idAsiento
        -String fila
        -int numero
        -String tipo
        +mostrarInformacion() String
    }
    class Funcion {
        -int idFuncion
        -LocalDateTime fechaHora
        -double precio
        -boolean disponible
        +consultarAsientosDisponibles(idsVendidos) List~Asiento~
        +verificarDisponibilidad() boolean
        +calcularPrecio(Asiento) double
    }
    class Compra {
        -int idCompra
        -LocalDateTime fecha
        -double total
        -String estado
        +agregarBoleto(Boleto)
        +calcularTotal() double
        +confirmarCompra()
        +rechazarCompra()
    }
    class Boleto {
        -int idBoleto
        -double precio
        -String estado
        -String codigo
        +generarBoleto()
        +mostrarBoleto() String
    }
    class Pago {
        -int idPago
        -double monto
        -String estado
        -LocalDateTime fecha
        +procesarPago(numeroTarjeta) boolean
        +consultarEstado() String
    }

    Usuario <|-- Cliente
    Usuario <|-- Administrador
    Cine "1" *-- "*" Sala
    Sala "1" *-- "*" Asiento
    Pelicula "1" --> "*" Funcion
    Sala "1" --> "*" Funcion
    Cliente "1" --> "*" Compra
    Compra "1" *-- "*" Boleto
    Compra "1" *-- "1" Pago
    Funcion "1" --> "*" Boleto
    Asiento "1" --> "*" Boleto
```

## Servicios y capas

```mermaid
classDiagram
    direction LR

    class ServicioCartelera {
        +listarPeliculas()
        +buscarPelicula(texto)
        +consultarFunciones(pelicula, cine)
    }
    class ServicioCompra {
        +consultarAsientosDisponibles(funcion)
        +validarAsientos(funcion, asientos)
        +crearCompra(cliente, funcion, asientos)
        +procesarCompra(compra, cliente, tarjeta)
    }
    class ServicioAdministracion
    class ServicioAutenticacion
    class ServicioGeneros
    class TmdbCliente {
        +obtenerPopulares(pagina)
        +obtenerEnCartelera(pagina)
        +obtenerProximosEstrenos(pagina)
        +buscarPelicula(titulo, pagina)
        +obtenerDetalle(id)
        +obtenerGeneros()
    }

    ServicioCartelera ..> Pelicula
    ServicioCartelera ..> Funcion
    ServicioCompra ..> Funcion
    ServicioCompra ..> Compra
    ServicioCompra ..> Pago
    ServicioGeneros --> TmdbCliente
    ServicioCartelera --> DAO
    ServicioCompra --> DAO
    ServicioAdministracion --> DAO
    ServicioAutenticacion --> DAO
    Controladores --> ServicioCartelera
    Controladores --> ServicioCompra
    Controladores --> ServicioAdministracion
    Controladores --> TmdbCliente
```
