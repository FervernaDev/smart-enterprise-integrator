package com.fvn.smart.infrastructure.process;

import com.fvn.smart.domain.models.Empleado;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.fvn.smart.infrastructure.config.ConsoleColor.*;

public class VirtualThreadProcessor {

    /**
     * Simula el alta masiva en la Seguridad Social mostrando el identificador de los hilos virtuales
     * y gestionando de forma segura las interrupciones.
     */
    public static void procesarAltasSeguridadSocial(List<Empleado> empleados) {
        System.out.println(GREEN +"\n=== INICIANDO TRÁMITE DE ALTA (CONCURRENCIA VIRTUAL) ==="+ RESET);

        // 1. Bloque try-with-resources que gestiona el ciclo de vida del executor de hilos virtuales
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Random random = new Random();

            for (Empleado empleado : empleados) {
                // Lanzar cada trámite en un hilo virtual independiente
                executor.submit(() -> {
                    // Capturamos la referencia del hilo virtual actual para mostrar sus detalles internos
                    Thread hiloActual = Thread.currentThread();

                    // Muestra en consola el inicio del trámite y las propiedades del hilo virtual
                    System.out.printf(PURPLE +"[INICIO] Trámite Seguridad Social para: %s (ID: %d) | %s%n"+ RESET,
                            empleado.name(), empleado.id(), hiloActual);

                    try {
                        // Simular la latencia de respuesta del servidor del gobierno
                        int latencia = 500 + random.nextInt(1001); // Entre 500 ms y 1500ms
                        Thread.sleep(latencia);

                        // Muestra en consola el mensaje de éxito final tras la espera
                        System.out.printf(YELLOW +"[ÉXITO] Alta completada para: %s | Rol asignado: %s | %s%n"+ RESET,
                                empleado.name(), empleado.rol(), hiloActual);

                    } catch (InterruptedException e) {
                        System.err.printf(RED_BRIGHT +"[INTERRUPCIÓN] El trámite se canceló abruptamente para: %s%n"+ RESET, empleado.name());
                        // Buena práctica: Restaurar el estado de interrupción del hilo virtual
                        Thread.currentThread().interrupt();
                    }
                });
            }
        } // El try-with-resources hace un close() automático aquí, esperando que terminen todos los hilos

        System.out.println("========================================================");
        System.out.println(GREEN_BRIGHT +"=== TODOS LOS TRÁMITES HAN SIDO PROCESADOS CON ÉXITO ==="+ RESET);
    }
}
