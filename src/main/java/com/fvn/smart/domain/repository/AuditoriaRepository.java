package com.fvn.smart.domain.repository;

import com.fvn.smart.domain.models.Empleado;

import java.util.List;
import java.util.Optional;

public interface AuditoriaRepository {

    void guardarEmpleadosEnArchivo(List<Empleado> empleados);

    Optional<Empleado> buscarEmpleadoPorId(int id);
}
