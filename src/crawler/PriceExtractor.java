package crawler;

import java.util.Optional;

/**
 * Contrato para extratores de preço de lojas específicas.
 * Cada loja deve ter sua própria implementação.
 */
public interface PriceExtractor {

    /**
     * Nome da loja que este extrator suporta (ex: "Mercado Livre").
     */
    String getStoreName();

    /**
     * Verifica se este extrator é capaz de processar a URL fornecida.
     */
    boolean supports(String url);

    /**
     * Acessa a URL e tenta extrair o preço atual do produto.
     * Retorna Optional.empty() se não conseguir encontrar o preço.
     */
    Optional<Float> extractPrice(String url);
}
