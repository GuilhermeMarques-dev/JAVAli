import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class App {

    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int LIMITE_ROTAS_GERADOR = 25;

    /*
    Aluno 1)
    - Mostrar menu de Usuario
    - Gerar automaticamente as rotas da cidade
    */

    public static int mostrarMenu(Scanner sc) {
        exibirOpcoesMenu();
        return lerOpcaoInteira(sc);
    }

    private static void exibirOpcoesMenu() {
        System.out.println("\n=========== Menu - Agência de Viagens ===========");
        System.out.println("1 - Cadastrar cliente");
        System.out.println("2 - Cadastrar voo");
        System.out.println("3 - Procurar voos");
        System.out.println("4 - Comprar bilhete");
        System.out.println("5 - Relatório: dados de um cliente");
        System.out.println("6 - Relatório: bilhetes vendidos por origem");
        System.out.println("7 - Relatório: total arrecadado e comissão");
        System.out.println("8 - Alterar perfil de cliente");
        System.out.println("9 - Gerar dados simulados (voos e bilhetes)");
        System.out.println("10 - Relatório: top 5 clientes com maior gasto");
        System.out.println("11 - Relatório: valor total de bilhetes por cidade de origem");
        System.out.println("12 - Relatório: bilhetes chegando em uma cidade e data");
        System.out.println("13 - Relatório: comparar valor vendido entre duas datas");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static int lerOpcaoInteira(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static List<Rota> gerarRotas() {
        return Arrays.stream(ECidade.values())
                .flatMap(origem -> gerarRotasPartindoDe(origem).stream())
                .collect(Collectors.toList());
    }

    private static List<Rota> gerarRotasPartindoDe(ECidade origem) {
        return Arrays.stream(ECidade.values())
                .filter(destino -> destino != origem)
                .map(destino -> new Rota(origem, destino, 0))
                .collect(Collectors.toList());
    }

    /*
    Aluno 2)
    - Fazer loop principal no main
    - Procurar voos
    */

    public static void procurarVoo(Scanner sc, List<Rota> rotas, List<Voo> voos) {
        System.out.println("\n=== PROCURAR VOOS ===");

        if (voos == null || voos.isEmpty()) {
            System.out.println("Nenhum voo cadastrado no sistema.");
            return;
        }
        if (rotas == null || rotas.isEmpty()) {
            System.out.println("Nenhuma rota disponível.");
            return;
        }

        Rota rotaFiltro = selecionarRota(sc, rotas);
        if (rotaFiltro == null) {
            return;
        }

        List<Voo> voosEncontrados = filtrarVoosPorRota(voos, rotaFiltro);
        exibirVoosEncontrados(voosEncontrados);
    }

    private static List<Voo> filtrarVoosPorRota(List<Voo> voos, Rota rotaFiltro) {
        return voos.stream()
                .filter(v -> v != null && pertenceARota(v, rotaFiltro))
                .collect(Collectors.toList());
    }

    private static boolean pertenceARota(Voo voo, Rota rotaFiltro) {
        Rota rotaVoo = voo.getRota();
        return rotaVoo.getOrigem() == rotaFiltro.getOrigem()
                && rotaVoo.getDestino() == rotaFiltro.getDestino();
    }

    private static void exibirVoosEncontrados(List<Voo> voosEncontrados) {
        if (voosEncontrados.isEmpty()) {
            System.out.println("Nenhum voo encontrado para esta rota.");
            return;
        }
        voosEncontrados.stream()
                .map(App::formatarResumoVoo)
                .forEach(System.out::println);
    }

    private static String formatarResumoVoo(Voo v) {
        return "Código: " + v.getCodigo()
                + " | Data: " + formatarData(v.getData())
                + " | Preço: R$ " + String.format("%.2f", v.getPrecoBase())
                + " | Vagas: " + v.getVagasDisponiveis();
    }

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            List<Rota> rotas = gerarRotas();
            List<Voo> voos = new ArrayList<>();
            List<Cliente> clientes = new ArrayList<>();

            executarLoopPrincipal(sc, rotas, voos, clientes);
        }
    }

    private static void executarLoopPrincipal(
            Scanner sc, List<Rota> rotas, List<Voo> voos, List<Cliente> clientes) {
        int opcao;
        do {
            opcao = mostrarMenu(sc);
            executarOpcao(opcao, sc, rotas, voos, clientes);
        } while (opcao != 0);
    }

    private static void executarOpcao(
            int opcao, Scanner sc, List<Rota> rotas, List<Voo> voos, List<Cliente> clientes) {
        try {
            switch (opcao) {
                case 1 -> cadastrarCliente(sc, clientes);
                case 2 -> cadastrarVoo(sc, rotas, voos);
                case 3 -> procurarVoo(sc, rotas, voos);
                case 4 -> comprarBilhete(sc, clientes, voos);
                case 5, 6, 7 -> System.out.println("Relatório ainda não implementado.");
                case 8 -> alterarPerfilCliente(sc, clientes);
                case 9 -> integrarGeradores(rotas, voos, clientes);
                case 10, 11, 12, 13 -> System.out.println("Relatório da Sprint Final (Aluno 3) ainda não integrado.");
                case 0 -> System.out.println("Encerrando o sistema. Até logo!");
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida: digite apenas números onde for pedido um número.");
        }
    }

    /*
    Aluno 3)
    - Cadastrar cliente
    - Gerar bilhete
    (foi utilizado ferramenta de IA para a correção do método e permitir apenas texto nos nomes e sobrenomes)
    */

    public static void cadastrarCliente(Scanner sc, List<Cliente> clientes) {
        String nome = lerApenasTexto(sc, "Nome: ");
        String sobrenome = lerApenasTexto(sc, "Sobrenome: ");
        IPerfil perfil = selecionarPerfil(sc);

        Cliente novo = new Cliente(nome, sobrenome, perfil);
        clientes.add(novo);
        System.out.println("Cliente cadastrado. ID de registro: " + novo.getId_registro()
                + " | Perfil: " + formatarNomePerfil(perfil));
    }

    private static String lerApenasTexto(Scanner sc, String rotulo) {
        while (true) {
            System.out.print(rotulo);
            String texto = sc.nextLine().trim();
            if (validarTextoApenasLetras(texto)) {
                return texto;
            }
        }
    }

    private static boolean validarTextoApenasLetras(String texto) {
        if (texto.isEmpty()) {
            System.out.println("Valor obrigatório.");
            return false;
        }
        if (!texto.matches("[\\p{L} ]+")) {
            System.out.println("Use apenas letras (sem números ou símbolos).");
            return false;
        }
        return true;
    }

    public static Bilhete gerarBilhete(Cliente cliente, List<Voo> voos) {
        return gerarBilhete(cliente, voos, TipoBilhete.REGULAR);
    }

    public static Bilhete gerarBilhete(Cliente cliente, List<Voo> voos, TipoBilhete tipo) {
        Bilhete novo = new Bilhete(cliente, tipo);

        if (voos != null) {
            voos.forEach(novo::adicionarVoo);
        }

        return novo;
    }

    /*
    Aluno 4)
    - Cadastrar voos
    - Comprar bilhete
    - Procurar voos compatíveis a partir da segunda iteração da criação do bilhete
    - Mudanças no App para perfis de cliente, tipos de bilhete e integração de geradores
    */

    public static Optional<IPerfil> criarPerfilPorOpcao(int opcao) {
        return switch (opcao) {
            case 1 -> Optional.of(new ClienteRegular());
            case 2 -> Optional.of(new Funcionario());
            case 3 -> Optional.of(new Parente());
            default -> Optional.empty();
        };
    }

    private static IPerfil selecionarPerfil(Scanner sc) {
        while (true) {
            System.out.println("Escolha o perfil do cliente:");
            System.out.println("1 - Cliente Regular (13% de desconto a cada 5º bilhete)");
            System.out.println("2 - Funcionário (90% de desconto em qualquer bilhete)");
            System.out.println("3 - Parente de primeiro grau (75% de desconto em até 2 bilhetes/ano)");
            System.out.print("Opção de perfil: ");

            int opcao = lerOpcaoInteira(sc);
            Optional<IPerfil> perfil = criarPerfilPorOpcao(opcao);
            if (perfil.isPresent()) {
                return perfil.get();
            }
            System.out.println("Perfil inválido! Escolha 1, 2 ou 3.");
        }
    }

    public static void alterarPerfilCliente(Scanner sc, List<Cliente> clientes) {
        if (clientes == null || clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }

        System.out.println("\n=== ALTERAR PERFIL DE CLIENTE ===");
        System.out.print("Informe o ID de registro do cliente: ");
        int idCliente = Integer.parseInt(sc.nextLine().trim());

        Cliente cliente = buscarClientePorId(clientes, idCliente).orElse(null);
        if (cliente == null) {
            System.out.println("Cliente não encontrado!");
            return;
        }

        IPerfil novoPerfil = selecionarPerfil(sc);
        cliente.setPerfil(novoPerfil);
        System.out.println("Perfil do cliente " + cliente.getNome() + " " + cliente.getSobrenome()
                + " atualizado para: " + formatarNomePerfil(novoPerfil));
    }

    private static String formatarNomePerfil(IPerfil perfil) {
        return (perfil != null) ? perfil.getClass().getSimpleName() : "Sem perfil";
    }

    public static Optional<TipoBilhete> obterTipoBilhetePorOpcao(int opcao) {
        return switch (opcao) {
            case 1 -> Optional.of(TipoBilhete.REGULAR);
            case 2 -> Optional.of(TipoBilhete.PROMO);
            default -> Optional.empty();
        };
    }

    private static TipoBilhete selecionarTipoBilhete(Scanner sc) {
        while (true) {
            System.out.println("Escolha o tipo de bilhete:");
            System.out.println("1 - Regular (sem limite de voos)");
            System.out.println("2 - Promocional (20% de desconto, máximo de " + Bilhete.MAX_VOOS_PROMO + " voos)");
            System.out.print("Opção de bilhete: ");

            int opcao = lerOpcaoInteira(sc);
            Optional<TipoBilhete> tipo = obterTipoBilhetePorOpcao(opcao);
            if (tipo.isPresent()) {
                return tipo.get();
            }
            System.out.println("Tipo de bilhete inválido! Escolha 1 ou 2.");
        }
    }

    public static List<Voo> gerarVoosSimulados(List<Rota> rotas, List<Voo> voos, LocalDate dataInicial) {
        return gerarVoosSimulados(rotas, voos, dataInicial, new GeradorVoos());
    }

    public static List<Voo> gerarVoosSimulados(
            List<Rota> rotas, List<Voo> voos, LocalDate dataInicial, GeradorVoos geradorVoos) {
        if (rotas == null || rotas.isEmpty()) {
            System.out.println("Nenhuma rota disponível para gerar voos.");
            return List.of();
        }
        if (voos == null || dataInicial == null || geradorVoos == null) {
            throw new IllegalArgumentException("Parâmetros inválidos para geração de voos.");
        }

        List<Rota> rotasSelecionadas = rotas.stream()
                .limit(LIMITE_ROTAS_GERADOR)
                .collect(Collectors.toList());

        List<Voo> gerados = geradorVoos.gerar(rotasSelecionadas, dataInicial);
        voos.addAll(gerados);
        return gerados;
    }

    public static List<Bilhete> gerarBilhetesSimulados(List<Voo> voos, List<Cliente> clientes) {
        return gerarBilhetesSimulados(voos, clientes, new GeradorBilhetes());
    }

    public static List<Bilhete> gerarBilhetesSimulados(
            List<Voo> voos, List<Cliente> clientes, GeradorBilhetes geradorBilhetes) {
        if (voos == null || voos.isEmpty()) {
            System.out.println("Nenhum voo disponível para gerar bilhetes.");
            return List.of();
        }
        if (clientes == null || geradorBilhetes == null) {
            throw new IllegalArgumentException("Parâmetros inválidos para geração de bilhetes.");
        }

        List<Bilhete> bilhetesGerados = geradorBilhetes.gerar(voos);
        bilhetesGerados.stream()
                .map(Bilhete::getCliente)
                .filter(c -> c != null && !clientes.contains(c))
                .forEach(clientes::add);

        return bilhetesGerados;
    }

    public static List<Bilhete> integrarGeradores(List<Rota> rotas, List<Voo> voos, List<Cliente> clientes) {
        return integrarGeradores(rotas, voos, clientes, LocalDate.now(), new GeradorVoos(), new GeradorBilhetes());
    }

    public static List<Bilhete> integrarGeradores(
            List<Rota> rotas,
            List<Voo> voos,
            List<Cliente> clientes,
            LocalDate dataInicial,
            GeradorVoos geradorVoos,
            GeradorBilhetes geradorBilhetes) {
        List<Voo> voosGerados = gerarVoosSimulados(rotas, voos, dataInicial, geradorVoos);
        List<Bilhete> bilhetesGerados = gerarBilhetesSimulados(voos, clientes, geradorBilhetes);

        System.out.println("\n=== DADOS SIMULADOS GERADOS ===");
        System.out.println("Voos gerados: " + voosGerados.size());
        System.out.println("Bilhetes gerados: " + bilhetesGerados.size());
        System.out.println("Total de clientes cadastrados: " + clientes.size());

        return bilhetesGerados;
    }

    public static List<Voo> procurarVoosCompativeis(List<Voo> voos, ECidade cidadeAtual, LocalDate dataAtual) {
        if (voos == null || cidadeAtual == null || dataAtual == null) {
            return List.of();
        }

        return voos.stream()
                .filter(v -> v != null && isVooCompativel(v, cidadeAtual, dataAtual))
                .collect(Collectors.toList());
    }

    private static boolean isVooCompativel(Voo voo, ECidade cidadeAtual, LocalDate dataAtual) {
        boolean mesmaOrigem = voo.getRota().getOrigem().equals(cidadeAtual);
        boolean dataCompativel = voo.getData().equals(dataAtual)
                || voo.getData().equals(dataAtual.plusDays(1));
        return mesmaOrigem && dataCompativel && voo.temVaga();
    }

    private static List<Voo> filtrarVoosDisponiveis(List<Voo> voos) {
        return voos.stream()
                .filter(v -> v != null && v.temVaga())
                .collect(Collectors.toList());
    }

    public static Voo cadastrarVoo(Scanner sc, List<Rota> rotas, List<Voo> voos) {
        if (rotas == null || rotas.isEmpty()) {
            System.out.println("Nenhuma rota cadastrada para criar um voo.");
            return null;
        }

        System.out.println("\n=== CADASTRAR VOO ===");
        Rota rotaEscolhida = selecionarRota(sc, rotas);
        if (rotaEscolhida == null) {
            return null;
        }

        LocalDate dataVoo = lerDataVoo(sc);
        double precoBase = lerPrecoBase(sc);

        Voo novoVoo = new Voo(rotaEscolhida, dataVoo, precoBase);
        voos.add(novoVoo);

        System.out.println("Voo cadastrado com sucesso! Código: " + novoVoo.getCodigo());
        return novoVoo;
    }

    private static LocalDate lerDataVoo(Scanner sc) {
        while (true) {
            System.out.print("Digite a data do voo (dd/MM/yyyy): ");
            String dataStr = sc.nextLine().trim();
            try {
                return LocalDate.parse(dataStr, FORMATADOR_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Formato de data inválido! Use dd/MM/yyyy.");
            }
        }
    }

    private static double lerPrecoBase(Scanner sc) {
        System.out.print("Digite o preço base do voo: R$ ");
        return Double.parseDouble(sc.nextLine().trim().replace(",", "."));
    }

    public static void comprarBilhete(Scanner sc, List<Cliente> clientes, List<Voo> voos) {
        if (clientes == null || clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        if (voos == null || voos.isEmpty()) {
            System.out.println("Nenhum voo disponível.");
            return;
        }

        System.out.println("\n=== COMPRAR BILHETE ===");
        System.out.print("Informe o ID de registro do cliente: ");
        int idCliente = Integer.parseInt(sc.nextLine().trim());

        Cliente clienteEscolhido = buscarClientePorId(clientes, idCliente).orElse(null);
        if (clienteEscolhido == null) {
            System.out.println("Cliente não encontrado!");
            return;
        }

        TipoBilhete tipoBilhete = selecionarTipoBilhete(sc);
        Bilhete bilhete = new Bilhete(clienteEscolhido, tipoBilhete);
        adicionarVoosAoBilhete(sc, bilhete, voos);

        if (bilhete.getOrigem() != null) {
            comprarBilhete(clienteEscolhido, bilhete);
        } else {
            System.out.println("Nenhum voo foi adicionado. Compra cancelada.");
        }
    }

    private static Optional<Cliente> buscarClientePorId(List<Cliente> clientes, int idCliente) {
        return clientes.stream()
                .filter(c -> c != null && c.getId_registro() == idCliente)
                .findFirst();
    }

    private static void adicionarVoosAoBilhete(Scanner sc, Bilhete bilhete, List<Voo> voos) {
        Voo ultimoVoo = null;

        while (true) {
            List<Voo> voosExibidos = obterVoosParaExibicao(voos, ultimoVoo);
            if (voosExibidos.isEmpty()) {
                break;
            }

            exibirListaVoos(voosExibidos);

            System.out.print("Escolha o número do voo para adicionar ao bilhete (ou 0 para finalizar): ");
            int opcaoVoo = Integer.parseInt(sc.nextLine().trim());

            if (opcaoVoo == 0) {
                break;
            }

            Voo vooEscolhido = obterVooPorOpcao(voosExibidos, opcaoVoo);
            if (vooEscolhido == null) {
                continue;
            }

            if (tentarAdicionarVoo(bilhete, vooEscolhido)) {
                ultimoVoo = vooEscolhido;
                if (bilhete.atingiuLimiteVoos()) {
                    System.out.println("Limite máximo de " + Bilhete.MAX_VOOS_PROMO
                            + " voos atingido para bilhete promocional.");
                    break;
                }
            }

            if (!desejaAdicionarConexao(sc)) {
                break;
            }
        }
    }

    private static List<Voo> obterVoosParaExibicao(List<Voo> voos, Voo ultimoVoo) {
        if (ultimoVoo == null) {
            List<Voo> disponiveis = filtrarVoosDisponiveis(voos);
            if (disponiveis.isEmpty()) {
                System.out.println("Nenhum voo com vagas disponíveis.");
            } else {
                System.out.println("\nVoos disponíveis:");
            }
            return disponiveis;
        }

        ECidade cidadeAtual = ultimoVoo.getRota().getDestino();
        LocalDate dataAtual = ultimoVoo.getData();
        List<Voo> compativeis = procurarVoosCompativeis(voos, cidadeAtual, dataAtual);

        if (compativeis.isEmpty()) {
            System.out.println("\nNenhum voo compatível disponível saindo de "
                    + cidadeAtual.getNomeCidade()
                    + " para as datas " + formatarData(dataAtual)
                    + " ou " + formatarData(dataAtual.plusDays(1)) + ".");
        } else {
            System.out.println("\nVoos compatíveis saindo de " + cidadeAtual.getNomeCidade()
                    + " (" + formatarData(dataAtual)
                    + " ou " + formatarData(dataAtual.plusDays(1)) + "):");
        }
        return compativeis;
    }

    private static Voo obterVooPorOpcao(List<Voo> voosExibidos, int opcaoVoo) {
        int indiceVoo = opcaoVoo - 1;
        if (indiceVoo < 0 || indiceVoo >= voosExibidos.size()) {
            System.out.println("Opção de voo inválida!");
            return null;
        }

        Voo vooEscolhido = voosExibidos.get(indiceVoo);
        if (!vooEscolhido.temVaga()) {
            System.out.println("Este voo não possui vagas disponíveis!");
            return null;
        }

        return vooEscolhido;
    }

    private static boolean tentarAdicionarVoo(Bilhete bilhete, Voo vooEscolhido) {
        if (bilhete.adicionarVoo(vooEscolhido)) {
            vooEscolhido.reservarAssento();
            System.out.println("Voo adicionado ao bilhete com sucesso!");
            return true;
        }
        System.out.println("Não foi possível adicionar este voo (verifique conexão de origem/destino e datas).");
        return false;
    }

    private static boolean desejaAdicionarConexao(Scanner sc) {
        System.out.print("Deseja adicionar outro voo (conexão) a este bilhete? (S/N): ");
        return sc.nextLine().trim().equalsIgnoreCase("S");
    }

    public static void comprarBilhete(Cliente cliente, Bilhete bilhete) {
        if (cliente == null || bilhete == null) {
            System.out.println("Cliente ou bilhete inválido.");
            return;
        }
        cliente.comprarBilhete(bilhete);
        exibirResumoCompra(cliente, bilhete);
    }

    private static void exibirResumoCompra(Cliente cliente, Bilhete bilhete) {
        System.out.println("\nCompra concluída com sucesso!");
        System.out.println("Bilhete nº: " + bilhete.getNumero());
        System.out.println("Tipo: " + bilhete.getTipo().getDescricao());
        System.out.println("Cliente: " + cliente.getNome() + " " + cliente.getSobrenome()
                + " (" + formatarNomePerfil(cliente.getPerfil()) + ")");
        System.out.println("Valor final do bilhete: R$ " + String.format("%.2f", bilhete.calcularValor()));
    }
    
    private static Rota selecionarRota(Scanner sc, List<Rota> rotas) {
        System.out.println("Rotas disponíveis:");
        exibirListaRotas(rotas);

        System.out.print("Escolha o número da rota: ");
        int indiceRota = Integer.parseInt(sc.nextLine().trim()) - 1;
        if (indiceRota < 0 || indiceRota >= rotas.size()) {
            System.out.println("Rota inválida!");
            return null;
        }
        return rotas.get(indiceRota);
    }

    private static void exibirListaRotas(List<Rota> rotas) {
        IntStream.range(0, rotas.size())
                .mapToObj(i -> formatarRota(i + 1, rotas.get(i)))
                .forEach(System.out::println);
    }

    private static String formatarRota(int indice, Rota r) {
        return indice + " - " + r.getOrigem().getNomeCidade()
                + " -> " + r.getDestino().getNomeCidade()
                + " (Código: " + r.gerarCodigo() + ")";
    }

    private static void exibirListaVoos(List<Voo> listaVoos) {
        IntStream.range(0, listaVoos.size())
                .mapToObj(i -> formatarVoo(i + 1, listaVoos.get(i)))
                .forEach(System.out::println);
    }

    private static String formatarVoo(int indice, Voo v) {
        return indice + " - Código: " + v.getCodigo()
                + " | " + v.getRota().getOrigem().getNomeCidade()
                + " -> " + v.getRota().getDestino().getNomeCidade()
                + " | Data: " + formatarData(v.getData())
                + " | Preço: R$ " + String.format("%.2f", v.getPrecoBase())
                + " | Vagas: " + v.getVagasDisponiveis();
    }

    private static String formatarData(LocalDate data) {
        return data != null ? data.format(FORMATADOR_DATA) : "";
    }
}
