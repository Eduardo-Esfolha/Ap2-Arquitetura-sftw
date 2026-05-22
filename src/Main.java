import crawler.ProductCrawler;
import domain.Product;
import domain.StoreLink;
import service.ProductService;

void main() {
    ProductService productService = new ProductService();

    // Cadastra produto com links de pelo menos 2 lojas diferentes
    Product ps5 = new Product("PS5-001", "PlayStation 5", 3999f);
    ps5.addStoreLink(new StoreLink("Kabum", "https://www.kabum.com.br/produto/989702/console-sony-playstation-5-ssd-825gb-controle-sem-fio-dualsense-2-jogos-digitais-edicao-digital"));
    ps5.addStoreLink(new StoreLink("Mercado Livre", "https://www.mercadolivre.com.br/sony-playstation-5-slim-1tb-cor-branco/p/MLB28616777"));
    productService.create(ps5);

    // Executa o crawler: busca preços em cada loja, compara e salva o menor com a loja no histórico
    ProductCrawler crawler = new ProductCrawler(productService);
    crawler.run();
}
