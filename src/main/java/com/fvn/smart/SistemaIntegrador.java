package com.fvn.smart;

import com.fvn.smart.domain.enums.Rol;
import com.fvn.smart.domain.models.Empleado;
import com.fvn.smart.domain.valueobjects.EmpleadoRemoto;
import com.fvn.smart.infrastructure.http.JsonPlaceholderHttpClient;
import com.fvn.smart.infrastructure.persistence.JsonFileAuditoriaRepository;

import java.util.List;

import static com.fvn.smart.infrastructure.config.ConsoleColor.RED;
import static com.fvn.smart.infrastructure.config.ConsoleColor.RESET;
import static com.fvn.smart.infrastructure.process.VirtualThreadProcessor.procesarAltasSeguridadSocial;

public class SistemaIntegrador {
    private static final JsonPlaceholderHttpClient client = new JsonPlaceholderHttpClient();
    private static final JsonFileAuditoriaRepository repository = new JsonFileAuditoriaRepository();

    public static void main(String[] args) {
        try {
            // 1. Descarga e Inmutabilidad
            List<EmpleadoRemoto> descargados = client.descargarEmpleados();

            // 2. Filtrado y Transformación con Streams (IDs <= 8, Roles y Salarios)
            List<Empleado> empleadosContratados = descargados.stream()
                    .filter(emp -> emp.id() <= 8)
                    .map(emp -> {
                        Rol rol = (emp.id() % 2 == 0) ? Rol.DEVELOPER : Rol.MANAGER;
                        double salario = (rol == Rol.DEVELOPER) ? 30000.0 : 45000.0;
                        return new Empleado(emp.id(), emp.name(), emp.email(), emp.company(), rol, salario);
                    })
                    .toList();

            // 3. Almacenamiento local en JSON formateado
            repository.guardarEmpleadosEnArchivo(empleadosContratados);

            // 4. Concurrencia Avanzada con Hilos Virtuales de Java 21
            procesarAltasSeguridadSocial(empleadosContratados);

        } catch (Exception e) {
            System.err.println(RED +"Error en la ejecución global: "+ RESET + e.getMessage());
        }
    }


}
