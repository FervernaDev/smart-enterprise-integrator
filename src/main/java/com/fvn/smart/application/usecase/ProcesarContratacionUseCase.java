package com.fvn.smart.application.usecase;

import com.fvn.smart.domain.models.Empleado;
import com.fvn.smart.domain.enums.Rol;
import com.fvn.smart.domain.repository.AuditoriaRepository;
import com.fvn.smart.domain.repository.EmpleadoExternalClient;
import com.fvn.smart.domain.valueobjects.EmpleadoRemoto;

import java.util.List;

public class ProcesarContratacionUseCase {
    private final EmpleadoExternalClient client;
    private final AuditoriaRepository repository;

    public ProcesarContratacionUseCase(EmpleadoExternalClient client, AuditoriaRepository repository) {
        this.client = client;
        this.repository = repository;
    }

    public void ejecutar() {
        // 1. Descarga del DTO desde el cliente de aplicación
        List<EmpleadoRemoto> remotos = client.descargarEmpleados();

        // 2. Filtrado y Transformación con Streams y Switch Expresión de Java 21
        List<Empleado> empleadosContratados = remotos.stream()
                .filter(dto -> dto.id() <= 8)
                .map(dto -> {
                    Rol rol = (dto.id() % 2 == 0) ? Rol.DEVELOPER : Rol.MANAGER;
                    double salario = (rol == Rol.DEVELOPER) ? 30000.0 : 45000.0;

                    return new Empleado(
                            dto.id(),
                            dto.name(),
                            dto.email(),
                            dto.company(),
                            rol,
                            salario
                    );
                })
                .toList();

        // 3. Guardado a través de la interfaz del Dominio
        repository.guardarEmpleadosEnArchivo(empleadosContratados);
    }
}
