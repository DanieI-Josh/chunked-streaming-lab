package app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@SpringBootApplication
@RestController
public class App {

    @GetMapping("/")
    public String home() {
        return "Servidor funcionando";
    }

    @GetMapping(value = "/api/stream/registros", produces = "application/x-ndjson")
    public ResponseEntity<StreamingResponseBody> registros() {

        StreamingResponseBody body = outputStream -> {
            for (int i = 1; i <= 5000; i++) {

                String json =
                        "{\"id\":" + i +
                        ",\"nome\":\"Registro " + i +
                        "\",\"valor\":" + (i * 10.5) +
                        "}\n";

                outputStream.write(json.getBytes());
                outputStream.flush();

                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        return ResponseEntity.ok()
                .header("X-Accel-Buffering", "no")
                .contentType(MediaType.parseMediaType("application/x-ndjson"))
                .body(body);
    }

    @GetMapping("/api/registros")
    public String registrosNormais() {
        StringBuilder json = new StringBuilder("[");

        for (int i = 1; i <= 5000; i++) {
            json.append("{\"id\":")
                .append(i)
                .append(",\"nome\":\"Registro ")
                .append(i)
                .append("\",\"valor\":")
                .append(i * 10.5)
                .append("}");

            if (i < 5000) {
                json.append(",");
            }
        }

        json.append("]");
        return json.toString();
    }

    @GetMapping(value = "/api/stream/texto", produces = "text/plain;charset=UTF-8")
    public ResponseEntity<StreamingResponseBody> texto(String prompt) {

        if (prompt == null || prompt.isBlank()) {
            prompt = "O streaming de dados permite transmissao progressiva.";
        }

        String mensagem = prompt;

        StreamingResponseBody body = outputStream -> {
            String[] palavras = mensagem.split(" ");

            for (String palavra : palavras) {
                outputStream.write((palavra + " ").getBytes());
                outputStream.flush();

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        return ResponseEntity.ok()
                .header("X-Accel-Buffering", "no")
                .contentType(MediaType.TEXT_PLAIN)
                .body(body);
    }

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}