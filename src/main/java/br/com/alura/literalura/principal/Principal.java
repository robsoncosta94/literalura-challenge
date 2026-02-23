package br.com.alura.literalura.principal;

import br.com.alura.literalura.model.Autor;
import br.com.alura.literalura.model.DadosResposta;
import br.com.alura.literalura.model.Livro;
import br.com.alura.literalura.repository.AutorRepository;
import br.com.alura.literalura.repository.LivroRepository;
import br.com.alura.literalura.service.ConsumoApi;
import br.com.alura.literalura.service.ConverteDados;
import java.util.DoubleSummaryStatistics;

import java.util.List;
import java.util.Scanner;

public class Principal {
    private Scanner leitura = new Scanner(System.in);
    private ConsumoApi consumo = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();
    private final String URL_BASE = "https://gutendex.com/books/?search=";

    private LivroRepository livroRepository;
    private AutorRepository autorRepository;

    public Principal(LivroRepository livroRepository, AutorRepository autorRepository) {
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
    }

    public void exibeMenu() {
        var opcao = -1;
        while (opcao != 0) {
            var menu = """
                    ***************************************************
                    LITERALURA - CATÁLOGO DE LIVROS
                    
                    1 - Buscar livro pelo título
                    2 - Listar livros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos em um determinado ano
                    5 - Listar livros em um determinado idioma
                    
                    0 - Sair
                    ***************************************************
                    Escolha uma opção:
                    """;

            System.out.println(menu);
            if (leitura.hasNextInt()) {
                opcao = leitura.nextInt();
                leitura.nextLine();

                switch (opcao) {
                    case 1:
                        buscarLivroWeb();
                        break;
                    case 2:
                        listarLivrosRegistrados();
                        break;
                    case 3:
                        listarAutoresRegistrados();
                        break;
                    case 4:
                        listarAutoresVivosNoAno();
                        break;
                    case 5:
                        listarLivrosPorIdioma();
                        break;
                    case 0:
                        System.out.println("Encerrando a aplicação...");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } else {
                System.out.println("Por favor, digite um número.");
                leitura.next();
            }
        }
    }

    private void buscarLivroWeb() {
        System.out.println("Digite o nome do livro que deseja buscar:");
        var nomeLivro = leitura.nextLine();
        var json = consumo.obterDados(URL_BASE + nomeLivro.replace(" ", "%20"));
        var dados = conversor.obterDados(json, DadosResposta.class);

        if (dados.resultado() != null && !dados.resultado().isEmpty()) {
            var dadosLivro = dados.resultado().get(0);
            var dadosAutor = dadosLivro.autor().get(0);

            Livro livro = new Livro(dadosLivro);
            Autor autor = new Autor(dadosAutor);

            Autor autorNoBanco = autorRepository.findByNomeContainingIgnoreCase(autor.getNome())
                    .orElseGet(() -> autorRepository.save(autor));

            livro.setAutor(autorNoBanco);

            try {
                livroRepository.save(livro);
                System.out.println("----- LIVRO SALVO COM SUCESSO -----");
                System.out.println("Título: " + livro.getTitulo());
                System.out.println("Autor: " + livro.getAutor().getNome());
                System.out.println("Idioma: " + livro.getIdioma());
                System.out.println("Downloads: " + livro.getNumeroDownloads());
                System.out.println("-----------------------------------");
            } catch (Exception e) {
                System.out.println("Erro: Livro já registrado no sistema.");
            }

        } else {
            System.out.println("Livro não encontrado.");
        }
    }

    private void listarLivrosRegistrados() {
        List<Livro> livros = livroRepository.findAll();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro registrado no banco de dados.");
        } else {
            System.out.println("----- LIVROS REGISTRADOS -----");
            livros.forEach(l -> System.out.printf("Título: %s | Autor: %s | Idioma: %s | Downloads: %.0f\n",
                    l.getTitulo(), l.getAutor().getNome(), l.getIdioma(), l.getNumeroDownloads()));

            // --- NOVO: BLOCO DE ESTATÍSTICAS ---
            DoubleSummaryStatistics est = livros.stream()
                    .mapToDouble(Livro::getNumeroDownloads)
                    .summaryStatistics();

            System.out.println("\n----- ESTATÍSTICAS DE DOWNLOADS -----");
            System.out.printf("Média de downloads: %.2f\n", est.getAverage());
            System.out.printf("Máximo de downloads: %.0f\n", est.getMax());
            System.out.printf("Mínimo de downloads: %.0f\n", est.getMin());
            System.out.println("Quantidade de livros avaliados: " + est.getCount());
            System.out.println("-------------------------------------");
        }
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("Nenhum autor registrado no banco de dados.");
        } else {
            System.out.println("----- AUTORES REGISTRADOS -----");
            autores.forEach(a -> System.out.printf("Autor: %s | Nascimento: %s | Falecimento: %s\n",
                    a.getNome(), a.getAnoNascimento(), a.getAnoFalecimento()));
        }
    }

    private void listarAutoresVivosNoAno() {
        System.out.println("Digite o ano que deseja pesquisar:");
        var entrada = leitura.nextLine(); // Lemos como String para evitar erro de tipo

        try {
            // Limpamos a entrada (remove pontos ou espaços) e convertemos para número
            int ano = Integer.parseInt(entrada.replaceAll("[^0-9]", ""));

            List<Autor> autores = autorRepository.findAll().stream()
                    .filter(a -> a.getAnoNascimento() != null && a.getAnoNascimento() <= ano
                            && (a.getAnoFalecimento() == null || a.getAnoFalecimento() >= ano))
                    .toList();

            if (autores.isEmpty()) {
                System.out.println("Nenhum autor vivo encontrado para o ano de " + ano);
            } else {
                System.out.println("----- AUTORES VIVOS EM " + ano + " -----");
                autores.forEach(a -> System.out.printf("Autor: %s | Nascimento: %s | Falecimento: %s\n",
                        a.getNome(), a.getAnoNascimento(), a.getAnoFalecimento()));
            }
        } catch (NumberFormatException e) {
            System.out.println("Ano inválido! Por favor, digite um número inteiro (ex: 1900).");
        }
    }

    private void listarLivrosPorIdioma() {
        System.out.println("""
                Digite o código do idioma:
                en - Inglês
                es - Espanhol
                fr - Francês
                pt - Português
                """);
        var idioma = leitura.nextLine().toLowerCase();
        List<Livro> livros = livroRepository.findByIdioma(idioma);

        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado para o idioma: " + idioma);
        } else {
            System.out.println("----- LIVROS NO IDIOMA " + idioma.toUpperCase() + " -----");
            livros.forEach(l -> System.out.println(l.getTitulo()));

            System.out.println("-------------------------------------------");
            System.out.println("Estatística: " + livros.size() + " livros encontrados.");
            System.out.println("-------------------------------------------");
        }
    }
}