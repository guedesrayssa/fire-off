package com.suzano.backend;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Launcher de desenvolvimento para subir frontend e backend a partir do botão Run da IDE.
 */
public final class FullStackLauncher {

    private FullStackLauncher() {
    }

    public static void main(String[] args) {
        try {
            Path appsDir = findAppsDir();
            startFrontendIfNeeded(appsDir);
        } catch (Exception e) {
            System.err.println("Nao foi possivel iniciar o frontend automaticamente: " + e.getMessage());
            System.err.println("O backend sera iniciado mesmo assim.");
        }

        Application.main(args);
    }

    private static void startFrontendIfNeeded(Path appsDir) throws IOException {
        if (isPortOpen("127.0.0.1", 3000)) {
            System.out.println("Frontend ja esta respondendo em http://localhost:3000. Pulando inicializacao.");
            return;
        }

        Path frontendDir = appsDir.resolve("frontend");
        if (!Files.exists(frontendDir.resolve("package.json"))) {
            throw new IOException("apps/frontend/package.json nao encontrado");
        }

        String npmCommand = isWindows() ? "npm.cmd" : "npm";
        ProcessBuilder builder = new ProcessBuilder(npmCommand, "run", "dev");
        builder.directory(frontendDir.toFile());
        builder.inheritIO();
        builder.environment().putAll(loadEnvFile(appsDir.resolve(".env")));
        builder.environment().putIfAbsent("NEXT_PUBLIC_API_URL", "http://localhost:8080/api");
        builder.environment().putIfAbsent("NEXT_PUBLIC_GOOGLE_MAPS_API_KEY", "");

        Process frontendProcess = builder.start();
        Runtime.getRuntime().addShutdownHook(new Thread(frontendProcess::destroy));
        System.out.println("Frontend iniciado via npm em " + frontendDir);
    }

    private static Path findAppsDir() throws IOException {
        Path current = Path.of("").toAbsolutePath().normalize();

        for (Path cursor = current; cursor != null; cursor = cursor.getParent()) {
            if (Files.exists(cursor.resolve("frontend/package.json"))
                && Files.exists(cursor.resolve("backend/pom.xml"))) {
                return cursor;
            }

            Path appsCandidate = cursor.resolve("apps");
            if (Files.exists(appsCandidate.resolve("frontend/package.json"))
                && Files.exists(appsCandidate.resolve("backend/pom.xml"))) {
                return appsCandidate;
            }
        }

        throw new IOException("diretorio apps nao encontrado a partir de " + current);
    }

    private static Map<String, String> loadEnvFile(Path envFile) throws IOException {
        Map<String, String> env = new HashMap<>();
        if (!Files.exists(envFile)) {
            return env;
        }

        try (BufferedReader reader = Files.newBufferedReader(envFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                int separator = trimmed.indexOf('=');
                if (separator <= 0) {
                    continue;
                }

                String key = trimmed.substring(0, separator).trim();
                String value = trimmed.substring(separator + 1).trim();
                env.put(key, value);
            }
        }

        return env;
    }

    private static boolean isPortOpen(String host, int port) {
        try (var socket = new java.net.Socket(host, port)) {
            return true;
        } catch (IOException ignored) {
            return false;
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }
}
