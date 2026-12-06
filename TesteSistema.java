import controller.EstoqueController;
import exception.DadosInvalidosException;
import exception.EstoqueInsuficienteException;
import exception.OperacaoNaoPermitidaException;
import java.io.EOFException;
import java.nio.file.Files;
import java.util.Scanner;
import model.Categoria;
import model.Fornecedor;
import model.Movimentacao;
import model.Produto;
import model.Usuario;
import repository.Database;

public class TesteSistema {

    private static Scanner scanner = new Scanner(System.in);
    private static EstoqueController controller;

    public static void main(String[] args) {
        try {
            if (args != null && args.length == 1 && "--basico".equals(args[0])) {
                executarRoteiroQA();
                return;
            }
            abrirBaseDescartavel();
            controller = new EstoqueController();
            identificarUsuario();
            int opcao = -1;
            while (opcao != 0) {
                mostrarMenu();
                System.out.print("Opcao: ");
                try {
                    opcao = Integer.parseInt(lerLinha().strip());
                } catch (NumberFormatException e) {
                    System.out.println("Opcao invalida. Digite um numero de 0 a 9.");
                    continue;
                }
                executarOpcao(opcao);
            }
        } catch (EOFException e) {
            System.out.println("Entrada encerrada.");
        } catch (Exception e) {
            throw new IllegalStateException("Roteiro interrompido.", e);
        }
        System.out.println("Sistema encerrado.");
    }

    private static void abrirBaseDescartavel() throws Exception {
        var arquivo = Files.createTempDirectory("alphafield-scanner-").resolve("teste.db");
        Database.configurarBanco("jdbc:sqlite:" + arquivo);
    }

    private static void identificarUsuario() throws Exception {
        System.out.print("Nome do usuario: ");
        String nome = lerLinha();
        System.out.print("Login: ");
        String login = lerLinha();
        System.out.print("Senha: ");
        String senha = lerLinha();
        System.out.print("Perfil (primeiro acesso: GERENTE; novo cadastro comum: OPERADOR): ");
        String perfil = lerLinha();
        controller.iniciarSessao(nome, login, senha, perfil);
        Usuario usuario = controller.getUsuarioLogado();
        System.out.println("Sessao iniciada para " + usuario.getNome()
                + " como " + usuario.getPerfil() + ".");
    }

    private static void mostrarMenu() {
        System.out.println("\n--- ALPHAFIELD - TESTE ---");
        System.out.println("1 Categoria  2 Fornecedor  3 Usuario  4 Produto");
        System.out.println("5 Entrada    6 Saida       7 Estorno  8 Listar tudo");
        System.out.println("9 Roteiro QA reproduzivel   0 Sair");
    }

    private static void executarOpcao(int opcao) throws EOFException {
        try {
            if (opcao == 1) {
                testarCategoria();
            } else if (opcao == 2) {
                testarFornecedor();
            } else if (opcao == 3) {
                testarUsuario();
            } else if (opcao == 4) {
                testarProduto();
            } else if (opcao == 5) {
                testarEntrada();
            } else if (opcao == 6) {
                testarSaida();
            } else if (opcao == 7) {
                testarEstorno();
            } else if (opcao == 8) {
                listarTudo();
            } else if (opcao == 9) {
                executarRoteiroQA();
            } else if (opcao != 0) {
                System.out.println("Opcao invalida. Digite um numero de 0 a 9.");
            }
        } catch (EOFException e) {
            throw e;
        } catch (Exception e) {
            System.out.println("Operacao nao realizada: " + e.getMessage());
        }
    }

