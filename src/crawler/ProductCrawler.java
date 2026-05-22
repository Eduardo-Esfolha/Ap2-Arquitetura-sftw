package crawler;

import domain.Product;
import domain.StoreLink;
import service.ProductService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Crawler principal que percorre todos os produtos,
 * busca preços em cada link de loja e salva o menor preço no histórico.
 */
public class ProductCrawler {

    private final ProductService productService;
    private final List<PriceExtractor> extractors;

    public ProductCrawler(ProductService productService) {
        this.productService = productService;
        this.extractors = new ArrayList<>();
        // PlaywrightExtractor suporta qualquer URL e usa browser real com JS
        this.extractors.add(new PlaywrightExtractor());
    }

    /**
     * Adiciona um extrator customizado (extensível para novas lojas).
     */
    public void addExtractor(PriceExtractor extractor) {
        this.extractors.add(extractor);
    }

    /**
     * Executa o crawler para todos os produtos cadastrados.
     */
    public void run() {
        System.out.println("=== Iniciando crawler de preços ===");

        List<Product> produtos = (List<Product>) (List<?>) productService.listAllEntities();

        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }

        for (Product produto : produtos) {
            processarProduto(produto);
        }

        System.out.println("\n=== Crawler finalizado ===");
    }

    private void processarProduto(Product produto) {
        System.out.println("\nProduto: " + produto.getName() + " [" + produto.getSku() + "]");

        List<StoreLink> links = produto.getStoreLinks();

        if (links == null || links.isEmpty()) {
            System.out.println("  Nenhum link de loja cadastrado. Pulando...");
            return;
        }

        // Mapeia loja -> preço encontrado
        String lojaDoMenorPreco = null;
        Float menorPreco = null;

        for (StoreLink link : links) {
            Optional<Float> preco = buscarPreco(link);
            if (preco.isPresent()) {
                float valor = preco.get();
                System.out.printf("  [%s] Preço encontrado: R$ %.2f%n", link.getStoreName(), valor);

                if (menorPreco == null || valor < menorPreco) {
                    menorPreco = valor;
                    lojaDoMenorPreco = link.getStoreName();
                }
            } else {
                System.out.printf("  [%s] Preço não encontrado.%n", link.getStoreName());
            }
        }

        if (menorPreco == null) {
            System.out.println("  Nenhum preço encontrado para este produto.");
            return;
        }

        System.out.printf("  Menor preço: R$ %.2f na loja: %s%n", menorPreco, lojaDoMenorPreco);
        produto.setPrice(menorPreco, lojaDoMenorPreco);
        productService.edit(produto);
        System.out.println("  Histórico de preços atualizado.");
    }

    private Optional<Float> buscarPreco(StoreLink link) {
        String url = link.getUrl();
        System.out.println("  Acessando: " + url);

        for (PriceExtractor extractor : extractors) {
            if (extractor.supports(url)) {
                return extractor.extractPrice(url);
            }
        }

        System.out.println("  Nenhum extrator compatível para: " + url);
        return Optional.empty();
    }
}
