import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

class Produto {
    String nome;
    int qtdEstoque;
    double precoUnitario;
    String categoria; 
    int qtdMinima;    

    public Produto(String nome, int qtdEstoque, double precoUnitario, String categoria, int qtdMinima) {
        this.nome = nome;
        this.qtdEstoque = qtdEstoque;
        this.precoUnitario = precoUnitario;
        this.categoria = categoria;
        this.qtdMinima = qtdMinima;
    }
}

public class Estoque {
    private static Produto[] prateleiras = new Produto[100];
    private static int totalProdutos = 0; 

    public static void main(String[] args) {
        String arquivoAtelie = "digitacao.txt";

        System.out.println("ATELIÊ CERAMICA RECIFE - CONTROLE DE ESTOQUE ARTESANAL ");
        System.out.println("Sincronizando com as anotações de produção...\n");

        try (BufferedReader br = new BufferedReader(new FileReader(arquivoAtelie))) {
            String linha;
            
            while ((linha = br.readLine()) != null) {
                if (linha.trim().isEmpty()) continue;

                String[] dados = linha.split(";");
                int opcaoMenu = Integer.parseInt(dados[0]);

                switch (opcaoMenu) {
                    case 1: 
                        catalogarPeca(dados[1], 
                                      Integer.parseInt(dados[2]), 
                                      Double.parseDouble(dados[3]), 
                                      dados[4], 
                                      Integer.parseInt(dados[5]));
                        break;

                    case 2: 
                        listarEstoqueGeral();
                        break;

                    case 3: 
                        filtrarPorCategoria(dados[1]);
                        break;

                    case 4: 
                        ordenarPorNome();
                        System.out.println("Peças organizadas em ordem alfabética na prateleira.");
                        break;

                    case 5: 
                        removerPeca(dados[1]);
                        break;

                    case 6: 
                        atualizarPrecoPeca(dados[1], Double.parseDouble(dados[2]));
                        break;

                    case 7: 
                        listarComSubtotais();
                        break;

                    default:
                        System.out.println("Opção inválida vinda do arquivo.");
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao carregar o arquivo de digitação do ateliê.");
        }
    }

    public static void catalogarPeca(String nome, int qtd, double preco, String categoria, int qtdMin) {
        if (totalProdutos >= prateleiras.length) {
            System.out.println("Prateleiras cheias!");
            return;
        }
        prateleiras[totalProdutos] = new Produto(nome, qtd, preco, categoria, qtdMin);
        System.out.printf("[%s] Modelado com sucesso! Qtd: %d\n", nome, qtd);
        totalProdutos++;
    }

    public static void listarEstoqueGeral() {
        System.out.println("\n--- LISTA GERAL DE PRODUTOS ---");
        for (int i = 0; i < totalProdutos; i++) {
            Produto p = prateleiras[i];
            System.out.printf("%-25s | Cat: %-12s | Estoque: %2d (Mín: %2d) | Preço: R$ %.2f\n",
                    p.nome, p.categoria, p.qtdEstoque, p.qtdMinima, p.precoUnitario);
        }
    }

    public static void filtrarPorCategoria(String catBusca) {
        System.out.println("\n Exibindo apenas peças da categoria: " + catBusca);
        for (int i = 0; i < totalProdutos; i++) {
            if (prateleiras[i].categoria.equalsIgnoreCase(catBusca)) {
                System.out.printf(" -> %s (Qtd: %d)\n", prateleiras[i].nome, prateleiras[i].qtdEstoque);
            }
        }
    }

    public static void ordenarPorNome() {
        for (int i = 1; i < totalProdutos; i++) {
            Produto chave = prateleiras[i];
            int j = i - 1;
            while (j >= 0 && prateleiras[j].nome.compareTo(chave.nome) > 0) {
                prateleiras[j + 1] = prateleiras[j];
                j--;
            }
            prateleiras[j + 1] = chave;
        }
    }
    public static void removerPeca(String nomeBusca) {
        int indiceEncontrado = -1;
        for (int i = 0; i < totalProdutos; i++) {
            if (prateleiras[i].nome.equalsIgnoreCase(nomeBusca)) {
                indiceEncontrado = i;
                break;
            }
        }
        if (indiceEncontrado != -1) {
            for (int i = indiceEncontrado; i < totalProdutos - 1; i++) {
                prateleiras[i] = prateleiras[i + 1];
            }
            prateleiras[totalProdutos - 1] = null; 
            totalProdutos--;
            System.out.println("Peça \"" + nomeBusca + "\" foi descontinuada do catálogo.");
        } else {
            System.out.println("Impossível remover: Peça não encontrada.");
        }
    }
    public static void atualizarPrecoPeca(String nomeBusca, double novoPreco) {
        for (int i = 0; i < totalProdutos; i++) {
            if (prateleiras[i].nome.equalsIgnoreCase(nomeBusca)) {
                prateleiras[i].precoUnitario = novoPreco;
                System.out.printf("Preço reajustado: \"%s\" agora custa R$ %.2f\n", nomeBusca, novoPreco);
                return;
            }
        }
        System.out.println("Peça não encontrada para reajuste.");
    }
    public static void listarComSubtotais() {
        System.out.println("\n========================================================");
        System.out.println("      RELATÓRIO PATRIMONIAL AGRUPADO POR CATEGORIA    ");
        System.out.println("========================================================");
        
        for (int i = 1; i < totalProdutos; i++) {
            Produto chave = prateleiras[i];
            int j = i - 1;
            while (j >= 0 && prateleiras[j].categoria.compareTo(chave.categoria) > 0) {
                prateleiras[j + 1] = prateleiras[j];
                j--;
            }
            prateleiras[j + 1] = chave;
        }

        double totalGeral = 0;
        
        if (totalProdutos > 0) {
            String categoriaAtual = prateleiras[0].categoria;
            double subtotalCategoria = 0;

            System.out.println("\n Categoria: " + categoriaAtual);
            
            for (int i = 0; i < totalProdutos; i++) {
                if (!prateleiras[i].categoria.equalsIgnoreCase(categoriaAtual)) {
                    System.out.printf(">> Subtotal da Categoria: R$ %,.2f\n", subtotalCategoria);
                    totalGeral += subtotalCategoria;

                    categoriaAtual = prateleiras[i].categoria;
                    subtotalCategoria = 0;
                    System.out.println("\n Categoria: " + categoriaAtual);
                }

                double totalItem = prateleiras[i].qtdEstoque * prateleiras[i].precoUnitario;
                subtotalCategoria += totalItem;

                System.out.printf("%-25s | Qtd: %2d | Total Item: R$ %,.2f\n", 
                        prateleiras[i].nome, prateleiras[i].qtdEstoque, totalItem);
            }
            System.out.printf(">> Subtotal da Categoria: R$ %,.2f\n", subtotalCategoria);
            totalGeral += subtotalCategoria;
        }

        System.out.println("────────────────────────────────────────────────────────");
        System.out.printf("TOTAL GERAL EM ESTOQUE: R$ %,.2f\n", totalGeral);
        System.out.println("========================================================\n");
    }
}