    private static void testarCategoria() throws Exception {
        System.out.println("1-Cadastrar 2-Excluir 3-Listar 4-Atualizar");
        int opcao = lerInteiro("Opcao: ");
        if (opcao == 1) {
            System.out.print("Nome: ");
            String nome = lerLinha();
            System.out.print("Descricao: ");
            String descricao = lerLinha();
            controller.cadastrarCategoria(nome, descricao);
        } else if (opcao == 2) {
            controller.excluirCategoria(buscarCategoria(lerInteiro("Id: ")));
        } else if (opcao == 4) {
            Categoria categoria = buscarCategoria(lerInteiro("Id: "));
            System.out.print("Novo nome: ");
            String nome = lerLinha();
            System.out.print("Nova descricao: ");
            String descricao = lerLinha();
            controller.atualizarCategoria(categoria, nome, descricao);
        } else {
            listarCategorias();
        }
    }

    private static void testarFornecedor() throws Exception {
        System.out.println("1-Cadastrar 2-Excluir 3-Listar 4-Atualizar");
        int opcao = lerInteiro("Opcao: ");
        if (opcao == 1) {
            System.out.print("Empresa: ");
            String empresa = lerLinha();
            System.out.print("CNPJ: ");
            String cnpj = lerLinha();
            System.out.print("Telefone: ");
            String telefone = lerLinha();
            controller.cadastrarFornecedor(empresa, cnpj, telefone);
        } else if (opcao == 2) {
            controller.excluirFornecedor(buscarFornecedor(lerInteiro("Id: ")));
        } else if (opcao == 4) {
            Fornecedor fornecedor = buscarFornecedor(lerInteiro("Id: "));
            System.out.print("Empresa: ");
            String empresa = lerLinha();
            System.out.print("CNPJ: ");
            String cnpj = lerLinha();
            System.out.print("Telefone: ");
            String telefone = lerLinha();
            controller.atualizarFornecedor(fornecedor, empresa, cnpj, telefone);
        } else {
            listarFornecedores();
        }
    }

    private static void testarUsuario() throws Exception {
        System.out.println("1-Cadastrar 2-Excluir 3-Listar 4-Atualizar");
        int opcao = lerInteiro("Opcao: ");
        if (opcao == 1) {
            System.out.print("Nome: ");
            String nome = lerLinha();
            System.out.print("Login: ");
            String login = lerLinha();
            System.out.print("Senha: ");
            String senha = lerLinha();
            System.out.print("Perfil: ");
            String perfil = lerLinha();
            controller.cadastrarUsuario(nome, login, senha, perfil);
        } else if (opcao == 2) {
            Usuario usuario = buscarUsuario(lerInteiro("Id: "));
            controller.excluirUsuario(usuario);
        } else if (opcao == 4) {
            Usuario usuario = buscarUsuario(lerInteiro("Id: "));
            System.out.print("Nome: ");
            String nome = lerLinha();
            System.out.print("Login: ");
            String login = lerLinha();
            System.out.print("Senha nova (vazio mantem): ");
            String senha = lerLinha();
            System.out.print("Perfil: ");
            String perfil = lerLinha();
            controller.atualizarUsuario(usuario, nome, login, senha, perfil);
        } else {
            listarUsuarios();
        }
    }

    private static void testarProduto() throws Exception {
        System.out.println("1-Cadastrar 2-Excluir 3-Listar 4-Atualizar");
        int opcao = lerInteiro("Opcao: ");
        if (opcao == 1) {
            System.out.print("Codigo: ");
            String codigo = lerLinha();
            System.out.print("Nome: ");
            String nome = lerLinha();
            Categoria categoria = buscarCategoria(lerInteiro("Id categoria: "));
            Fornecedor fornecedor = buscarFornecedor(lerInteiro("Id fornecedor: "));
            int quantidade = lerInteiro("Quantidade: ");
            double preco = lerDouble("Preco: ");
            int minimo = lerInteiro("Estoque minimo: ");
            System.out.print("Validade dd/MM/yyyy: ");
            String validade = lerLinha();
            controller.cadastrarProduto(codigo, nome, categoria, fornecedor, quantidade,
                    preco, minimo, validade);
        } else if (opcao == 2) {
            controller.excluirProduto(buscarProduto(lerInteiro("Id: ")));
        } else if (opcao == 4) {
            Produto produto = buscarProduto(lerInteiro("Id: "));
            System.out.print("Codigo: ");
            String codigo = lerLinha();
            System.out.print("Nome: ");
            String nome = lerLinha();
            Categoria categoria = buscarCategoria(lerInteiro("Id categoria: "));
            Fornecedor fornecedor = buscarFornecedor(lerInteiro("Id fornecedor: "));
            int quantidade = lerInteiro("Quantidade: ");
            double preco = lerDouble("Preco: ");
            int minimo = lerInteiro("Estoque minimo: ");
            System.out.print("Validade dd/MM/yyyy: ");
            String validade = lerLinha();
            controller.atualizarProduto(produto, codigo, nome, categoria, fornecedor,
                    quantidade, preco, minimo, validade);
        } else {
            listarProdutos();
        }
    }

