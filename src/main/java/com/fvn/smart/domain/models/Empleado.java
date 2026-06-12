package com.fvn.smart.domain.models;

import com.fvn.smart.domain.enums.Rol;
import com.fvn.smart.domain.valueobjects.Company;

public record Empleado(
        int id,
        String name,
        String email,
        Company company,
        Rol rol,
        double salarioBase
) {}
