package view;

import java.math.BigDecimal;

import controller.EstoqueController;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;
import java.util.Optional;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;
import model.Categoria;
import model.Fornecedor;
import model.Movimentacao;
import model.Produto;
import model.Usuario;
import repository.Database;

public class AlphafieldApp extends Application {

    private enum FiltroProduto { TODOS, EM_FALTA, ALERTAS }

    private enum Secao {
        PAINEL,
        ESTOQUE,
        PRODUTOS,
        CATEGORIAS_FORNECEDORES,
        USUARIOS
    }

    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private EstoqueController controller;
    private BorderPane raiz;
    private BorderPane conteudo;
    private Stage palco;
    private Label tituloToolbar;
    private Label breadcrumbToolbar;
    private Label statusBanco;
    private Label statusProdutos;
    private Label statusAlertas;
    private Button botaoPainel;
    private Button botaoEstoque;
    private Button botaoProdutos;
    private Button botaoCategoriasFornecedores;
    private Button botaoUsuarios;
    private Secao secaoAtiva;
    private int periodoPainel = 30;
    private NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    @Override
    public void start(Stage stage) {
        palco = stage;
        try {
            controller = new EstoqueController();
            if (!identificarUsuario()) {
                Platform.exit();
                return;
            }
            raiz = new BorderPane();
            raiz.setStyle(EstiloVisual.FUNDO);
            conteudo = new BorderPane();
            raiz.setCenter(conteudo);
            montarInterfacePrincipal();

            Scene cena = new Scene(raiz, 1360, 820);
            stage.setTitle("Alphafield - Controle de Estoque");
            stage.setMinWidth(1050);
            stage.setMinHeight(680);
            stage.setScene(cena);
            stage.show();
        } catch (Exception e) {
            mostrarErro("Nao foi possivel iniciar o sistema", e);
        }
    }

    private boolean identificarUsuario() {
        while (true) {
            Dialog<ButtonType> dialogo = new Dialog<ButtonType>();
            dialogo.setTitle("Identificacao Alphafield");
            dialogo.setHeaderText("Autenticacao local de usuario");
            dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            GridPane grade = new GridPane();
            grade.setHgap(10);
            grade.setVgap(10);
            grade.setPadding(new Insets(10));
            TextField nome = campo("Nome completo");
            TextField login = campo("Login");
            PasswordField senha = new PasswordField();
            senha.setPromptText("Senha");
            senha.setStyle(EstiloVisual.CAMPO);
            ComboBox<String> perfil = new ComboBox<String>();
            perfil.getItems().addAll("OPERADOR", "GERENTE");
            perfil.getSelectionModel().selectFirst();
            perfil.setMaxWidth(Double.MAX_VALUE);
            perfil.setStyle(EstiloVisual.CAMPO);

            grade.add(new Label("Nome"), 0, 0);
            grade.add(nome, 1, 0);
            grade.add(new Label("Login"), 0, 1);
            grade.add(login, 1, 1);
            grade.add(new Label("Senha"), 0, 2);
            grade.add(senha, 1, 2);
            grade.add(new Label("Perfil inicial"), 0, 3);
            grade.add(perfil, 1, 3);
            Label aviso = new Label("Primeiro acesso: selecione GERENTE. Outros gerentes precisam de cadastro por um gerente. Para entrar, vale o perfil salvo.");
            aviso.setWrapText(true);
            aviso.setStyle(EstiloVisual.SUBTITULO);
            grade.add(aviso, 0, 4, 2, 1);
            dialogo.getDialogPane().setContent(grade);

            Optional<ButtonType> resposta = dialogo.showAndWait();
            if (!resposta.isPresent() || resposta.get() != ButtonType.OK) {
                return false;
            }
            try {
                controller.iniciarSessao(nome.getText(), login.getText(), senha.getText(),
                        perfil.getValue());
                return true;
            } catch (Exception e) {
                mostrarErro("Nao foi possivel iniciar a sessao", e);
            }
        }
    }

    private void montarInterfacePrincipal() {
        raiz.setTop(criarToolbar());
        raiz.setLeft(criarBarraLateral());
        raiz.setBottom(criarBarraStatus());
        mostrarPainel();
    }

    private HBox criarToolbar() {
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(8, 18, 8, 18));
        toolbar.setMinHeight(54);
        toolbar.setPrefHeight(54);
        toolbar.setStyle(EstiloVisual.TOOLBAR);

