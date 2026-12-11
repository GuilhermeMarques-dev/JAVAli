import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class App {

    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale LOCALE_BR = Locale.of("pt", "BR");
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
        IO.println("\n=========== XAVi Viagens ===========");
        IO.println("1 - Cadastrar cliente");
        IO.println("2 - Cadastrar voo");
        IO.println("3 - Procurar voos");
        IO.println("4 - Comprar bilhete");
        IO.println("5 - Relatório: dados de um cliente");
        IO.println("6 - Relatório: bilhetes vendidos por origem");
        IO.println("7 - Relatório: total arrecadado e comissão");
        IO.println("8 - Alterar perfil de cliente");
        IO.println("9 - Relatório: top 5 clientes com maior gasto");
        IO.println("10 - Relatório: valor total de bilhetes por cidade de origem");
        IO.println("11 - Relatório: bilhetes chegando em uma cidade e data");
        IO.println("12 - Relatório: comparar valor vendido entre duas datas");
        IO.println("0 - Sair");
        IO.print("Escolha uma opção: ");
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
        IO.println("\n=== PROCURAR VOOS ===");

        if (voos == null || voos.isEmpty()) {
            IO.println("Nenhum voo cadastrado no sistema.");
            return;
        }
        if (rotas == null || rotas.isEmpty()) {
            IO.println("Nenhuma rota disponível.");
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
            IO.println("Nenhum voo encontrado para esta rota.");
            return;
        }
        voosEncontrados.stream()
                .map(App::formatarResumoVoo)
                .forEach(IO::println);
    }

    private static String formatarResumoVoo(Voo v) {
        return "Código: " + v.getCodigo()
                + " | Data: " + formatarData(v.getData())
                + " | Preço: R$ " + formatarValor(v.getPrecoBase())
                + " | Vagas: " + v.getVagasDisponiveis();
    }

    void main() {
        try (Scanner sc = new Scanner(System.in)) {
            List<Rota> rotas = gerarRotas();
            List<Voo> voos = new GeradorVoos().gerar(rotas, LocalDate.now());
            List<Cliente> clientes = new ArrayList<>();
            new GeradorBilhetes().gerar(voos).forEach(b -> clientes.add(b.getCliente()));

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
                case 5 -> relatorioCliente(sc, clientes);
                case 6 -> relatorioBilhetesPorOrigem(clientes);
                case 7 -> relatorioTotalArrecadado(clientes);
                case 8 -> alterarPerfilCliente(sc, clientes);
                case 9 -> relatorioTop5Clientes(clientes);
                case 10 -> relatorioValorPorOrigem(sc, clientes);
                case 11 -> relatorioBilhetesChegando(sc, clientes);
                case 12 -> relatorioCompararDatas(sc, clientes);
                case 0 -> { }
                default -> IO.println("Opção inválida. Tente novamente.");
            }
        } catch (NumberFormatException e) {
            IO.println("Entrada inválida: digite apenas números onde for pedido um número.");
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
        IO.println("Cliente cadastrado. ID de registro: " + novo.getId_registro()
                + " | Perfil: " + formatarNomePerfil(perfil));
    }

    private static String lerApenasTexto(Scanner sc, String rotulo) {
        while (true) {
            IO.print(rotulo);
            String texto = sc.nextLine().trim();
            if (validarTextoApenasLetras(texto)) {
                return texto;
            }
        }
    }

    private static boolean validarTextoApenasLetras(String texto) {
        if (texto.isEmpty()) {
            IO.println("Valor obrigatório.");
            return false;
        }
        if (!texto.matches("[\\p{L} ]+")) {
            IO.println("Use apenas letras (sem números ou símbolos).");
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
            IO.println("Escolha o perfil do cliente:");
            IO.println("1 - Cliente Regular (13% de desconto a cada 5º bilhete)");
            IO.println("2 - Funcionário (90% de desconto em qualquer bilhete)");
            IO.println("3 - Parente de primeiro grau (75% de desconto em até 2 bilhetes/ano)");
            IO.print("Opção de perfil: ");

            int opcao = lerOpcaoInteira(sc);
            Optional<IPerfil> perfil = criarPerfilPorOpcao(opcao);
            if (perfil.isPresent()) {
                return perfil.get();
            }
            IO.println("Perfil inválido! Escolha 1, 2 ou 3.");
        }
    }

    public static void alterarPerfilCliente(Scanner sc, List<Cliente> clientes) {
        if (clientes == null || clientes.isEmpty()) {
            IO.println("Nenhum cliente cadastrado.");
            return;
        }

        IO.println("\n=== ALTERAR PERFIL DE CLIENTE ===");
        IO.print("Informe o ID de registro do cliente: ");
        int idCliente = Integer.parseInt(sc.nextLine().trim());

        Cliente cliente = buscarClientePorId(clientes, idCliente).orElse(null);
        if (cliente == null) {
            IO.println("Cliente não encontrado!");
            return;
        }

        IPerfil novoPerfil = selecionarPerfil(sc);
        cliente.setPerfil(novoPerfil);
        IO.println("Perfil do cliente " + cliente.getNome() + " " + cliente.getSobrenome()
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
            IO.println("Escolha o tipo de bilhete:");
            IO.println("1 - Regular (sem limite de voos)");
            IO.println("2 - Promocional (20% de desconto, máximo de " + Bilhete.MAX_VOOS_PROMO + " voos)");
            IO.print("Opção de bilhete: ");

            int opcao = lerOpcaoInteira(sc);
            Optional<TipoBilhete> tipo = obterTipoBilhetePorOpcao(opcao);
            if (tipo.isPresent()) {
                return tipo.get();
            }
            IO.println("Tipo de bilhete inválido! Escolha 1 ou 2.");
        }
    }

    public static List<Voo> gerarVoosSimulados(List<Rota> rotas, List<Voo> voos, LocalDate dataInicial) {
        return gerarVoosSimulados(rotas, voos, dataInicial, new GeradorVoos());
    }

    public static List<Voo> gerarVoosSimulados(
            List<Rota> rotas, List<Voo> voos, LocalDate dataInicial, GeradorVoos geradorVoos) {
        if (rotas == null || rotas.isEmpty()) {
            IO.println("Nenhuma rota disponível para gerar voos.");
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
            IO.println("Nenhum voo disponível para gerar bilhetes.");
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

        IO.println("\n=== DADOS SIMULADOS GERADOS ===");
        IO.println("Voos gerados: " + voosGerados.size());
        IO.println("Bilhetes gerados: " + bilhetesGerados.size());
        IO.println("Total de clientes cadastrados: " + clientes.size());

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

    public static Voo cadastrarVoo(Scanner sc, List<Rota> rotas, List<Voo> voos) {
        if (rotas == null || rotas.isEmpty()) {
            IO.println("Nenhuma rota cadastrada para criar um voo.");
            return null;
        }

        IO.println("\n=== CADASTRAR VOO ===");
        Rota rotaEscolhida = selecionarRota(sc, rotas);
        if (rotaEscolhida == null) {
            return null;
        }

        LocalDate dataVoo = lerDataVoo(sc);
        double precoBase = lerPrecoBase(sc);

        Voo novoVoo = new Voo(rotaEscolhida, dataVoo, precoBase);
        voos.add(novoVoo);

        IO.println("Voo cadastrado com sucesso! Código: " + novoVoo.getCodigo());
        return novoVoo;
    }

    private static LocalDate lerDataVoo(Scanner sc) {
        while (true) {
            IO.print("Digite a data do voo (dd/MM/yyyy): ");
            String dataStr = sc.nextLine().trim();
            try {
                return LocalDate.parse(dataStr, FORMATADOR_DATA);
            } catch (DateTimeParseException e) {
                IO.println("Formato de data inválido! Use dd/MM/yyyy.");
            }
        }
    }

    private static double lerPrecoBase(Scanner sc) {
        IO.print("Digite o preço base do voo: R$ ");
        return Double.parseDouble(sc.nextLine().trim().replace(",", "."));
    }

    public static void comprarBilhete(Scanner sc, List<Cliente> clientes, List<Voo> voos) {
        if (clientes == null || clientes.isEmpty()) {
            IO.println("Nenhum cliente cadastrado.");
            return;
        }
        if (voos == null || voos.isEmpty()) {
            IO.println("Nenhum voo disponível.");
            return;
        }

        IO.println("\n=== COMPRAR BILHETE ===");
        IO.print("Informe o ID de registro do cliente: ");
        int idCliente = Integer.parseInt(sc.nextLine().trim());

        Cliente clienteEscolhido = buscarClientePorId(clientes, idCliente).orElse(null);
        if (clienteEscolhido == null) {
            IO.println("Cliente não encontrado!");
            return;
        }

        ECidade[] cidades = ECidade.values();
        IO.println("\nCidades:");
        IntStream.range(0, cidades.length)
                .mapToObj(i -> (i + 1) + " - " + cidades[i].getNomeCidade())
                .forEach(IO::println);

        IO.print("Escolha a cidade de origem: ");
        int indiceOrigem = Integer.parseInt(sc.nextLine().trim()) - 1;
        IO.print("Escolha a cidade de destino: ");
        int indiceDestino = Integer.parseInt(sc.nextLine().trim()) - 1;

        if (indiceOrigem < 0 || indiceOrigem >= cidades.length
                || indiceDestino < 0 || indiceDestino >= cidades.length
                || indiceOrigem == indiceDestino) {
            IO.println("Origem ou destino inválido!");
            return;
        }

        ECidade origem = cidades[indiceOrigem];
        ECidade destino = cidades[indiceDestino];
        List<Voo> voosDoTrecho = voos.stream()
                .filter(v -> v != null && v.temVaga()
                        && v.getRota().getOrigem() == origem
                        && v.getRota().getDestino() == destino)
                .collect(Collectors.toList());

        if (voosDoTrecho.isEmpty()) {
            IO.println("Nenhum voo com vagas disponíveis para "
                    + origem.getNomeCidade() + " -> " + destino.getNomeCidade() + ".");
            return;
        }

        TipoBilhete tipoBilhete = selecionarTipoBilhete(sc);
        Bilhete bilhete = new Bilhete(clienteEscolhido, tipoBilhete);
        adicionarVoosAoBilhete(sc, bilhete, voos, voosDoTrecho);

        if (bilhete.getOrigem() != null) {
            comprarBilhete(clienteEscolhido, bilhete);
        } else {
            IO.println("Nenhum voo foi adicionado. Compra cancelada.");
        }
    }

    private static Optional<Cliente> buscarClientePorId(List<Cliente> clientes, int idCliente) {
        return clientes.stream()
                .filter(c -> c != null && c.getId_registro() == idCliente)
                .findFirst();
    }

    private static void adicionarVoosAoBilhete(Scanner sc, Bilhete bilhete, List<Voo> voos, List<Voo> voosDoTrecho) {
        Voo ultimoVoo = null;

        while (true) {
            List<Voo> voosExibidos = obterVoosParaExibicao(voos, voosDoTrecho, ultimoVoo);
            if (voosExibidos.isEmpty()) {
                break;
            }

            exibirListaVoos(voosExibidos);

            IO.print("Escolha o número do voo para adicionar ao bilhete (ou 0 para finalizar): ");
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
                    IO.println("Limite máximo de " + Bilhete.MAX_VOOS_PROMO
                            + " voos atingido para bilhete promocional.");
                    break;
                }
            }

            if (!desejaAdicionarConexao(sc)) {
                break;
            }
        }
    }

    private static List<Voo> obterVoosParaExibicao(List<Voo> voos, List<Voo> voosDoTrecho, Voo ultimoVoo) {
        if (ultimoVoo == null) {
            IO.println("\nVoos disponíveis:");
            return voosDoTrecho;
        }

        ECidade cidadeAtual = ultimoVoo.getRota().getDestino();
        LocalDate dataAtual = ultimoVoo.getData();
        List<Voo> compativeis = procurarVoosCompativeis(voos, cidadeAtual, dataAtual);

        if (compativeis.isEmpty()) {
            IO.println("\nNenhum voo compatível disponível saindo de "
                    + cidadeAtual.getNomeCidade()
                    + " para as datas " + formatarData(dataAtual)
                    + " ou " + formatarData(dataAtual.plusDays(1)) + ".");
        } else {
            IO.println("\nVoos compatíveis saindo de " + cidadeAtual.getNomeCidade()
                    + " (" + formatarData(dataAtual)
                    + " ou " + formatarData(dataAtual.plusDays(1)) + "):");
        }
        return compativeis;
    }

    private static Voo obterVooPorOpcao(List<Voo> voosExibidos, int opcaoVoo) {
        int indiceVoo = opcaoVoo - 1;
        if (indiceVoo < 0 || indiceVoo >= voosExibidos.size()) {
            IO.println("Opção de voo inválida!");
            return null;
        }

        Voo vooEscolhido = voosExibidos.get(indiceVoo);
        if (!vooEscolhido.temVaga()) {
            IO.println("Este voo não possui vagas disponíveis!");
            return null;
        }

        return vooEscolhido;
    }

    private static boolean tentarAdicionarVoo(Bilhete bilhete, Voo vooEscolhido) {
        if (bilhete.adicionarVoo(vooEscolhido)) {
            vooEscolhido.reservarAssento();
            IO.println("Voo adicionado ao bilhete com sucesso!");
            return true;
        }
        IO.println("Não foi possível adicionar este voo (verifique conexão de origem/destino e datas).");
        return false;
    }

    private static boolean desejaAdicionarConexao(Scanner sc) {
        IO.print("Deseja adicionar outro voo (conexão) a este bilhete? (S/N): ");
        return sc.nextLine().trim().equalsIgnoreCase("S");
    }

    public static void comprarBilhete(Cliente cliente, Bilhete bilhete) {
        if (cliente == null || bilhete == null) {
            IO.println("Cliente ou bilhete inválido.");
            return;
        }
        cliente.comprarBilhete(bilhete);
        exibirResumoCompra(cliente, bilhete);
    }

    private static void exibirResumoCompra(Cliente cliente, Bilhete bilhete) {
        IO.println("\nCompra concluída com sucesso!");
        IO.println("Bilhete nº: " + bilhete.getNumero());
        IO.println("Tipo: " + bilhete.getTipo().getDescricao());
        IO.println("Cliente: " + cliente.getNome() + " " + cliente.getSobrenome()
                + " (" + formatarNomePerfil(cliente.getPerfil()) + ")");
        if (temDesconto(bilhete)) {
            IO.println("Desconto de " + percentualDesconto(bilhete) + "% aplicado pela compra antecipada.");
        }
        if (temDescontoPerfil(bilhete)) {
            IO.println("Desconto de " + percentualDescontoPerfil(bilhete) + "% aplicado pelo perfil "
                    + formatarNomePerfil(cliente.getPerfil()) + ".");
        }
        IO.println("Valor final do bilhete: R$ " + formatarValor(bilhete.calcularValor()));
    }

    private static boolean temDesconto(Bilhete bilhete) {
        return bilhete.getDesconto() < 1;
    }

    private static long percentualDesconto(Bilhete bilhete) {
        return Math.round((1 - bilhete.getDesconto()) * 100);
    }

    private static boolean temDescontoPerfil(Bilhete bilhete) {
        return descontoPerfil(bilhete) > 0;
    }

    private static long percentualDescontoPerfil(Bilhete bilhete) {
        return Math.round(descontoPerfil(bilhete) * 100);
    }

    private static double descontoPerfil(Bilhete bilhete) {
        Cliente cliente = bilhete.getCliente();
        return cliente.getPerfil().calcularDesconto(cliente, bilhete);
    }

    /*
    Relatórios
    - Dados de um cliente
    - Bilhetes vendidos por origem
    - Total arrecadado e comissão
    */

    private static final double PERCENTUAL_COMISSAO = 0.06;

    public static void relatorioCliente(Scanner sc, List<Cliente> clientes) {
        IO.println("\n=== RELATÓRIO: DADOS DO CLIENTE ===");
        if (clientes == null || clientes.isEmpty()) {
            IO.println("Nenhum cliente cadastrado.");
            return;
        }

        IO.print("Informe o ID de registro do cliente: ");
        int idCliente = Integer.parseInt(sc.nextLine().trim());

        Cliente cliente = buscarClientePorId(clientes, idCliente).orElse(null);
        if (cliente == null) {
            IO.println("Cliente não encontrado!");
            return;
        }

        exibirDadosCliente(cliente);
        exibirBilhetesCliente(cliente);
    }

    private static void exibirDadosCliente(Cliente cliente) {
        IO.println("ID: " + cliente.getId_registro());
        IO.println("Nome: " + cliente.getNome() + " " + cliente.getSobrenome());
        IO.println("Bilhetes comprados: " + cliente.getBilhetes().size());
    }

    private static void exibirBilhetesCliente(Cliente cliente) {
        if (cliente.getBilhetes().isEmpty()) {
            IO.println("Este cliente ainda não comprou bilhetes.");
            return;
        }
        cliente.getBilhetes().stream()
                .map(App::formatarBilhete)
                .forEach(IO::println);
        IO.println("Total gasto: R$ " + formatarValor(cliente.totalGasto()));
    }

    private static String formatarBilhete(Bilhete b) {
        String linha = "Bilhete nº " + b.getNumero()
                + " | " + b.getOrigem().getNomeCidade() + " -> " + b.getDestino().getNomeCidade()
                + " | " + b.getVoos().size() + " voo(s)"
                + " | Data: " + formatarData(b.getVoos().get(0).getData())
                + " | R$ " + formatarValor(b.calcularValor());
        if (temDesconto(b)) {
            linha += " (desconto de " + percentualDesconto(b) + "%)";
        }
        if (temDescontoPerfil(b)) {
            linha += " (desconto de perfil de " + percentualDescontoPerfil(b) + "%)";
        }
        return linha;
    }

    public static void relatorioBilhetesPorOrigem(List<Cliente> clientes) {
        IO.println("\n=== RELATÓRIO: BILHETES VENDIDOS POR ORIGEM ===");
        List<Bilhete> bilhetes = listarBilhetesVendidos(clientes);
        if (bilhetes.isEmpty()) {
            IO.println("Nenhum bilhete vendido.");
            return;
        }

        Arrays.stream(ECidade.values())
                .map(origem -> formatarLinhaOrigem(origem, filtrarBilhetesPorOrigem(bilhetes, origem)))
                .forEach(IO::println);
        IO.println("Total: " + bilhetes.size() + " bilhete(s)");
    }

    private static List<Bilhete> filtrarBilhetesPorOrigem(List<Bilhete> bilhetes, ECidade origem) {
        return bilhetes.stream()
                .filter(b -> b.getOrigem() == origem)
                .collect(Collectors.toList());
    }

    private static String formatarLinhaOrigem(ECidade origem, List<Bilhete> bilhetesDaOrigem) {
        return origem.getNomeCidade() + ": " + bilhetesDaOrigem.size() + " bilhete(s)"
                + " | R$ " + formatarValor(somarValores(bilhetesDaOrigem));
    }

    public static void relatorioTotalArrecadado(List<Cliente> clientes) {
        IO.println("\n=== RELATÓRIO: TOTAL ARRECADADO E COMISSÃO ===");
        List<Bilhete> bilhetes = listarBilhetesVendidos(clientes);
        if (bilhetes.isEmpty()) {
            IO.println("Nenhum bilhete vendido.");
            return;
        }

        double totalArrecadado = somarValores(bilhetes);
        IO.println("Bilhetes vendidos: " + bilhetes.size());
        IO.println("Total arrecadado: R$ " + formatarValor(totalArrecadado));
        IO.println("Comissão (" + Math.round(PERCENTUAL_COMISSAO * 100) + "%): R$ "
                + formatarValor(calcularComissao(totalArrecadado)));
    }

    private static double calcularComissao(double totalArrecadado) {
        return totalArrecadado * PERCENTUAL_COMISSAO;
    }

    private static List<Bilhete> listarBilhetesVendidos(List<Cliente> clientes) {
        if (clientes == null) {
            return List.of();
        }
        return clientes.stream()
                .filter(c -> c != null)
                .flatMap(c -> c.getBilhetes().stream())
                .collect(Collectors.toList());
    }

    private static double somarValores(List<Bilhete> bilhetes) {
        return bilhetes.stream()
                .mapToDouble(Bilhete::calcularValor)
                .sum();
    }

    private static String formatarValor(double valor) {
        return String.format(LOCALE_BR, "%,.2f", valor);
    }

    /*
    Aluno 3) Relatórios da Sprint Final
    - Top 5 clientes com maior gasto
    - Valor total dos bilhetes vendidos com uma cidade de origem escolhida
    - Bilhetes chegando a uma cidade escolhida em uma data escolhida
    - Data, entre duas escolhidas, com o maior valor vendido em bilhetes
    Implementado por Guilherme Marques (Aluno 2) com auxílio de Inteligência Artificial:
    Claude Code (Anthropic), modelo Claude Opus 5.5.
    */

    public static void relatorioTop5Clientes(List<Cliente> clientes) {
        IO.println("\n=== RELATÓRIO: TOP 5 CLIENTES COM MAIOR GASTO ===");
        List<Cliente> top5 = clientes.stream()
                .sorted(Comparator.comparingDouble(Cliente::totalGasto).reversed())
                .limit(5)
                .toList();

        if (top5.isEmpty()) {
            IO.println("Nenhum cliente cadastrado.");
            return;
        }
        IntStream.range(0, top5.size())
                .mapToObj(i -> (i + 1) + "º - " + top5.get(i).getNome() + " " + top5.get(i).getSobrenome()
                        + " (ID " + top5.get(i).getId_registro() + ")"
                        + " | R$ " + formatarValor(top5.get(i).totalGasto()))
                .forEach(IO::println);
    }

    public static void relatorioValorPorOrigem(Scanner sc, List<Cliente> clientes) {
        IO.println("\n=== RELATÓRIO: VALOR TOTAL POR CIDADE DE ORIGEM ===");
        ECidade origem = selecionarCidade(sc, "Escolha a cidade de origem: ");
        if (origem == null) {
            return;
        }

        List<Bilhete> daOrigem = filtrarBilhetesPorOrigem(listarBilhetesVendidos(clientes), origem);
        IO.println(origem.getNomeCidade() + ": " + daOrigem.size() + " bilhete(s)"
                + " | Valor total: R$ " + formatarValor(somarValores(daOrigem)));
    }

    public static void relatorioBilhetesChegando(Scanner sc, List<Cliente> clientes) {
        IO.println("\n=== RELATÓRIO: BILHETES CHEGANDO EM UMA CIDADE E DATA ===");
        ECidade destino = selecionarCidade(sc, "Escolha a cidade de destino: ");
        if (destino == null) {
            return;
        }
        LocalDate data = lerData(sc, "Data de chegada (dd/MM/yyyy): ");

        List<Bilhete> chegando = listarBilhetesVendidos(clientes).stream()
                .filter(b -> b.getDestino() == destino && dataChegada(b).equals(data))
                .toList();

        if (chegando.isEmpty()) {
            IO.println("Nenhum bilhete chegando em " + destino.getNomeCidade() + " em " + formatarData(data) + ".");
            return;
        }
        chegando.stream()
                .map(App::formatarBilhete)
                .forEach(IO::println);
        IO.println("Total: " + chegando.size() + " bilhete(s)");
    }

    private static LocalDate dataChegada(Bilhete bilhete) {
        List<Voo> voos = bilhete.getVoos();
        return voos.get(voos.size() - 1).getData();
    }

    public static void relatorioCompararDatas(Scanner sc, List<Cliente> clientes) {
        IO.println("\n=== RELATÓRIO: COMPARAR VALOR VENDIDO ENTRE DUAS DATAS ===");
        LocalDate data1 = lerData(sc, "Primeira data (dd/MM/yyyy): ");
        LocalDate data2 = lerData(sc, "Segunda data (dd/MM/yyyy): ");

        List<Bilhete> bilhetes = listarBilhetesVendidos(clientes);
        double valor1 = valorVendidoEm(bilhetes, data1);
        double valor2 = valorVendidoEm(bilhetes, data2);

        IO.println(formatarData(data1) + ": R$ " + formatarValor(valor1));
        IO.println(formatarData(data2) + ": R$ " + formatarValor(valor2));

        if (valor1 > valor2) {
            IO.println("Maior valor vendido em " + formatarData(data1) + ".");
        } else if (valor2 > valor1) {
            IO.println("Maior valor vendido em " + formatarData(data2) + ".");
        } else {
            IO.println("As duas datas tiveram o mesmo valor vendido.");
        }
    }

    private static double valorVendidoEm(List<Bilhete> bilhetes, LocalDate data) {
        return somarValores(bilhetes.stream()
                .filter(b -> b.getDataCompra().equals(data))
                .toList());
    }

    private static ECidade selecionarCidade(Scanner sc, String rotulo) {
        ECidade[] cidades = ECidade.values();
        IntStream.range(0, cidades.length)
                .mapToObj(i -> (i + 1) + " - " + cidades[i].getNomeCidade())
                .forEach(IO::println);

        IO.print(rotulo);
        int indice = Integer.parseInt(sc.nextLine().trim()) - 1;
        if (indice < 0 || indice >= cidades.length) {
            IO.println("Cidade inválida!");
            return null;
        }
        return cidades[indice];
    }

    private static LocalDate lerData(Scanner sc, String rotulo) {
        while (true) {
            IO.print(rotulo);
            try {
                return LocalDate.parse(sc.nextLine().trim(), FORMATADOR_DATA);
            } catch (DateTimeParseException e) {
                IO.println("Formato de data inválido! Use dd/MM/yyyy.");
            }
        }
    }


    private static Rota selecionarRota(Scanner sc, List<Rota> rotas) {
        IO.println("Rotas disponíveis:");
        exibirListaRotas(rotas);

        IO.print("Escolha o número da rota: ");
        int indiceRota = Integer.parseInt(sc.nextLine().trim()) - 1;
        if (indiceRota < 0 || indiceRota >= rotas.size()) {
            IO.println("Rota inválida!");
            return null;
        }
        return rotas.get(indiceRota);
    }

    private static void exibirListaRotas(List<Rota> rotas) {
        IntStream.range(0, rotas.size())
                .mapToObj(i -> formatarRota(i + 1, rotas.get(i)))
                .forEach(IO::println);
    }

    private static String formatarRota(int indice, Rota r) {
        return indice + " - " + r.getOrigem().getNomeCidade()
                + " -> " + r.getDestino().getNomeCidade()
                + " (Código: " + r.gerarCodigo() + ")";
    }

    private static void exibirListaVoos(List<Voo> listaVoos) {
        IntStream.range(0, listaVoos.size())
                .mapToObj(i -> formatarVoo(i + 1, listaVoos.get(i)))
                .forEach(IO::println);
    }

    private static String formatarVoo(int indice, Voo v) {
        return indice + " - Código: " + v.getCodigo()
                + " | " + v.getRota().getOrigem().getNomeCidade()
                + " -> " + v.getRota().getDestino().getNomeCidade()
                + " | Data: " + formatarData(v.getData())
                + " | Preço: R$ " + formatarValor(v.getPrecoBase())
                + " | Vagas: " + v.getVagasDisponiveis();
    }

    private static String formatarData(LocalDate data) {
        return data != null ? data.format(FORMATADOR_DATA) : "";
    }
}
