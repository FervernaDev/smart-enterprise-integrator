package com.fvn.smart.application.usecase;

import com.fvn.smart.domain.enums.Rol;
import com.fvn.smart.domain.models.Empleado;
import com.fvn.smart.domain.repository.AuditoriaRepository;
import com.fvn.smart.domain.repository.EmpleadoExternalClient;
import com.fvn.smart.domain.valueobjects.EmpleadoRemoto;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProcesarContratacionUseCaseTest {

    private EmpleadoExternalClientMock clientMock;
    private AuditoriaRepositoryMock repositoryMock;
    private ProcesarContratacionUseCase useCase;

    @BeforeEach
    void setUp() {
        clientMock = new EmpleadoExternalClientMock();
        repositoryMock = new AuditoriaRepositoryMock();
        useCase = new ProcesarContratacionUseCase(clientMock, repositoryMock);
    }

    @Test
    void debeFiltrarUsuariosConIdMenorOIgualA8YCalcularRolesCorrectamente() {
        // 1. Crear las compañías usando el Record simplificado de 1 solo parámetro
        List<EmpleadoRemoto> listaSimulada = getRemotoList();
        clientMock.setEmpleadosAOfrecer(listaSimulada);

        // WHEN: Ejecutamos la lógica del caso de uso
        useCase.ejecutar();

        // THEN: Extraemos los datos guardados en el Mock de persistencia
        List<Empleado> guardados = repositoryMock.getEmpleadosGuardados();

        // 1. Validar el filtro (el ID 9 fue descartado)
        assertEquals(2, guardados.size(), "Debería haber contratado exactamente 2 empleados");

        // 2. Validar el empleado ID 1 (Impar -> MANAGER con 45000)
        Empleado emp1 = guardados.stream().filter(e -> e.id() == 1).findFirst().orElseThrow();
        assertEquals(Rol.MANAGER, emp1.rol());
        assertEquals(45000.0, emp1.salarioBase());

        // 3. Validar el empleado ID 2 (Par -> DEVELOPER con 30000)
        Empleado emp2 = guardados.stream().filter(e -> e.id() == 2).findFirst().orElseThrow();
        assertEquals(Rol.DEVELOPER, emp2.rol());
        assertEquals(30000.0, emp2.salarioBase());
    }

    @Test
    void debeEncontrarEmpleadoExistentePorIdDevolviendoOptionalConDatos() {
        // GIVEN: Poblamos previamente el repositorio simulado con un empleado de prueba
        var compania = new com.fvn.smart.domain.valueobjects.Company("Empresa A", "Frase A", "BS A");
        Empleado empleadoExistente = new Empleado(4, "Patricia Lebsack", "patricia@test.com", compania, Rol.DEVELOPER, 30000.0);

        repositoryMock.guardarEmpleadosEnArchivo(List.of(empleadoExistente));

        // WHEN: Buscamos el empleado usando el repositorio
        Optional<Empleado> resultadoOpt = repositoryMock.buscarEmpleadoPorId(4);

        // THEN: Validamos que el Optional no esté vacío y contenga los datos correctos
        org.junit.jupiter.api.Assertions.assertTrue(resultadoOpt.isPresent(), "El empleado con ID 4 debería existir");
        assertEquals("Patricia Lebsack", resultadoOpt.get().name());
        assertEquals(Rol.DEVELOPER, resultadoOpt.get().rol());
    }

    @Test
    void debeDevolverOptionalVacioCuandoElEmpleadoNoExiste() {
        // GIVEN: El repositorio está completamente vacío o no tiene ese ID
        repositoryMock.guardarEmpleadosEnArchivo(List.of());

        // WHEN: Buscamos un ID que sabemos que no existe (ej. 99)
        Optional<Empleado> resultadoOpt = repositoryMock.buscarEmpleadoPorId(99);

        // THEN: Validamos que el Optional retornado esté vacío de forma segura
        org.junit.jupiter.api.Assertions.assertTrue(resultadoOpt.isEmpty(), "El Optional debería estar vacío para un ID inexistente");
    }

    private static @NonNull List<EmpleadoRemoto> getRemotoList() {
        var companyA = new com.fvn.smart.domain.valueobjects.Company("Empresa A", "Frase A", "BS A");
        var companyB = new com.fvn.smart.domain.valueobjects.Company("Empresa B", "Frase B", "BS B");
        var companyC = new com.fvn.smart.domain.valueobjects.Company("Empresa C", "Frase C", "BS C");

        // 2. Instanciar los EmpleadoRemoto pasando estrictamente los 4 argumentos requeridos
        return List.of(
                new EmpleadoRemoto(1, "User Uno", "uno@test.com", companyA),
                new EmpleadoRemoto(2, "User Dos", "dos@test.com", companyB),
                new EmpleadoRemoto(9, "User Nueve", "nueve@test.com", companyC)
        );
    }

    // --- CLASES MOCK AUXILIARES REESTRUCTURADAS ---

    private static class EmpleadoExternalClientMock implements EmpleadoExternalClient {
        private List<EmpleadoRemoto> empleados = new ArrayList<>();

        public void setEmpleadosAOfrecer(List<EmpleadoRemoto> lista) {
            this.empleados = lista;
        }

        @Override
        public List<EmpleadoRemoto> descargarEmpleados() {
            return empleados;
        }
    }

    private static class AuditoriaRepositoryMock implements AuditoriaRepository {
        private List<Empleado> baseDatosEnMemoria = new ArrayList<>();

        public List<Empleado> getEmpleadosGuardados() {
            return baseDatosEnMemoria;
        }

        @Override
        public void guardarEmpleadosEnArchivo(List<Empleado> empleados) {
            this.baseDatosEnMemoria = empleados;
        }

        @Override
        public Optional<Empleado> buscarEmpleadoPorId(int id) {
            // Implementación funcional simulada para cumplir con el contrato de la interfaz
            return baseDatosEnMemoria.stream()
                    .filter(e -> e.id() == id)
                    .findFirst();
        }
    }
}
