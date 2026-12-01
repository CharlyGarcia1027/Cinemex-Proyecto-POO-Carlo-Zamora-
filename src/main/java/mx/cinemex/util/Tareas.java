package mx.cinemex.util;

import javafx.concurrent.Task;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Ejecuta trabajo pesado (llamadas a la API y consultas a MySQL) en segundo plano para
 * que la interfaz no se congele. Los callbacks se ejecutan en el hilo de JavaFX,
 * así que ahí ya se pueden tocar los controles.
 */
public final class Tareas {

    private static final ExecutorService EJECUTOR = Executors.newFixedThreadPool(4, runnable -> {
        Thread hilo = new Thread(runnable, "cinemex-tarea");
        hilo.setDaemon(true);       // para que no impida cerrar la aplicación
        return hilo;
    });

    private Tareas() {
    }

    public static <T> void ejecutar(Callable<T> trabajo, Consumer<T> alTerminar, Consumer<Throwable> alFallar) {
        Task<T> tarea = new Task<>() {
            @Override
            protected T call() throws Exception {
                return trabajo.call();
            }
        };
        tarea.setOnSucceeded(evento -> alTerminar.accept(tarea.getValue()));
        tarea.setOnFailed(evento -> alFallar.accept(tarea.getException()));
        EJECUTOR.execute(tarea);
    }

    /** Igual que ejecutar(), para trabajos que no regresan nada. */
    public static void ejecutarSinResultado(Runnable trabajo, Runnable alTerminar, Consumer<Throwable> alFallar) {
        ejecutar(() -> {
            trabajo.run();
            return null;
        }, resultado -> alTerminar.run(), alFallar);
    }
}
