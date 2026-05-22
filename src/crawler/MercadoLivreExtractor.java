package crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.Optional;

/**
 * Extrator de preço para produtos do Mercado Livre.
 * Busca o preço no seletor CSS da página de produto.
 */
public class MercadoLivreExtractor implements PriceExtractor {

    @Override
    public String getStoreName() {
        return "Mercado Livre";
    }

    @Override
    public boolean supports(String url) {
        return url != null && url.contains("mercadolivre.com");
    }

    @Override
    public Optional<Float> extractPrice(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10_000)
                    .get();

            // Seletor principal: preço fracionado (reais + centavos)
            Element reais = doc.selectFirst(".andes-money-amount__fraction");
            Element centavos = doc.selectFirst(".andes-money-amount__cents");

            if (reais != null) {
                String valorTexto = reais.text().replaceAll("[^\\d]", "");
                String centavosTexto = centavos != null ? centavos.text().replaceAll("[^\\d]", "") : "00";
                float preco = Float.parseFloat(valorTexto + "." + centavosTexto);
                return Optional.of(preco);
            }

            return Optional.empty();

        } catch (IOException e) {
            System.err.println("[MercadoLivreExtractor] Erro ao acessar: " + url + " - " + e.getMessage());
            return Optional.empty();
        }
    }
}
