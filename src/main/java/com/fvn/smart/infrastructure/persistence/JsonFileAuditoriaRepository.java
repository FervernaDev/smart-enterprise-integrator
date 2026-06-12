package com.fvn.smart.infrastructure.persistence;

import com.fvn.smart.domain.models.Empleado;
import com.fvn.smart.domain.repository.AuditoriaRepository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.File;
import java.util.List;
import java.util.Optional;

public class JsonFileAuditoriaRepository implements AuditoriaRepository {

    /**
     * Guarda la lista de empleados procesados en un archivo JSON local con formato limpio.
     */
    @Override
    public void guardarEmpleadosEnArchivo(List<Empleado> empleados) {
        File archivo = new File("auditoria_empleados.json");

        ObjectMapper mapper = JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT) // Activa el formato "pretty-print"
                .findAndAddModules() // Soporte nativo para Records
                .build();

        mapper.writeValue(archivo, empleados);
        System.out.println("\n[OK] Datos exportados correctamente a: " + archivo.getAbsolutePath());
    }


    /**
     * Lee el archivo JSON local y busca un empleado de manera segura por su ID.
     * Si el archivo no existe o el ID no coincide, retorna un Optional vacío.
     */
    @Override
    public  Optional<Empleado> buscarEmpleadoPorId(int id) {
        File archivo = new File("auditoria_empleados.json");

        // Si el archivo aún no ha sido creado, evitamos una excepción devolviendo un Optional vacío
        if (!archivo.exists()) {
            System.err.println("[Error] El archivo de auditoría no existe.");
            return Optional.empty();
        }

        ObjectMapper mapper = JsonMapper.builder()
                .findAndAddModules()
                .build();

        // Leer la lista de empleados desde el archivo
        List<Empleado> empleados = mapper.readValue(archivo, new TypeReference<>() {
        });

        // Buscar el empleado usando Streams de forma funcional
        return empleados.stream()
                .filter(emp -> emp.id() == id)
                .findFirst(); // Retorna automáticamente un Optional<Empleado>

    }

}
