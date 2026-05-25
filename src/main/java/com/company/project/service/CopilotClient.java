package com.company.project.service;

import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class CopilotClient {

    public String generateProductAssistantResponse(Map<String, Object> context) {
        String message = String.valueOf(context.getOrDefault("message", "Necesito información sobre productos"));
        String customerName = String.valueOf(context.getOrDefault("customerName", "cliente"));
        String interest = String.valueOf(context.getOrDefault("interest", "productos"));
        String budget = String.valueOf(context.getOrDefault("budget", "no especificado"));
        String district = String.valueOf(context.getOrDefault("district", "no especificado"));

        return fallbackResponse(message, customerName, interest, budget, district);
    }

    private String fallbackResponse(String message, String customerName, String interest, String budget, String district) {
        String text = message.toLowerCase();

        if (text.contains("pc") || text.contains("computadora") || text.contains("armada")) {
            return "Hola " + customerName + ". Para tu interés en " + interest + ", te recomiendo una PC armada de gama media desde S/1500, con Ryzen 5 o Intel i5, 16GB RAM y SSD. Stock: disponible. Delivery: sí, podemos enviarla a " + district + ".";
        }

        if (text.contains("laptop") || text.contains("programar") || text.contains("tecnología")) {
            return "Hola " + customerName + ". Según tu interés en tecnología y presupuesto de S/" + budget + ", te recomiendo una laptop Lenovo IdeaPad o ASUS Vivobook. Precio aproximado: desde S/1450. Stock: disponible. Delivery: sí, disponible para " + district + ".";
        }

        return "Hola " + customerName + ". Tenemos productos disponibles en tecnología, hogar y oficina. Puedo mostrarte opciones con precio, stock y envío a domicilio para " + district + ".";
    }
}