    private static void testarEntrada() throws Exception {
        Produto produto = buscarProduto(lerInteiro("Id produto: "));
        int quantidade = lerInteiro("Quantidade entrada: ");
        System.out.print("Observacao: ");
        controller.registrarEntrada(produto, quantidade, lerLinha());
    }

    private static void testarSaida() throws Exception {
        Produto produto = buscarProduto(lerInteiro("Id produto: "));
        int quantidade = lerInteiro("Quantidade saida: ");
        System.out.print("Observacao: ");
        controller.registrarSaida(produto, quantidade, lerLinha());
    }

    private static void testarEstorno() throws Exception {
        listarMovimentacoes();
        int id = lerInteiro("Id da movimentacao: ");
        for (Movimentacao movimentacao : controller.listarMovimentacoes()) {
            if (movimentacao.getId() == id) {
                controller.estornarMovimentacao(movimentacao);
                return;
            }
        }
        System.out.println("Movimentacao nao encontrada.");
    }

    private static void executarRoteiroQA() throws Exception {
        // Cada roteiro cria os proprios dados, sem limpar o banco do menu.
        String bancoMenu = Database.getUrlBanco();
        Usuario sessao = controller == null ? null : controller.getUsuarioLogado();
        try {
            abrirBaseDescartavel();
            EstoqueController teste = new EstoqueController();
            teste.iniciarSessao("Gerente QA", "qa", "somente-teste", "GERENTE");
            Categoria categoria = teste.cadastrarCategoria("Secos", "");
            Fornecedor fornecedor = teste.cadastrarFornecedor("Fornecedor QA", "QA-01", "");
            Produto produto = teste.cadastrarProduto("A", "Arroz", categoria, fornecedor, 8, 2.5, 2, "31/12/2032");
            Movimentacao entrada = teste.registrarEntrada(produto, 2, "");
            Movimentacao saida = teste.registrarSaida(produto, 3, "");
            verificar("Entrada e saida", produto.getQuantidade() == 7
                    && teste.listarProdutos().get(0).getQuantidade() == 7
                    && teste.listarMovimentacoes().size() == 2);
            esperar(DadosInvalidosException.class, () -> teste.registrarEntrada(produto, 0, ""));
            esperar(EstoqueInsuficienteException.class, () -> teste.registrarSaida(produto, 8, ""));
            teste.cadastrarUsuario("Operador QA", "op", "somente-teste", "OPERADOR");
            teste.iniciarSessao("Operador QA", "op", "somente-teste", "OPERADOR");
            esperar(OperacaoNaoPermitidaException.class, () -> teste.estornarMovimentacao(entrada));
            verificar("Rejeicoes preservam saldo e historico", teste.listarProdutos().get(0).getQuantidade() == 7
                    && teste.listarMovimentacoes().size() == 2);

            teste.iniciarSessao("Gerente QA", "qa", "somente-teste", "GERENTE");
            teste.estornarMovimentacao(entrada);
            var historico = teste.listarMovimentacoes();
            verificar("Gerente estorna a entrada e preserva a saida",
                    teste.listarProdutos().get(0).getQuantidade() == 5
                    && historico.size() == 1 && historico.get(0).getId() == saida.getId());
            esperar(OperacaoNaoPermitidaException.class, () -> teste.estornarMovimentacao(entrada));
            historico = teste.listarMovimentacoes();
            verificar("Estorno repetido preserva saldo e historico",
                    teste.listarProdutos().get(0).getQuantidade() == 5
                    && historico.size() == 1 && historico.get(0).getId() == saida.getId());
            teste.estornarMovimentacao(saida);
            verificar("Gerente estorna a saida e recupera o saldo inicial",
                    teste.listarProdutos().get(0).getQuantidade() == 8 && teste.listarMovimentacoes().isEmpty());
        } finally {
            Database.configurarBanco(bancoMenu);
            if (sessao != null) {
                controller = new EstoqueController();
                controller.iniciarSessao(sessao.getNome(), sessao.getLogin(), sessao.getSenha(), sessao.getPerfil());
            }
        }
    }

