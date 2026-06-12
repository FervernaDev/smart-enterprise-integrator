package com.fvn.smart.domain.repository;

import com.fvn.smart.domain.valueobjects.EmpleadoRemoto;

import java.util.List;

public interface EmpleadoExternalClient {

    List<EmpleadoRemoto> descargarEmpleados();
}
