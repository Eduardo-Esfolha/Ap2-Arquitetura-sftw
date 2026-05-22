package crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.Optional;

/**
 * Extrator de preço para produtos da Kabum.
 * Busca o preço no seletor CSS da página de produto.
 */
public class KabumExtractor implements PriceExtractor {

    @Override
    public String getStoreName() {
        return "Kabum";
    }

    @Override
    public boolean supports(String url) {
        return url != null && url.contains("kabum.com");
    }

    @Override
    public Optional<Float> extractPrice(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10_000)
                    .get();

            // Seletor principal: preço à vista na Kabum
            Element priceEl = doc.selectFirst("h4.finalPrice");

            if (priceEl == null) {
                // Seletor alternativo
                priceEl = doc.selectFirst("[class*='finalPrice']");
            }

            if (priceEl != null) {
                String texto = priceEl.text()
                        .replaceAll("[^\\d,]", "")
                        .replace(",", ".");
                if (!texto.isBlank()) {
                    return Optional.of(Float.parseFloat(texto));
                }
            }

            return Optional.empty();

        } catch (IOException e) {
            System.err.println("[KabumExtractor] Erro ao acessar: " + url + " - " + e.getMessage());
            return Optional.empty();
        }
    }
}