    private interface AcaoTeste {
        void executar() throws Exception;
    }

    private static void esperar(Class<? extends Exception> esperada, AcaoTeste acao) throws Exception {
        try {
            acao.executar();
        } catch (Exception e) {
            if (!esperada.isInstance(e)) throw e;
            verificar(esperada.getSimpleName(), e.getMessage() != null && !e.getMessage().isBlank());
            return;
        }
        throw new AssertionError("Excecao esperada: " + esperada.getSimpleName());
    }

    private static void verificar(String caso, boolean passou) {
        if (!passou) throw new AssertionError(caso);
        System.out.println("[PASSOU] " + caso);
    }

    private static Categoria buscarCategoria(int id) throws Exception {
        for (Categoria item : controller.listarCategorias()) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new Exception("Categoria nao encontrada.");
    }

    private static Fornecedor buscarFornecedor(int id) throws Exception {
        for (Fornecedor item : controller.listarFornecedores()) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new Exception("Fornecedor nao encontrado.");
    }

    private static Produto buscarProduto(int id) throws Exception {
        for (Produto item : controller.listarProdutos()) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new Exception("Produto nao encontrado.");
    }

    private static Usuario buscarUsuario(int id) throws Exception {
        for (Usuario item : controller.listarUsuarios()) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new Exception("Usuario nao encontrado.");
    }

    private static void listarCategorias() throws Exception {
        for (Categoria item : controller.listarCategorias()) {
            System.out.println(item.getId() + " - " + item);
        }
    }

    private static void listarFornecedores() throws Exception {
        for (Fornecedor item : controller.listarFornecedores()) {
            System.out.println(item.getId() + " - " + item);
        }
    }

    private static void listarUsuarios() throws Exception {
        for (Usuario item : controller.listarUsuarios()) {
            System.out.println(item.getId() + " - " + item);
        }
    }

    private static void listarProdutos() throws Exception {
        for (Produto item : controller.listarProdutos()) {
            System.out.println(item.getId() + " - " + item.getNome() + " / "
                    + item.getQuantidade());
        }
    }

    private static void listarMovimentacoes() throws Exception {
        for (Movimentacao item : controller.listarMovimentacoes()) {
            System.out.println(item.getId() + " - " + item.getTipo() + " / "
                    + item.getQuantidade());
        }
    }

    private static void listarTudo() throws Exception {
        listarCategorias();
        listarFornecedores();
        listarUsuarios();
        listarProdutos();
        listarMovimentacoes();
    }

    private static String lerLinha() throws EOFException {
        if (!scanner.hasNextLine()) throw new EOFException();
        return scanner.nextLine();
    }

    private static int lerInteiro(String mensagem) throws EOFException {
        System.out.print(mensagem);
        return Integer.parseInt(lerLinha());
    }

    private static double lerDouble(String mensagem) throws EOFException {
        System.out.print(mensagem);
        return Produto.interpretarPreco(lerLinha());
    }
}