        VBox identificacaoTela = new VBox(1);
        tituloToolbar = new Label("Painel");
        tituloToolbar.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        breadcrumbToolbar = new Label("Painel / Visao Geral");
        breadcrumbToolbar.setStyle(EstiloVisual.SUBTITULO);
        identificacaoTela.getChildren().addAll(tituloToolbar, breadcrumbToolbar);

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Usuario usuario = controller.getUsuarioLogado();
        Label avatar = new Label(usuario.getNome().substring(0, 1).toUpperCase());
        avatar.setAlignment(Pos.CENTER);
        avatar.setMinSize(28, 28);
        avatar.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white;"
                + " -fx-font-weight: bold; -fx-background-radius: 14;");
        Label operador = new Label(usuario.getNome() + " • " + usuario.getPerfil());
        operador.setStyle("-fx-text-fill: #334155; -fx-font-weight: bold;");
        Button trocar = new Button("Trocar Usuario");
        trocar.setStyle(EstiloVisual.BOTAO_SECUNDARIO);
        trocar.setOnAction(e -> trocarUsuario());
        toolbar.getChildren().addAll(identificacaoTela, espaco, avatar, operador, trocar);
        return toolbar;
    }

    private VBox criarBarraLateral() {
        VBox lateral = new VBox(6);
        lateral.setPadding(new Insets(18, 12, 14, 12));
        lateral.setPrefWidth(220);
        lateral.setMinWidth(220);
        lateral.setMaxWidth(220);
        lateral.setStyle(EstiloVisual.SIDEBAR);

        Label logo = new Label("Alphafield");
        logo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        Label descricao = new Label("Controle de Estoque");
        descricao.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");
        Label saudacao = new Label("Bom dia, " + controller.getUsuarioLogado().getNome() + "!");
        saudacao.setWrapText(true);
        saudacao.setPadding(new Insets(18, 0, 8, 0));
        saudacao.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #E2E8F0;");

        botaoPainel = criarBotaoMenu("Painel", new Runnable() {
            @Override
            public void run() {
                mostrarPainel();
            }
        });
        botaoEstoque = criarBotaoMenu("Estoque", new Runnable() {
            @Override
            public void run() {
                mostrarEstoque("ENTRADA", false);
            }
        });
        botaoProdutos = criarBotaoMenu("Produtos", new Runnable() {
            @Override
            public void run() {
                mostrarProdutos(null, FiltroProduto.TODOS);
            }
        });
        botaoCategoriasFornecedores = criarBotaoMenu("Categorias & Fornecedores", new Runnable() {
            @Override
            public void run() {
                mostrarCategoriasFornecedores();
            }
        });
        botaoUsuarios = criarBotaoMenu("Usuarios", new Runnable() {
            @Override
            public void run() {
                mostrarUsuarios();
            }
        });

        Label acoesRapidas = new Label("ACOES RAPIDAS");
        acoesRapidas.setPadding(new Insets(18, 4, 5, 4));
        acoesRapidas.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #94A3B8;");
        Button novoProduto = criarBotaoRapido("Novo Produto", new Runnable() {
            @Override
            public void run() {
                mostrarProdutos("NOVO", FiltroProduto.TODOS);
            }
        });
        Button buscarProduto = criarBotaoRapido("Buscar Produto", new Runnable() {
            @Override
            public void run() {
                mostrarProdutos("BUSCA", FiltroProduto.TODOS);
            }
        });
        Button entrada = criarBotaoRapido("Entrada de Estoque", new Runnable() {
            @Override
            public void run() {
                mostrarEstoque("ENTRADA", true);
            }
        });
        Button saida = criarBotaoRapido("Saida de Estoque", new Runnable() {
            @Override
            public void run() {
                mostrarEstoque("SAIDA", true);
            }
        });
        Button removerProduto = criarBotaoRapido("Remover Produto", new Runnable() {
            @Override
            public void run() {
                mostrarProdutos("REMOVER", FiltroProduto.TODOS);
            }
        });

        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);
        Label rodapeLateral = new Label("SQLite local\nDados salvos neste computador");
        rodapeLateral.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");
        lateral.getChildren().addAll(logo, descricao, saudacao, botaoPainel, botaoEstoque,
                botaoProdutos, botaoCategoriasFornecedores, botaoUsuarios, acoesRapidas,
                novoProduto, buscarProduto, entrada, saida, removerProduto, espaco, rodapeLateral);
        return lateral;
    }

    private Button criarBotaoMenu(String texto, final Runnable acao) {
        Button botao = new Button(texto);
        botao.setMaxWidth(Double.MAX_VALUE);
        botao.setOnAction(e -> acao.run());
        return botao;
    }

    private Button criarBotaoRapido(String texto, final Runnable acao) {
        Button botao = new Button(texto);
        botao.setMaxWidth(Double.MAX_VALUE);
        botao.setAlignment(Pos.CENTER_LEFT);
        botao.setStyle("-fx-background-color: #22304A; -fx-text-fill: #E2E8F0;"
                + " -fx-background-radius: 4; -fx-padding: 8 10 8 10;");
        botao.setOnAction(e -> acao.run());
        return botao;
    }

    private HBox criarBarraStatus() {
        HBox barra = new HBox(18);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(5, 14, 5, 14));
        barra.setMinHeight(28);
        barra.setPrefHeight(28);
        barra.setStyle("-fx-background-color: #E2E8F0; -fx-border-color: #CBD5E1 transparent transparent transparent;");
        statusBanco = new Label();
        statusProdutos = new Label();
        statusAlertas = new Label();
        Label data = new Label("Data: " + LocalDate.now().format(FORMATADOR_DATA));
        data.setStyle(EstiloVisual.SUBTITULO);
        statusBanco.setStyle(EstiloVisual.SUBTITULO);
        statusProdutos.setStyle(EstiloVisual.SUBTITULO);
        statusAlertas.setStyle(EstiloVisual.SUBTITULO);
        barra.getChildren().addAll(statusBanco, statusProdutos, statusAlertas, data);
        atualizarBarraStatus();
        return barra;
    }

    private void atualizarBarraStatus() {
        if (statusBanco == null) {
            return;
        }
        try {
            ArrayList<Produto> produtos = controller.listarProdutos();
            ArrayList<Produto> alertas = listarAlertas(produtos);
            statusBanco.setText("SQLite: " + Database.getNomeBanco() + " conectado");
            statusProdutos.setText("Produtos: " + produtos.size());
            statusAlertas.setText("Alertas ativos: " + alertas.size());
        } catch (Exception e) {
            statusBanco.setText("SQLite: conexao indisponivel");
            statusProdutos.setText("Produtos: -");
            statusAlertas.setText("Alertas ativos: -");
        }
    }

    private void trocarUsuario() {
        if (identificarUsuario()) {
            montarInterfacePrincipal();
        }
    }

    private void trocarConteudo(Region pagina, Secao secao) {
        ScrollPane rolagem = new ScrollPane(pagina);
        rolagem.setFitToWidth(true);
        rolagem.setStyle("-fx-background: #F1F5F9; -fx-background-color: #F1F5F9;");
        conteudo.setCenter(rolagem);
        secaoAtiva = secao;
        atualizarMenuAtivo();
        atualizarTituloToolbar(secao);
        atualizarBarraStatus();
    }

    private void atualizarMenuAtivo() {
        aplicarEstiloMenu(botaoPainel, Secao.PAINEL);
        aplicarEstiloMenu(botaoEstoque, Secao.ESTOQUE);
        aplicarEstiloMenu(botaoProdutos, Secao.PRODUTOS);
        aplicarEstiloMenu(botaoCategoriasFornecedores, Secao.CATEGORIAS_FORNECEDORES);
        aplicarEstiloMenu(botaoUsuarios, Secao.USUARIOS);
    }

    private void aplicarEstiloMenu(Button botao, Secao secao) {
        if (botao != null) {
            botao.setStyle(secao == secaoAtiva ? EstiloVisual.MENU_ATIVO : EstiloVisual.MENU_INATIVO);
        }
    }

    private void atualizarTituloToolbar(Secao secao) {
        if (secao == Secao.PAINEL) {
            tituloToolbar.setText("Painel");
            breadcrumbToolbar.setText("Painel / Visao Geral");
        } else if (secao == Secao.ESTOQUE) {
            tituloToolbar.setText("Estoque");
            breadcrumbToolbar.setText("Operacoes / Estoque");
        } else if (secao == Secao.PRODUTOS) {
            tituloToolbar.setText("Produtos");
            breadcrumbToolbar.setText("Catalogo / Produtos");
        } else if (secao == Secao.CATEGORIAS_FORNECEDORES) {
            tituloToolbar.setText("Categorias & Fornecedores");
            breadcrumbToolbar.setText("Cadastros / Categorias e Fornecedores");
        } else {
            tituloToolbar.setText("Usuarios");
            breadcrumbToolbar.setText("Administracao / Usuarios");
        }
    }

    private void mostrarPainel() {
        try {
            ArrayList<Produto> produtos = controller.listarProdutos();
            ArrayList<Produto> alertas = listarAlertas(produtos);
            ArrayList<Movimentacao> movimentacoes = controller.listarMovimentacoes();
            VBox pagina = paginaBase();
            GridPane grade = new GridPane();
            grade.setHgap(14);
            grade.setVgap(14);
            ColumnConstraints colunaEsquerda = new ColumnConstraints();
            colunaEsquerda.setPercentWidth(50);
            ColumnConstraints colunaDireita = new ColumnConstraints();
            colunaDireita.setPercentWidth(50);
            grade.getColumnConstraints().addAll(colunaEsquerda, colunaDireita);

            grade.add(criarResumo(produtos), 0, 0);
            grade.add(criarBannerOperacional(), 1, 0);
            grade.add(criarCardMovimentacoes(movimentacoes), 0, 1);
            grade.add(criarIndicadoresPainel(produtos, alertas), 1, 1);
            grade.add(criarListaProdutos("Maiores estoques", ordenarPorQuantidade(produtos, true), false), 0, 2);
            grade.add(criarListaProdutos("Estoque por categoria", produtos, true), 1, 2);
            grade.add(criarListaProdutos("Menores estoques", ordenarPorQuantidade(produtos, false), false), 0, 3);
            grade.add(criarListaProdutos("Produtos mais valiosos", ordenarPorValor(produtos), false), 1, 3);
            pagina.getChildren().add(grade);
            trocarConteudo(pagina, Secao.PAINEL);
        } catch (Exception e) {
            mostrarErro("Erro ao carregar o painel", e);
        }
    }

    private VBox criarResumo(ArrayList<Produto> produtos) throws SQLException {
        VBox card = criarCard();
        Label titulo = tituloCard("Resumo do estoque");
        Label valor = new Label("Valor total\n" + moeda.format(controller.getValorTotalEstoqueDecimal()));
        valor.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        HBox numeros = new HBox(12);
        numeros.getChildren().addAll(criarMiniIndicador("PRODUTOS", String.valueOf(produtos.size())),
                criarMiniIndicador("UNIDADES", String.valueOf(controller.getUnidadesEstoqueLong())));

        int normal = 0;
        int quase = 0;
        int alerta = 0;
        for (Produto produto : produtos) {
            if ("Em Estoque".equals(produto.getStatusEstoque())) {
                normal++;
            } else if ("Quase em Falta".equals(produto.getStatusEstoque())) {
                quase++;
            } else {
                alerta++;
            }
        }
        ObservableList<PieChart.Data> dados = FXCollections.observableArrayList();
        dados.add(new PieChart.Data("Normal", normal));
        dados.add(new PieChart.Data("Quase em falta", quase));
        dados.add(new PieChart.Data("Em falta / vencido", alerta));
        PieChart grafico = new PieChart(dados);
        grafico.setLegendVisible(true);
        grafico.setLabelsVisible(false);
        grafico.setPrefHeight(175);
        card.getChildren().addAll(titulo, valor, numeros, grafico);
        return card;
    }

    private VBox criarBannerOperacional() {
        VBox card = criarCard();
        card.setStyle(EstiloVisual.CARD + " -fx-border-color: #BFDBFE;");
        Label titulo = new Label("Controle do estoque");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1E3A8A;");
        Label texto = new Label("Registre entradas e saidas para manter o saldo e o historico atualizados.");
        texto.setWrapText(true);
        texto.setStyle(EstiloVisual.SUBTITULO);
        Button abrirEstoque = new Button("Abrir operacoes de estoque");
        abrirEstoque.setStyle(EstiloVisual.BOTAO_PRIMARIO);
        abrirEstoque.setOnAction(e -> mostrarEstoque("ENTRADA", false));
        card.getChildren().addAll(titulo, texto, abrirEstoque);
        return card;
    }

    private HBox criarIndicadoresPainel(ArrayList<Produto> produtos, ArrayList<Produto> alertas) {
        int emFalta = 0;
        for (Produto produto : produtos) {
            if (produto.getQuantidade() <= produto.getEstoqueMinimo()) {
                emFalta++;
            }
        }
        HBox linha = new HBox(12);
        VBox falta = criarIndicador("Em falta", String.valueOf(emFalta),
                "No minimo cadastrado ou abaixo", "Ver em falta", new Runnable() {
                    @Override
                    public void run() {
                        mostrarProdutos(null, FiltroProduto.EM_FALTA);
                    }
                });
        VBox alertasCard = criarIndicador("Alertas", String.valueOf(alertas.size()),
                "Em falta ou vencidos", "Ver alertas", new Runnable() {
                    @Override
                    public void run() {
                        mostrarProdutos(null, FiltroProduto.ALERTAS);
                    }
                });
        HBox.setHgrow(falta, Priority.ALWAYS);
        HBox.setHgrow(alertasCard, Priority.ALWAYS);
        linha.getChildren().addAll(falta, alertasCard);
        return linha;
    }

    private VBox criarIndicador(String titulo, String numero, String descricao, String textoBotao,
            final Runnable acao) {
        VBox card = criarCard();
        card.setMaxWidth(Double.MAX_VALUE);
        Label tituloLabel = new Label(titulo);
        tituloLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        Label numeroLabel = new Label(numero);
        numeroLabel.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        Label descricaoLabel = new Label(descricao);
        descricaoLabel.setWrapText(true);
        descricaoLabel.setStyle(EstiloVisual.SUBTITULO);
        Button botao = new Button(textoBotao);
        botao.setStyle(EstiloVisual.BOTAO_SECUNDARIO);
        botao.setOnAction(e -> acao.run());
        card.getChildren().addAll(tituloLabel, numeroLabel, descricaoLabel, botao);
        return card;
    }

    private VBox criarCardMovimentacoes(final ArrayList<Movimentacao> movimentacoes) {
        VBox card = criarCard();
        Label titulo = tituloCard("Movimentacoes");
        HBox filtros = new HBox(6);
        Button sete = new Button("7d");
        Button trinta = new Button("30d");
        Button noventa = new Button("90d");
        Button todos = new Button("Todos");
        Button[] botoes = {sete, trinta, noventa, todos};
        for (Button botao : botoes) {
            botao.setStyle(EstiloVisual.BOTAO_SECUNDARIO);
        }
        filtros.getChildren().addAll(sete, trinta, noventa, todos);
        Label total = new Label();
        total.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        TableView<Movimentacao> tabela = tabelaMovimentacoes(false);
        tabela.setPrefHeight(160);
        Label vazio = new Label();
        vazio.setStyle(EstiloVisual.SUBTITULO);
        vazio.setWrapText(true);

        sete.setOnAction(e -> atualizarFiltroMovimentacoes(movimentacoes, 7, tabela, total, vazio, botoes, sete));
        trinta.setOnAction(e -> atualizarFiltroMovimentacoes(movimentacoes, 30, tabela, total, vazio, botoes, trinta));
        noventa.setOnAction(e -> atualizarFiltroMovimentacoes(movimentacoes, 90, tabela, total, vazio, botoes, noventa));
        todos.setOnAction(e -> atualizarFiltroMovimentacoes(movimentacoes, 0, tabela, total, vazio, botoes, todos));
        Button inicial = switch (periodoPainel) {
            case 7 -> sete;
            case 90 -> noventa;
            case 0 -> todos;
            default -> trinta;
        };
        inicial.fire();
        card.getChildren().addAll(titulo, filtros, total, tabela, vazio);
        return card;
    }

    private void atualizarFiltroMovimentacoes(ArrayList<Movimentacao> movimentacoes, int dias,
            TableView<Movimentacao> tabela, Label total, Label vazio, Button[] botoes,
            Button botaoAtivo) {
        periodoPainel = dias;
        LocalDate hoje = LocalDate.now();
        LocalDate inicio = dias == 0 ? null : hoje.minusDays(dias - 1L);
        ArrayList<Movimentacao> filtradas = filtrarMovimentacoesPorPeriodo(movimentacoes, inicio, hoje);
        String periodo = inicio == null ? "Todo o histórico"
                : inicio.format(FORMATADOR_DATA) + " a " + hoje.format(FORMATADOR_DATA);
        tabela.setItems(FXCollections.observableArrayList(filtradas));
        total.setText(periodo + "  |  Movimentações exibidas: " + filtradas.size());
        if (filtradas.isEmpty()) {
            vazio.setText("Nenhuma movimentacao neste periodo.");
        } else {
            vazio.setText("");
        }
        for (Button botao : botoes) {
            botao.setStyle(botao == botaoAtivo ? EstiloVisual.BOTAO_PRIMARIO
                    : EstiloVisual.BOTAO_SECUNDARIO);
        }
    }

    private ArrayList<Movimentacao> filtrarMovimentacoesPorPeriodo(
            ArrayList<Movimentacao> movimentacoes, LocalDate limite, LocalDate hoje) {
        ArrayList<Movimentacao> filtradas = new ArrayList<Movimentacao>();
        for (Movimentacao movimentacao : movimentacoes) {
            if (limite == null) {
                filtradas.add(movimentacao);
            } else if (movimentacao.getDataHora() != null) {
                try {
                    LocalDate data = LocalDate.parse(movimentacao.getDataHora(), FORMATADOR_DATA);
                    if (!data.isBefore(limite) && !data.isAfter(hoje)) {
                        filtradas.add(movimentacao);
                    }
                } catch (DateTimeParseException e) {
                    // Um registro antigo com data invalida nao entra no filtro de periodo.
                }
            }
        }
        return filtradas;
    }

    private VBox criarListaProdutos(String titulo, ArrayList<Produto> produtos, boolean porCategoria) {
        VBox card = criarCard();
        card.setMinHeight(190);
        card.getChildren().add(tituloCard(titulo));
        if (produtos.isEmpty()) {
            Label vazio = new Label("Sem dados suficientes / Cadastre produtos para visualizar.");
            vazio.setWrapText(true);
            vazio.setStyle(EstiloVisual.SUBTITULO);
            card.getChildren().add(vazio);
            return card;
        }
        if (porCategoria) {
            ArrayList<String> categorias = new ArrayList<String>();
            for (Produto produto : produtos) {
                String nomeCategoria = produto.getCategoria().getNome();
                if (!categorias.contains(nomeCategoria)) {
                    categorias.add(nomeCategoria);
                }
            }
            for (String categoria : categorias) {
                BigDecimal valor = BigDecimal.ZERO;
                for (Produto produto : produtos) {
                    if (produto.getCategoria().getNome().equals(categoria)) {
                        valor = valor.add(produto.calcularValorTotalDecimal());
                    }
                }
                card.getChildren().add(linhaLista(categoria, moeda.format(valor)));
            }
        } else {
            int limite = Math.min(4, produtos.size());
            for (int i = 0; i < limite; i++) {
                Produto produto = produtos.get(i);
                String valor = titulo.contains("valiosos") ? moeda.format(produto.calcularValorTotalDecimal())
                        : produto.getQuantidade() + " un.";
                card.getChildren().add(linhaLista(produto.getNome(), valor));
            }
        }
        return card;
    }

    private HBox linhaLista(String esquerda, String direita) {
        HBox linha = new HBox();
        linha.setPadding(new Insets(5, 0, 5, 0));
        Label nome = new Label(esquerda);
        nome.setStyle("-fx-text-fill: #334155;");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Label valor = new Label(direita);
        valor.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");
        linha.getChildren().addAll(nome, espaco, valor);
        return linha;
    }

    private VBox criarMiniIndicador(String titulo, String valor) {
        VBox mini = new VBox(4);
        mini.setPadding(new Insets(10));
        mini.setMaxWidth(Double.MAX_VALUE);
        mini.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0;"
                + " -fx-border-radius: 5; -fx-background-radius: 5;");
        HBox.setHgrow(mini, Priority.ALWAYS);
        Label tituloLabel = new Label(titulo);
        tituloLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748B;");
        Label valorLabel = new Label(valor);
        valorLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        mini.getChildren().addAll(tituloLabel, valorLabel);
        return mini;
    }

    private void mostrarProdutos(final String foco, final FiltroProduto filtro) {
        try {
            VBox pagina = paginaBase();
            FormularioProduto formulario = criarFormularioProduto();
            pagina.getChildren().add(formulario.card);

            HBox busca = new HBox(8);
            TextField textoBusca = campo("Buscar por nome ou codigo");
            textoBusca.setPrefWidth(320);
            Button buscar = new Button("Buscar");
            buscar.setStyle(EstiloVisual.BOTAO_PRIMARIO);
            Button limpar = new Button(filtro != FiltroProduto.TODOS ? "Limpar filtro de alertas" : "Atualizar lista");
            limpar.setStyle(EstiloVisual.BOTAO_SECUNDARIO);
            TableView<Produto> tabela = tabelaProdutos(filtrarProdutos(controller.listarProdutos(), filtro));
            buscar.setOnAction(e -> buscarProdutosNaTabela(tabela, textoBusca.getText(), filtro));
            limpar.setOnAction(e -> {
                if (filtro != FiltroProduto.TODOS) {
                    mostrarProdutos(null, FiltroProduto.TODOS);
                } else {
                    buscarProdutosNaTabela(tabela, textoBusca.getText(), filtro);
                }
            });
            busca.getChildren().addAll(textoBusca, buscar, limpar);
            if ("REMOVER".equals(foco)) {
                pagina.getChildren().add(new Label("Localize o produto e use Excluir na coluna de acoes."));
            }
            textoBusca.setOnAction(e -> buscar.fire());
            pagina.getChildren().addAll(busca, tabela);
            trocarConteudo(pagina, Secao.PRODUTOS);

            if ("NOVO".equals(foco)) {
                solicitarFoco(formulario.codigo);
            } else if ("BUSCA".equals(foco) || "REMOVER".equals(foco)) {
                solicitarFoco(textoBusca);
            }
        } catch (Exception e) {
            mostrarErro("Erro ao carregar produtos", e);
        }
    }

    private ArrayList<Produto> filtrarProdutos(ArrayList<Produto> produtos, FiltroProduto filtro) {
        if (filtro == FiltroProduto.ALERTAS) return listarAlertas(produtos);
        if (filtro == FiltroProduto.TODOS) return produtos;
        ArrayList<Produto> emFalta = new ArrayList<>();
        for (Produto produto : produtos) {
            if (produto.getQuantidade() <= produto.getEstoqueMinimo()) emFalta.add(produto);
        }
        return emFalta;
    }

    private void buscarProdutosNaTabela(TableView<Produto> tabela, String texto,
            FiltroProduto filtro) {
        try {
            ArrayList<Produto> encontrados = controller.buscarProdutos(texto);
            encontrados = filtrarProdutos(encontrados, filtro);
            tabela.setItems(FXCollections.observableArrayList(encontrados));
        } catch (Exception e) {
            mostrarErro("Busca nao realizada", e);
        }
    }

    private FormularioProduto criarFormularioProduto() throws SQLException {
        FormularioProduto formulario = new FormularioProduto();
        formulario.card = criarCard();
        Label titulo = tituloCard("Cadastrar produto");
        formulario.codigo = campo("Codigo");
        TextField nome = campo("Nome");
        TextField quantidade = campo("Quantidade inicial");
        TextField preco = campo("Preco");
        TextField minimo = campo("Estoque minimo");
        TextField validade = campo("Validade dd/MM/yyyy");
        ComboBox<Categoria> categorias = new ComboBox<Categoria>(
                FXCollections.observableArrayList(controller.listarCategorias()));
        categorias.setPromptText("Categoria");
        categorias.setMaxWidth(Double.MAX_VALUE);
        categorias.setStyle(EstiloVisual.CAMPO);
        ComboBox<Fornecedor> fornecedores = new ComboBox<Fornecedor>(
                FXCollections.observableArrayList(controller.listarFornecedores()));
        fornecedores.setPromptText("Fornecedor");
        fornecedores.setMaxWidth(Double.MAX_VALUE);
        fornecedores.setStyle(EstiloVisual.CAMPO);

        GridPane grade = new GridPane();
        grade.setHgap(10);
        grade.setVgap(10);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints coluna = new ColumnConstraints();
            coluna.setPercentWidth(33.33);
            grade.getColumnConstraints().add(coluna);
        }
        grade.add(formulario.codigo, 0, 0);
        grade.add(nome, 1, 0);
        grade.add(categorias, 2, 0);
        grade.add(fornecedores, 0, 1);
        grade.add(quantidade, 1, 1);
        grade.add(preco, 2, 1);
        grade.add(minimo, 0, 2);
        grade.add(validade, 1, 2);

        Button salvar = new Button("Adicionar produto");
        salvar.setStyle(EstiloVisual.BOTAO_PRIMARIO);
        salvar.setOnAction(e -> {
            try {
                controller.cadastrarProduto(formulario.codigo.getText(), nome.getText(),
                        categorias.getValue(), fornecedores.getValue(), inteiro(quantidade.getText()),
                        Produto.interpretarPreco(preco.getText()), inteiro(minimo.getText()), validade.getText());
                mostrarProdutos("NOVO", FiltroProduto.TODOS);
            } catch (Exception ex) {
                mostrarErro("Produto nao cadastrado", ex);
            }
        });
        formulario.card.getChildren().addAll(titulo, grade, salvar);
        return formulario;
    }

    private TableView<Produto> tabelaProdutos(ArrayList<Produto> produtos) {
        TableView<Produto> tabela = new TableView<Produto>();
        tabela.setPrefHeight(340);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setItems(FXCollections.observableArrayList(produtos));
        tabela.getColumns().add(colunaProduto("CODIGO", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return produto.getCodigo();
            }
        }, 95));
        tabela.getColumns().add(colunaProduto("NOME", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return produto.getNome();
            }
        }, 150));
        tabela.getColumns().add(colunaProduto("CATEGORIA", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return produto.getCategoria() == null ? "" : produto.getCategoria().getNome();
            }
        }, 115));
        tabela.getColumns().add(colunaProduto("QTD", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return String.valueOf(produto.getQuantidade());
            }
        }, 55));
        TableColumn<Produto, Double> preco = new TableColumn<>("PRECO");
        preco.setPrefWidth(85);
        preco.setCellValueFactory(dado -> new SimpleObjectProperty<>(dado.getValue().getPreco()));
        preco.setCellFactory(coluna -> new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null ? null : moeda.format(BigDecimal.valueOf(valor)));
            }
        });
        tabela.getColumns().add(preco);
        tabela.getColumns().add(colunaProduto("MIN.", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return String.valueOf(produto.getEstoqueMinimo());
            }
        }, 55));
        tabela.getColumns().add(colunaProduto("VALIDADE", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return produto.getValidade();
            }
        }, 90));
        TableColumn<Produto, String> status = colunaStatus();
        status.setPrefWidth(105);
        TableColumn<Produto, Void> acoes = colunaAcoesProduto();
        acoes.setPrefWidth(130);
        tabela.getColumns().addAll(List.of(status, acoes));
        return tabela;
    }

    private TableColumn<Produto, String> colunaProduto(String titulo, final LeituraProduto leitura,
            double largura) {
        TableColumn<Produto, String> coluna = new TableColumn<Produto, String>(titulo);
        coluna.setPrefWidth(largura);
        coluna.setCellValueFactory(dado -> new SimpleStringProperty(leitura.ler(dado.getValue())));
        return coluna;
    }

    private TableColumn<Produto, String> colunaStatus() {
        TableColumn<Produto, String> coluna = new TableColumn<Produto, String>("STATUS");
        coluna.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().getStatusEstoque()));
        coluna.setCellFactory(new Callback<TableColumn<Produto, String>, TableCell<Produto, String>>() {
            @Override
            public TableCell<Produto, String> call(TableColumn<Produto, String> colunaInterna) {
                return new TableCell<Produto, String>() {
                    @Override
                    protected void updateItem(String item, boolean vazio) {
                        super.updateItem(item, vazio);
                        if (vazio || item == null) {
                            setGraphic(null);
                            return;
                        }
                        Label status = new Label(item);
                        status.setStyle(estiloStatus(item));
                        setGraphic(status);
                    }
                };
            }
        });
        return coluna;
    }

    private TableColumn<Produto, Void> colunaAcoesProduto() {
        TableColumn<Produto, Void> coluna = new TableColumn<Produto, Void>("ACOES");
        coluna.setCellFactory(new Callback<TableColumn<Produto, Void>, TableCell<Produto, Void>>() {
            @Override
            public TableCell<Produto, Void> call(TableColumn<Produto, Void> colunaInterna) {
                return new TableCell<Produto, Void>() {
                    private final Button editar = new Button("Editar");
                    private final Button excluir = new Button("Excluir");
                    private final HBox botoes = new HBox(5, editar, excluir);

                    {
                        editar.setStyle(EstiloVisual.BOTAO_SECUNDARIO);
                        excluir.setStyle(EstiloVisual.BOTAO_PERIGO);
                        editar.setOnAction(e -> editarProduto(getTableView().getItems().get(getIndex())));
                        excluir.setOnAction(e -> excluirProduto(getTableView().getItems().get(getIndex())));
                    }

                    @Override
                    protected void updateItem(Void item, boolean vazio) {
                        super.updateItem(item, vazio);
                        setGraphic(vazio ? null : botoes);
                    }
                };
            }
        });
        return coluna;
    }

    private void excluirProduto(Produto produto) {
        try {
            if (!confirmar("Excluir produto", produto.toString())) return;
            controller.excluirProduto(produto);
            mostrarProdutos(null, FiltroProduto.TODOS);
        } catch (Exception e) {
            mostrarErro("Produto nao removido", e);
        }
    }

    private void editarProduto(Produto produto) {
        try {
            Dialog<ButtonType> dialogo = new Dialog<ButtonType>();
            dialogo.setTitle("Editar produto");
            dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            GridPane grade = new GridPane();
            grade.setHgap(8);
            grade.setVgap(8);
            grade.setPadding(new Insets(12));
            TextField codigo = new TextField(produto.getCodigo());
            TextField nome = new TextField(produto.getNome());
            TextField quantidade = new TextField(String.valueOf(produto.getQuantidade()));
            TextField preco = new TextField(String.valueOf(produto.getPreco()).replace('.', ','));
            TextField minimo = new TextField(String.valueOf(produto.getEstoqueMinimo()));
            TextField validade = new TextField(produto.getValidade());
            ComboBox<Categoria> categoria = new ComboBox<Categoria>(
                    FXCollections.observableArrayList(controller.listarCategorias()));
            categoria.setValue(produto.getCategoria());
            ComboBox<Fornecedor> fornecedor = new ComboBox<Fornecedor>(
                    FXCollections.observableArrayList(controller.listarFornecedores()));
            fornecedor.setValue(produto.getFornecedor());
            grade.add(new Label("Codigo"), 0, 0);
            grade.add(codigo, 1, 0);
            grade.add(new Label("Nome"), 0, 1);
            grade.add(nome, 1, 1);
            grade.add(new Label("Categoria"), 0, 2);
            grade.add(categoria, 1, 2);
            grade.add(new Label("Fornecedor"), 0, 3);
            grade.add(fornecedor, 1, 3);
            grade.add(new Label("Quantidade"), 0, 4);
            grade.add(quantidade, 1, 4);
            grade.add(new Label("Preco"), 0, 5);
            grade.add(preco, 1, 5);
            grade.add(new Label("Minimo"), 0, 6);
            grade.add(minimo, 1, 6);
            grade.add(new Label("Validade"), 0, 7);
            grade.add(validade, 1, 7);
            dialogo.getDialogPane().setContent(grade);
            Optional<ButtonType> resposta = dialogo.showAndWait();
            if (resposta.isPresent() && resposta.get() == ButtonType.OK) {
                controller.atualizarProduto(produto, codigo.getText(), nome.getText(), categoria.getValue(),
                        fornecedor.getValue(), inteiro(quantidade.getText()), Produto.interpretarPreco(preco.getText()),
                        inteiro(minimo.getText()), validade.getText());
                mostrarProdutos(null, FiltroProduto.TODOS);
            }
        } catch (Exception e) {
            mostrarErro("Produto nao atualizado", e);
        }
    }

    private void mostrarEstoque(final String modoInicial, final boolean focarQuantidade) {
        try {
            VBox pagina = paginaBase();
            HBox indicadores = new HBox(12);
            VBox total = criarIndicador("Unidades em estoque",
                    controller.getUnidadesEstoqueLong() + " un.", "Soma atual das unidades", "Ver produtos",
                    new Runnable() {
                        @Override
                        public void run() {
                            mostrarProdutos(null, FiltroProduto.TODOS);
                        }
                    });
            VBox valor = criarIndicador("Valor do estoque", moeda.format(controller.getValorTotalEstoqueDecimal()),
                    "Valor de compra cadastrado", "Ver painel", new Runnable() {
                        @Override
                        public void run() {
                            mostrarPainel();
                        }
                    });
            VBox alertas = criarIndicador("Alertas ativos",
                    String.valueOf(listarAlertas(controller.listarProdutos()).size()),
                    "Em falta ou vencidos", "Ver alertas", new Runnable() {
                        @Override
                        public void run() {
                            mostrarProdutos(null, FiltroProduto.ALERTAS);
                        }
                    });
            HBox.setHgrow(total, Priority.ALWAYS);
            HBox.setHgrow(valor, Priority.ALWAYS);
            HBox.setHgrow(alertas, Priority.ALWAYS);
            indicadores.getChildren().addAll(total, valor, alertas);
            FormularioMovimentacao formulario = criarFormularioMovimentacao(modoInicial);
            pagina.getChildren().addAll(indicadores, formulario.card, criarTabelaAlertas(), criarTabelaMovimentacoes());
            trocarConteudo(pagina, Secao.ESTOQUE);
            if (focarQuantidade) {
                solicitarFoco(formulario.quantidade);
            }
        } catch (Exception e) {
            mostrarErro("Erro ao carregar estoque", e);
        }
    }

    private FormularioMovimentacao criarFormularioMovimentacao(String modoInicial)
            throws SQLException {
        FormularioMovimentacao formulario = new FormularioMovimentacao();
        formulario.card = criarCard();
        Label titulo = tituloCard("Registrar movimentacao");
        Label instrucao = new Label();
        instrucao.setStyle(EstiloVisual.SUBTITULO);
        Button entrada = new Button("Entrada");
        Button saida = new Button("Saida");
        HBox seletor = new HBox(6, entrada, saida);
        ComboBox<Produto> produtos = new ComboBox<Produto>(
                FXCollections.observableArrayList(controller.listarProdutos()));
        produtos.setPromptText("Produto");
        produtos.setMaxWidth(Double.MAX_VALUE);
        produtos.setStyle(EstiloVisual.CAMPO);
        formulario.quantidade = campo("Quantidade");
        TextField observacao = campo("Observacao");
        Button confirmar = new Button();
        String[] modo = {modoInicial};
        atualizarModoMovimentacao(modo[0], entrada, saida, confirmar, instrucao);
        entrada.setOnAction(e -> {
            modo[0] = "ENTRADA";
            atualizarModoMovimentacao(modo[0], entrada, saida, confirmar, instrucao);
        });
        saida.setOnAction(e -> {
            modo[0] = "SAIDA";
            atualizarModoMovimentacao(modo[0], entrada, saida, confirmar, instrucao);
        });
        confirmar.setOnAction(e -> movimentar(produtos.getValue(), formulario.quantidade.getText(),
                observacao.getText(), modo[0]));
        HBox linha = new HBox(10, produtos, formulario.quantidade, observacao, confirmar);
        HBox.setHgrow(produtos, Priority.ALWAYS);
        HBox.setHgrow(observacao, Priority.ALWAYS);
        formulario.card.getChildren().addAll(titulo, seletor, instrucao, linha);
        return formulario;
    }

    private void atualizarModoMovimentacao(String modo, Button entrada, Button saida, Button confirmar,
            Label instrucao) {
        boolean ehEntrada = "ENTRADA".equals(modo);
        entrada.setStyle(ehEntrada ? EstiloVisual.BOTAO_PRIMARIO : EstiloVisual.BOTAO_SECUNDARIO);
        saida.setStyle(ehEntrada ? EstiloVisual.BOTAO_SECUNDARIO : EstiloVisual.BOTAO_PERIGO);
        confirmar.setText(ehEntrada ? "Confirmar entrada" : "Confirmar saida");
        confirmar.setStyle(ehEntrada ? EstiloVisual.BOTAO_PRIMARIO : EstiloVisual.BOTAO_PERIGO);
        instrucao.setText(ehEntrada ? "Some unidades ao saldo do produto selecionado."
                : "Subtraia unidades do saldo do produto selecionado.");
    }

    private void movimentar(Produto produto, String textoQuantidade, String observacao, String modo) {
        try {
            if ("ENTRADA".equals(modo)) {
                controller.registrarEntrada(produto, inteiro(textoQuantidade), observacao);
            } else {
                controller.registrarSaida(produto, inteiro(textoQuantidade), observacao);
            }
            mostrarEstoque(modo, true);
        } catch (Exception e) {
            mostrarErro("Movimentacao nao registrada", e);
        }
    }

    private VBox criarTabelaAlertas() throws SQLException {
        VBox card = criarCard();
        card.getChildren().add(tituloCard("Alertas de estoque"));
        TableView<Produto> tabela = new TableView<Produto>();
        tabela.setPrefHeight(180);
        tabela.setItems(FXCollections.observableArrayList(listarAlertas(controller.listarProdutos())));
        tabela.getColumns().add(colunaProduto("CODIGO", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return produto.getCodigo();
            }
        }, 130));
        tabela.getColumns().add(colunaProduto("PRODUTO", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return produto.getNome();
            }
        }, 260));
        tabela.getColumns().add(colunaProduto("ATUAL", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return String.valueOf(produto.getQuantidade());
            }
        }, 100));
        tabela.getColumns().add(colunaProduto("MINIMO", new LeituraProduto() {
            @Override
            public String ler(Produto produto) {
                return String.valueOf(produto.getEstoqueMinimo());
            }
        }, 100));
        tabela.getColumns().add(colunaStatus());
        card.getChildren().add(tabela);
        return card;
    }

    private VBox criarTabelaMovimentacoes() throws SQLException {
        VBox card = criarCard();
        card.getChildren().add(tituloCard("Historico de movimentacoes"));
        TableView<Movimentacao> tabela = tabelaMovimentacoes(true);
        tabela.setPrefHeight(220);
        tabela.setItems(FXCollections.observableArrayList(controller.listarMovimentacoes()));
        Button estornar = new Button("Estornar movimentacao selecionada");
        estornar.setStyle(EstiloVisual.BOTAO_SECUNDARIO);
        estornar.setDisable(!controller.getUsuarioLogado().podeEstornarMovimentacao());
        estornar.setOnAction(e -> {
            Movimentacao movimentacao = tabela.getSelectionModel().getSelectedItem();
            if (movimentacao == null) {
                mostrarInformacao("Selecione uma movimentacao para estornar.");
                return;
            }
            try {
                if (!confirmar("Estornar movimentacao", movimentacao.getTipo() + " de " + movimentacao.getQuantidade() + " unidades")) return;
                controller.estornarMovimentacao(movimentacao);
                mostrarEstoque("ENTRADA", false);
            } catch (Exception ex) {
                mostrarErro("Estorno nao realizado", ex);
            }
        });
        card.getChildren().addAll(tabela, estornar);
        return card;
    }

    private TableView<Movimentacao> tabelaMovimentacoes(boolean incluirResponsavel) {
        TableView<Movimentacao> tabela = new TableView<Movimentacao>();
        TableColumn<Movimentacao, String> produto = new TableColumn<Movimentacao, String>("PRODUTO");
        produto.setPrefWidth(220);
        produto.setCellValueFactory(dado -> new SimpleStringProperty(
                dado.getValue().getProduto() == null ? "" : dado.getValue().getProduto().getNome()));
        TableColumn<Movimentacao, String> tipo = new TableColumn<Movimentacao, String>("TIPO");
        tipo.setPrefWidth(90);
        tipo.setCellValueFactory(new PropertyValueFactory<Movimentacao, String>("tipo"));
        TableColumn<Movimentacao, Integer> quantidade = new TableColumn<Movimentacao, Integer>("QTD");
        quantidade.setPrefWidth(70);
        quantidade.setCellValueFactory(new PropertyValueFactory<Movimentacao, Integer>("quantidade"));
        TableColumn<Movimentacao, String> data = new TableColumn<Movimentacao, String>("DATA");
        data.setPrefWidth(100);
        data.setCellValueFactory(new PropertyValueFactory<Movimentacao, String>("dataHora"));
        tabela.getColumns().addAll(List.of(produto, tipo, quantidade, data));
        if (incluirResponsavel) {
            TableColumn<Movimentacao, String> responsavel =
                    new TableColumn<Movimentacao, String>("RESPONSAVEL");
            responsavel.setPrefWidth(170);
            responsavel.setCellValueFactory(dado -> new SimpleStringProperty(
                    dado.getValue().getUsuarioResponsavel() == null ? ""
                            : dado.getValue().getUsuarioResponsavel().getNome()));
            tabela.getColumns().add(responsavel);
        }
        return tabela;
    }

    private void mostrarCategoriasFornecedores() {
        try {
            VBox pagina = paginaBase();
            HBox secoes = new HBox(14, criarSecaoCategorias(), criarSecaoFornecedores());
            HBox.setHgrow(secoes.getChildren().get(0), Priority.ALWAYS);
            HBox.setHgrow(secoes.getChildren().get(1), Priority.ALWAYS);
            pagina.getChildren().add(secoes);
            trocarConteudo(pagina, Secao.CATEGORIAS_FORNECEDORES);
        } catch (Exception e) {
            mostrarErro("Erro ao carregar cadastros", e);
        }
    }

    private VBox criarSecaoCategorias() throws SQLException {
        VBox card = criarCard();
        card.setMaxWidth(Double.MAX_VALUE);
        Label titulo = tituloCard("Categorias");
        TextField nome = campo("Nome da categoria");
        TextField descricao = campo("Descricao");
        Button salvar = new Button("Adicionar categoria");
        salvar.setStyle(EstiloVisual.BOTAO_PRIMARIO);
        TableView<Categoria> tabela = new TableView<Categoria>();
        tabela.setPrefHeight(230);
        tabela.setItems(FXCollections.observableArrayList(controller.listarCategorias()));
        TableColumn<Categoria, Integer> id = new TableColumn<Categoria, Integer>("ID");
        id.setPrefWidth(55);
        id.setCellValueFactory(new PropertyValueFactory<Categoria, Integer>("id"));
        TableColumn<Categoria, String> nomeColuna = new TableColumn<Categoria, String>("NOME");
        nomeColuna.setPrefWidth(145);
        nomeColuna.setCellValueFactory(new PropertyValueFactory<Categoria, String>("nome"));
        TableColumn<Categoria, String> descricaoColuna = new TableColumn<Categoria, String>("DESCRICAO");
        descricaoColuna.setPrefWidth(180);
        descricaoColuna.setCellValueFactory(new PropertyValueFactory<Categoria, String>("descricao"));
        tabela.getColumns().addAll(List.of(id, nomeColuna, descricaoColuna));
        salvar.setOnAction(e -> {
            try {
                controller.cadastrarCategoria(nome.getText(), descricao.getText());
                mostrarCategoriasFornecedores();
            } catch (Exception ex) {
                mostrarErro("Categoria nao cadastrada", ex);
            }
        });
        Button editar = new Button("Editar selecionada");
        editar.setStyle(EstiloVisual.BOTAO_SECUNDARIO);
        editar.setOnAction(e -> editarCategoria(tabela.getSelectionModel().getSelectedItem()));
        Button excluir = new Button("Excluir selecionada");
        excluir.setStyle(EstiloVisual.BOTAO_PERIGO);
        excluir.setOnAction(e -> excluirCategoria(tabela.getSelectionModel().getSelectedItem()));
        HBox acoes = new HBox(8, editar, excluir);
        card.getChildren().addAll(titulo, nome, descricao, salvar, tabela, acoes);
        return card;
    }

    private VBox criarSecaoFornecedores() throws SQLException {
        VBox card = criarCard();
        card.setMaxWidth(Double.MAX_VALUE);
        Label titulo = tituloCard("Fornecedores");
        TextField empresa = campo("Empresa");
        TextField cnpj = campo("CNPJ");
        TextField telefone = campo("Telefone");
        Button salvar = new Button("Adicionar fornecedor");
        salvar.setStyle(EstiloVisual.BOTAO_PRIMARIO);
        TableView<Fornecedor> tabela = new TableView<Fornecedor>();
        tabela.setPrefHeight(230);
        tabela.setItems(FXCollections.observableArrayList(controller.listarFornecedores()));
        TableColumn<Fornecedor, String> empresaColuna = new TableColumn<Fornecedor, String>("EMPRESA");
        empresaColuna.setPrefWidth(145);
        empresaColuna.setCellValueFactory(new PropertyValueFactory<Fornecedor, String>("empresa"));
        TableColumn<Fornecedor, String> cnpjColuna = new TableColumn<Fornecedor, String>("CNPJ");
        cnpjColuna.setPrefWidth(140);
        cnpjColuna.setCellValueFactory(new PropertyValueFactory<Fornecedor, String>("cnpj"));
        TableColumn<Fornecedor, String> telefoneColuna = new TableColumn<Fornecedor, String>("TELEFONE");
        telefoneColuna.setPrefWidth(115);
        telefoneColuna.setCellValueFactory(new PropertyValueFactory<Fornecedor, String>("telefone"));
        tabela.getColumns().addAll(List.of(empresaColuna, cnpjColuna, telefoneColuna));
        salvar.setOnAction(e -> {
            try {
                controller.cadastrarFornecedor(empresa.getText(), cnpj.getText(), telefone.getText());
                mostrarCategoriasFornecedores();
            } catch (Exception ex) {
                mostrarErro("Fornecedor nao cadastrado", ex);
            }
        });
        Button editar = new Button("Editar selecionado");
        editar.setStyle(EstiloVisual.BOTAO_SECUNDARIO);
        editar.setOnAction(e -> editarFornecedor(tabela.getSelectionModel().getSelectedItem()));
        Button excluir = new Button("Excluir selecionado");
        excluir.setStyle(EstiloVisual.BOTAO_PERIGO);
        excluir.setOnAction(e -> excluirFornecedor(tabela.getSelectionModel().getSelectedItem()));
        HBox acoes = new HBox(8, editar, excluir);
        card.getChildren().addAll(titulo, empresa, cnpj, telefone, salvar, tabela, acoes);
        return card;
    }

    private void editarCategoria(Categoria categoria) {
        if (categoria == null) {
            mostrarInformacao("Selecione uma categoria.");
            return;
        }
        Dialog<ButtonType> dialogo = new Dialog<ButtonType>();
        dialogo.setTitle("Editar categoria");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField nome = new TextField(categoria.getNome());
        TextField descricao = new TextField(categoria.getDescricao());
        VBox campos = new VBox(8, new Label("Nome"), nome, new Label("Descricao"), descricao);
        dialogo.getDialogPane().setContent(campos);
        Optional<ButtonType> resposta = dialogo.showAndWait();
        if (resposta.isPresent() && resposta.get() == ButtonType.OK) {
            try {
                controller.atualizarCategoria(categoria, nome.getText(), descricao.getText());
                mostrarCategoriasFornecedores();
            } catch (Exception e) {
                mostrarErro("Categoria nao atualizada", e);
            }
        }
    }

    private void excluirCategoria(Categoria categoria) {
        if (categoria == null) {
            mostrarInformacao("Selecione uma categoria.");
            return;
        }
        try {
            if (!confirmar("Excluir categoria", categoria.toString())) return;
            controller.excluirCategoria(categoria);
            mostrarCategoriasFornecedores();
        } catch (Exception e) {
            mostrarErro("Categoria nao removida", e);
        }
    }

    private void editarFornecedor(Fornecedor fornecedor) {
        if (fornecedor == null) {
            mostrarInformacao("Selecione um fornecedor.");
            return;
        }
        Dialog<ButtonType> dialogo = new Dialog<ButtonType>();
        dialogo.setTitle("Editar fornecedor");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField empresa = new TextField(fornecedor.getEmpresa());
        TextField cnpj = new TextField(fornecedor.getCnpj());
        TextField telefone = new TextField(fornecedor.getTelefone());
        VBox campos = new VBox(8, new Label("Empresa"), empresa, new Label("CNPJ"), cnpj,
                new Label("Telefone"), telefone);
        dialogo.getDialogPane().setContent(campos);
        Optional<ButtonType> resposta = dialogo.showAndWait();
        if (resposta.isPresent() && resposta.get() == ButtonType.OK) {
            try {
                controller.atualizarFornecedor(fornecedor, empresa.getText(), cnpj.getText(),
                        telefone.getText());
                mostrarCategoriasFornecedores();
            } catch (Exception e) {
                mostrarErro("Fornecedor nao atualizado", e);
            }
        }
    }

    private void excluirFornecedor(Fornecedor fornecedor) {
        if (fornecedor == null) {
            mostrarInformacao("Selecione um fornecedor.");
            return;
        }
        try {
            if (!confirmar("Excluir fornecedor", fornecedor.toString())) return;
            controller.excluirFornecedor(fornecedor);
            mostrarCategoriasFornecedores();
        } catch (Exception e) {
            mostrarErro("Fornecedor nao removido", e);
        }
    }

    private void mostrarUsuarios() {
        try {
            VBox pagina = paginaBase();
            VBox card = criarCard();
            card.getChildren().add(tituloCard("Usuarios do sistema"));
            if (controller.getUsuarioLogado().podeGerenciarUsuarios()) {
                card.getChildren().add(formularioUsuario());
            } else {
                Label aviso = new Label("Somente gerente pode cadastrar, editar e excluir usuarios.");
                aviso.setStyle(EstiloVisual.SUBTITULO);
                card.getChildren().add(aviso);
            }
            TableView<Usuario> tabela = new TableView<Usuario>();
            tabela.setPrefHeight(280);
            tabela.setItems(FXCollections.observableArrayList(controller.listarUsuarios()));
            TableColumn<Usuario, String> nome = new TableColumn<Usuario, String>("NOME");
            nome.setPrefWidth(240);
            nome.setCellValueFactory(new PropertyValueFactory<Usuario, String>("nome"));
            TableColumn<Usuario, String> login = new TableColumn<Usuario, String>("LOGIN");
            login.setPrefWidth(210);
            login.setCellValueFactory(new PropertyValueFactory<Usuario, String>("login"));
            TableColumn<Usuario, String> perfil = new TableColumn<Usuario, String>("PERFIL");
            perfil.setPrefWidth(120);
            perfil.setCellValueFactory(new PropertyValueFactory<Usuario, String>("perfil"));
            tabela.getColumns().addAll(List.of(nome, login, perfil));
            Button editar = new Button("Editar selecionado");
            editar.setStyle(EstiloVisual.BOTAO_SECUNDARIO);
            editar.setDisable(!controller.getUsuarioLogado().podeGerenciarUsuarios());
            editar.setOnAction(e -> editarUsuario(tabela.getSelectionModel().getSelectedItem()));
            Button excluir = new Button("Excluir selecionado");
            excluir.setStyle(EstiloVisual.BOTAO_PERIGO);
            excluir.setDisable(!controller.getUsuarioLogado().podeGerenciarUsuarios());
            excluir.setOnAction(e -> excluirUsuario(tabela.getSelectionModel().getSelectedItem()));
            card.getChildren().addAll(tabela, new HBox(8, editar, excluir));
            pagina.getChildren().add(card);
            trocarConteudo(pagina, Secao.USUARIOS);
        } catch (Exception e) {
            mostrarErro("Erro ao carregar usuarios", e);
        }
    }

    private GridPane formularioUsuario() {
        GridPane grade = new GridPane();
        grade.setHgap(8);
        grade.setVgap(8);
        TextField nome = campo("Nome");
        TextField login = campo("Login");
        PasswordField senha = new PasswordField();
        senha.setPromptText("Senha");
        senha.setStyle(EstiloVisual.CAMPO);
        ComboBox<String> perfil = new ComboBox<String>();
        perfil.getItems().addAll("OPERADOR", "GERENTE");
        perfil.getSelectionModel().selectFirst();
        perfil.setStyle(EstiloVisual.CAMPO);
        Button salvar = new Button("Cadastrar usuario");
        salvar.setStyle(EstiloVisual.BOTAO_PRIMARIO);
        salvar.setOnAction(e -> {
            try {
                controller.cadastrarUsuario(nome.getText(), login.getText(), senha.getText(), perfil.getValue());
                mostrarUsuarios();
            } catch (Exception ex) {
                mostrarErro("Usuario nao cadastrado", ex);
            }
        });
        grade.add(nome, 0, 0);
        grade.add(login, 1, 0);
        grade.add(senha, 2, 0);
        grade.add(perfil, 3, 0);
        grade.add(salvar, 4, 0);
        return grade;
    }

    private void editarUsuario(Usuario usuario) {
        if (usuario == null) {
            mostrarInformacao("Selecione um usuario.");
            return;
        }
        Dialog<ButtonType> dialogo = new Dialog<ButtonType>();
        dialogo.setTitle("Editar usuario");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField nome = new TextField(usuario.getNome());
        TextField login = new TextField(usuario.getLogin());
        PasswordField senha = new PasswordField();
        senha.setPromptText("Nova senha (vazio mantem)");
        ComboBox<String> perfil = new ComboBox<String>();
        perfil.getItems().addAll("OPERADOR", "GERENTE");
        perfil.setValue(usuario.getPerfil());
        VBox campos = new VBox(8, new Label("Nome"), nome, new Label("Login"), login,
                new Label("Senha"), senha, new Label("Perfil"), perfil);
        dialogo.getDialogPane().setContent(campos);
        Optional<ButtonType> resposta = dialogo.showAndWait();
        if (resposta.isPresent() && resposta.get() == ButtonType.OK) {
            try {
                controller.atualizarUsuario(usuario, nome.getText(), login.getText(), senha.getText(),
                        perfil.getValue());
                if (usuario.getId() == controller.getUsuarioLogado().getId()) {
                    montarInterfacePrincipal();
                } else {
                    mostrarUsuarios();
                }
            } catch (Exception e) {
                mostrarErro("Usuario nao atualizado", e);
            }
        }
    }

    private void excluirUsuario(Usuario usuario) {
        if (usuario == null) {
            mostrarInformacao("Selecione um usuario.");
            return;
        }
        try {
            if (!confirmar("Excluir usuario", usuario.toString())) return;
            controller.excluirUsuario(usuario);
            mostrarUsuarios();
        } catch (Exception e) {
            mostrarErro("Usuario nao removido", e);
        }
    }

    private VBox paginaBase() {
        VBox pagina = new VBox(14);
        pagina.setPadding(new Insets(18));
        pagina.setStyle(EstiloVisual.FUNDO);
        return pagina;
    }

    private VBox criarCard() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(16));
        card.setStyle(EstiloVisual.CARD);
        return card;
    }

    private Label tituloCard(String texto) {
        Label titulo = new Label(texto);
        titulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        return titulo;
    }

    private TextField campo(String texto) {
        TextField campo = new TextField();
        campo.setPromptText(texto);
        campo.setAccessibleHelp(texto);
        campo.setStyle(EstiloVisual.CAMPO);
        return campo;
    }

    private void solicitarFoco(final TextField campo) {
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                campo.requestFocus();
            }
        });
    }

    private ArrayList<Produto> listarAlertas(ArrayList<Produto> produtos) {
        ArrayList<Produto> alertas = new ArrayList<Produto>();
        for (Produto produto : produtos) {
            if ("Em Falta".equals(produto.getStatusEstoque())
                    || "Vencido".equals(produto.getStatusEstoque())) {
                alertas.add(produto);
            }
        }
        return alertas;
    }

    private String estiloStatus(String status) {
        if ("Em Falta".equals(status)) {
            return EstiloVisual.BADGE_LARANJA;
        }
        if ("Vencido".equals(status)) {
            return EstiloVisual.BADGE_VERMELHO;
        }
        if ("Quase em Falta".equals(status)) {
            return EstiloVisual.BADGE_AMARELO;
        }
        if ("Em Estoque".equals(status)) {
            return EstiloVisual.BADGE_VERDE;
        }
        return EstiloVisual.BADGE_CINZA;
    }

    private int inteiro(String texto) {
        return Integer.parseInt(texto.trim());
    }

    private ArrayList<Produto> ordenarPorQuantidade(ArrayList<Produto> produtos,
            boolean maiorPrimeiro) {
        ArrayList<Produto> copia = new ArrayList<Produto>(produtos);
        for (int i = 0; i < copia.size(); i++) {
            for (int j = i + 1; j < copia.size(); j++) {
                boolean trocar = maiorPrimeiro
                        && copia.get(j).getQuantidade() > copia.get(i).getQuantidade();
                boolean trocarOrdemInversa = !maiorPrimeiro
                        && copia.get(j).getQuantidade() < copia.get(i).getQuantidade();
                if (trocar || trocarOrdemInversa) {
                    Produto produto = copia.get(i);
                    copia.set(i, copia.get(j));
                    copia.set(j, produto);
                }
            }
        }
        return copia;
    }

    private ArrayList<Produto> ordenarPorValor(ArrayList<Produto> produtos) {
        ArrayList<Produto> copia = new ArrayList<Produto>(produtos);
        for (int i = 0; i < copia.size(); i++) {
            for (int j = i + 1; j < copia.size(); j++) {
                if (copia.get(j).calcularValorTotalDecimal().compareTo(copia.get(i).calcularValorTotalDecimal()) > 0) {
                    Produto produto = copia.get(i);
                    copia.set(i, copia.get(j));
                    copia.set(j, produto);
                }
            }
        }
        return copia;
    }

    private void mostrarErro(String titulo, Exception erro) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.initOwner(palco);
        alerta.setTitle("Alphafield");
        alerta.setHeaderText(titulo);
        alerta.setContentText(erro.getMessage() == null ? erro.toString() : erro.getMessage());
        alerta.showAndWait();
    }

    private boolean confirmar(String acao, String item) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, item, ButtonType.CANCEL, ButtonType.OK);
        alerta.initOwner(palco);
        alerta.setHeaderText(acao + "?");
        return alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    @Override
    public void stop() throws SQLException {
        Database.fecharConexao();
    }

    private void mostrarInformacao(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Alphafield");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private interface LeituraProduto {
        String ler(Produto produto);
    }

    private class FormularioProduto {
        private VBox card;
        private TextField codigo;
    }

    private class FormularioMovimentacao {
        private VBox card;
        private TextField quantidade;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
