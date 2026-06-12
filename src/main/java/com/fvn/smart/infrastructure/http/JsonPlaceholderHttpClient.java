package com.fvn.smart.infrastructure.http;

import com.fvn.smart.domain.repository.EmpleadoExternalClient;
import com.fvn.smart.domain.valueobjects.EmpleadoRemoto;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class JsonPlaceholderHttpClient implements EmpleadoExternalClient {

    /**
     * Conecta a la API, descarga el JSON de usuarios y lo transforma
     * en una lista inmutable de EmpleadoRemoto.
     */
    @Override
    public List<EmpleadoRemoto> descargarEmpleados() {

        String apiUrl = "https://jsonplaceholder.typicode.com/users";

        // 1. Crear el HttpClient y realizar la petición GET
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .GET()
                    .build();


            try {
                HttpResponse<String>response = client.send(request, HttpResponse.BodyHandlers.ofString());
                // Verificar que la API respondió correctamente (Código 200 OK)
                if (response.statusCode() != 200) {
                    throw new RuntimeException("Error en la API. Código de estado: " + response.statusCode());
                }

                // 2. Configurar el ObjectMapper inmutable de Jackson 3
                ObjectMapper mapper = JsonMapper.builder()
                        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES) // Ignora campos que no necesitamos
                        .findAndAddModules() // Activa soporte nativo para Records
                        .build();

                // 3. Deserializar el JSON plano en la estructura DTO mapeada
                List<EmpleadoRemoto> listaModificable = mapper.readValue(
                        response.body(),
                        new TypeReference<>() {
                        }
                );

                // 4. Retornar como una lista completamente inmutable usando la API de Java moderna
                return List.copyOf(listaModificable);
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(e);
            }


        }
    }

}
