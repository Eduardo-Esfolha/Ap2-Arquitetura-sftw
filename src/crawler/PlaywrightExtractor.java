package crawler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * Extrator de preço que delega ao script Node.js + Playwright via terminal.
 * O script abre um browser real (headless) e extrai o preço executando JavaScript.
 * Suporta Mercado Livre, Kabum e qualquer URL com padrão de preço em BRL.
 */
public class PlaywrightExtractor implements PriceExtractor {

    // Localização do script crawler.js (raiz do projeto)
    private static final String SCRIPT_PATH = resolveScriptPath();

    // Caminho do executável node
    private static final String NODE_PATH = resolveNodePath();

    @Override
    public String getStoreName() {
        return "Playwright";
    }

    @Override
    public boolean supports(String url) {
        // Suporta qualquer URL HTTP/HTTPS
        return url != null && (url.startsWith("http://") || url.startsWith("https://"));
    }

    @Override
    public Optional<Float> extractPrice(String url) {
        try {
            ProcessBuilder pb = new ProcessBuilder(NODE_PATH, SCRIPT_PATH, url);
            pb.redirectErrorStream(false); // separa stdout de stderr

            Process process = pb.start();

            // Lê stdout (o preço)
            BufferedReader stdOut = new BufferedReader(new InputStreamReader(process.getInputStream()));
            // Lê stderr (logs de erro do script)
            BufferedReader stdErr = new BufferedReader(new InputStreamReader(process.getErrorStream()));

            String output = stdOut.readLine();

            // Imprime logs de erro do script para diagnóstico
            String errLine;
            while ((errLine = stdErr.readLine()) != null) {
                System.err.println("[Playwright] " + errLine);
            }

            int exitCode = process.waitFor();

            if (exitCode == 0 && output != null && !output.isBlank()) {
                return Optional.of(Float.parseFloat(output.trim()));
            }

            System.err.println("[PlaywrightExtractor] Script encerrou com código " + exitCode + " para: " + url);
            return Optional.empty();

        } catch (IOException | InterruptedException e) {
            System.err.println("[PlaywrightExtractor] Erro ao executar script: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Resolve o caminho absoluto do script crawler.js relativo ao diretório de trabalho.
     */
    private static String resolveScriptPath() {
        Path script = Paths.get("crawler.js").toAbsolutePath();
        return script.toString();
    }

    /**
     * Resolve o caminho do executável node.
     * Tenta caminhos comuns no Windows e Linux/Mac.
     */
    private static String resolveNodePath() {
        String[] candidates = {
            "C:\\Program Files\\nodejs\\node.exe",
            "C:\\Program Files (x86)\\nodejs\\node.exe",
            "/usr/local/bin/node",
            "/usr/bin/node",
            "node" // fallback: espera que esteja no PATH
        };

        for (String candidate : candidates) {
            if (new java.io.File(candidate).exists()) {
                return candidate;
            }
        }

        return "node"; // tenta via PATH
    }
}
