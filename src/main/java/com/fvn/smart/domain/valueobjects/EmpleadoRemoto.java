package com.fvn.smart.domain.valueobjects;

public record EmpleadoRemoto(
        int id,
        String name,
        String email,
        Company company
) {}
