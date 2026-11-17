package fr.formation.musicstore.repository;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import fr.formation.musicstore.MusicstoreApplication;
import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;

class H2DurabilityTests {
    @TempDir private Path directory;

    @Test
    void committedRowsSurviveImmediateProcessTermination() throws Exception {
        String url = "jdbc:h2:file:" + directory.resolve("durable").toString().replace('\\', '/');
        Path marker = directory.resolve("committed.txt");
        Path log = directory.resolve("worker.log");
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        var process = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", executable).toString(),
                "-Dspring.devtools.restart.enabled=false", "-cp", System.getProperty("java.class.path"),
                Worker.class.getName(), url, marker.toString())
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            Instant deadline = Instant.now().plusSeconds(45);
            while (!Files.exists(marker) && Instant.now().isBefore(deadline) && process.isAlive()) {
                Thread.sleep(25);
            }
            assertThat(Files.exists(marker)).as("Worker must commit successfully: " + Files.readString(log)).isTrue();
        } finally {
            process.destroyForcibly();
            assertThat(process.waitFor(15, TimeUnit.SECONDS)).isTrue();
        }
        Long id = Long.valueOf(Files.readString(marker).strip());
        try (var application = start(url)) {
            var saved = application.getBean(InstrumentRepository.class).findById(id).orElseThrow();
            assertThat(saved.getNom()).isEqualTo("Durable");
            assertThat(saved.getPrix()).isEqualByComparingTo("12.25");
        }
    }

    private static ConfigurableApplicationContext start(String url) {
        return new SpringApplicationBuilder(MusicstoreApplication.class).web(WebApplicationType.NONE)
                .run("--spring.datasource.url=" + url, "--spring.jpa.hibernate.ddl-auto=update",
                        "--spring.profiles.active=restart-check", "--spring.main.banner-mode=off", "--logging.level.root=WARN");
    }

    public static class Worker {
        public static void main(String[] args) throws Exception {
            var application = start(args[0]);
            var saved = application.getBean(InstrumentRepository.class).create(new Instrument(null,
                    "Durable", "Fender", TypeInstrument.GUITARE, new BigDecimal("12.25"), 3, null));
            Path marker = Path.of(args[1]);
            Path temporary = marker.resolveSibling("committed.tmp");
            Files.writeString(temporary, saved.getId().toString());
            Files.move(temporary, marker, StandardCopyOption.ATOMIC_MOVE);
            Thread.sleep(60000);
            application.close();
        }
    }
}
