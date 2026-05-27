package service;

import config.ConfigLoader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LlmService {

    private final String apiUrl;
    private final String apiKey;
    private final String model;
    private final HttpClient httpClient;

    public LlmService() {
        ConfigLoader.load();
        this.apiUrl = ConfigLoader.get("openrouter.api.url", "https://openrouter.ai/api/v1/chat/completions");
        this.apiKey = ConfigLoader.get("openrouter.api.key", "").trim();
        this.model = ConfigLoader.get("openrouter.model", "deepseek/deepseek-chat-v3-0324:free");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
    }

    public boolean estaConfigurada() {
        return !apiKey.isBlank() && !"TU_API_KEY_AQUI".equalsIgnoreCase(apiKey);
    }

    public String generarDescripcionProducto(String nombre, String descripcionBase) {
        String prompt = "Genera una descripción comercial breve y atractiva para un producto de una tienda de videojuegos y merchandising. " +
                "Nombre del producto: " + nombre + ". " +
                "Información disponible: " + descripcionBase + ". " +
                "Responde solo con la descripción final en español.";
        return enviarPrompt(prompt);
    }

    public String sugerirCategoria(String nombre, String descripcionBase) {
        String prompt = "Sugiere la categoría más adecuada para un producto de una tienda de videojuegos y merchandising. " +
                "Nombre del producto: " + nombre + ". " +
                "Información disponible: " + descripcionBase + ". " +
                "Responde solo con el nombre de la categoría en español.";
        return enviarPrompt(prompt);
    }

    public String enviarPrompt(String prompt) {
        if (!estaConfigurada()) {
            return "La IA no está configurada. Añade tu API Key en config.properties en la clave openrouter.api.key.";
        }

        try {
            String body = construirJson(prompt);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .header("HTTP-Referer", "http://localhost")
                    .header("X-Title", "LevelUp Arcade")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return extraerContenido(response.body());
            }

            return "Error en OpenRouter (" + response.statusCode() + "): " + response.body();

        } catch (IOException e) {
            return "Error de conexión con OpenRouter: " + e.getMessage();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "La petición al servicio de IA fue interrumpida.";
        } catch (Exception e) {
            return "Error procesando la respuesta de IA: " + e.getMessage();
        }
    }

    private String construirJson(String prompt) {
        return "{" +
                "\"model\":\"" + escaparJson(model) + "\"," +
                "\"messages\":[{" +
                "\"role\":\"user\"," +
                "\"content\":\"" + escaparJson(prompt) + "\"" +
                "}]" +
                "}";
    }

    private String extraerContenido(String json) {
        Pattern pattern = Pattern.compile("\\\"content\\\"\\s*:\\s*\\\"(.*?)\\\"");
        Matcher matcher = pattern.matcher(json);

        while (matcher.find()) {
            String contenido = matcher.group(1);
            if (contenido != null && !contenido.isBlank()) {
                return desescaparJson(contenido);
            }
        }

        return "No se pudo extraer contenido de la respuesta del modelo.";
    }

    private String escaparJson(String texto) {
        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private String desescaparJson(String texto) {
        return texto
                .replace("\\n", System.lineSeparator())
                .replace("\\r", "")
                .replace("\\\"", "\"")
                .replace("\\/", "/")
                .replace("\\\\", "\\");
    }
}
