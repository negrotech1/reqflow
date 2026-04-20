package com.COFREM.reqflow.service;

import com.COFREM.reqflow.dto.GlpiTicketResponse;
import org.springframework.stereotype.Service;

@Service
public class GlpiService {

    public GlpiTicketResponse getTicketById(Long id) {

        // Simulación de GLPI con datos reales del ejemplo
        if (id == 75250L) {
            return new GlpiTicketResponse(
                    75250L,
                    "DESARROLLO INTERNO CONSULTA DE CUOTA MONETARIA",
                    "Actualmente el servicio de consulta de cuota monetaria presenta limitaciones en su acceso, lo cual afecta la operación del área. Se requiere implementar un módulo que permita consultar esta información de manera ágil y segura.",
                    "EN_CURSO",
                    "MEDIA",
                    "CARDENAS GONZALEZ JORGE ELIECER",
                    "documentadorsi-2@cofrem.com",
                    "programador_glpi_1"
            );
        }

        // Simulación genérica para cualquier otro ID
        return new GlpiTicketResponse(
                id,
                "Requerimiento de prueba GLPI " + id,
                "Descripción simulada desde GLPI para pruebas de integración.",
                "NUEVO",
                "MEDIA",
                "Usuario GLPI",
                "usuario@empresa.com",
                "programador_glpi_default"
        );
    }
}