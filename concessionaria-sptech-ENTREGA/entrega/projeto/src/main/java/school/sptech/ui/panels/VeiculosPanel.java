package school.sptech.ui.panels;

import school.sptech.Veiculo;
import school.sptech.service.ConcessionariaService;
import school.sptech.service.Formatador;
import school.sptech.ui.Theme;
import school.sptech.ui.components.*;

import javax.swing.*;
import java.awt.*;

public class VeiculosPanel extends BasePanel {

    private final HintTextField placa = new HintTextField("ABC1D23");
    private final HintTextField marca = new HintTextField("Ex.: Toyota");
    private final HintTextField modelo = new HintTextField("Ex.: Corolla XEi");
    private final HintTextField preco = new HintTextField("Ex.: 85000,00");
    private final HintTextField anos = new HintTextField("Ex.: 3");
    private final HintTextField km = new HintTextField("Ex.: 42000");
    private final JLabel valorFinal = Theme.label("—", Font.BOLD, 20f, Theme.ACCENT);

    private final ListTableModel<Veiculo> modeloTabela = new ListTableModel<Veiculo>()
            .coluna("Placa", Veiculo::getPlaca)
            .coluna("Marca", Veiculo::getMarca)
            .coluna("Modelo", Veiculo::getModelo)
            .coluna("Preço base", v -> Formatador.moeda(v.getPrecoBase()))
            .coluna("Anos de uso", Veiculo::getAnosUso)
            .coluna("Km rodados", v -> Formatador.inteiro(v.getKmRodados()))
            .coluna("Valor final", v -> Formatador.moeda(v.calcularValorFinal()))
            .coluna("Situação", v -> service.veiculoFinanciado(v) ? "Financiado" : "Disponível");
    private final ModernTable tabela = new ModernTable(modeloTabela);
    private final TableCard cardTabela;

    public VeiculosPanel(ConcessionariaService service) {
        super(service, "Veículos", "Cadastre veículos e consulte o valor final calculado automaticamente");
        setName("painel.veiculos");
        placa.setName("veiculo.placa");
        marca.setName("veiculo.marca");
        modelo.setName("veiculo.modelo");
        preco.setName("veiculo.preco");
        anos.setName("veiculo.anos");
        km.setName("veiculo.km");

        tabela.setAlinhamentos(SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.RIGHT,
                SwingConstants.CENTER, SwingConstants.RIGHT, SwingConstants.RIGHT, SwingConstants.LEFT);
        tabela.setLarguras(90, 120, 170, 130, 90, 110, 130, 110);
        tabela.setColunaStatus(7);
        cardTabela = new TableCard("Veículos cadastrados", tabela, "Nenhum veículo cadastrado ainda.",
                Icons.Kind.CAR, "veículo(s)");

        Card form = new Card();
        form.setLayout(new BorderLayout(0, 16));
        form.add(Theme.secao("Novo veículo"), BorderLayout.NORTH);
        JPanel grade = Theme.transparente(new GridLayout(2, 3, 16, 14));
        grade.add(Theme.campo("Placa", placa));
        grade.add(Theme.campo("Marca", marca));
        grade.add(Theme.campo("Modelo", modelo));
        grade.add(Theme.campo("Preço base (R$)", preco));
        grade.add(Theme.campo("Anos de uso", anos));
        grade.add(Theme.campo("Quilometragem (km)", km));
        form.add(grade, BorderLayout.CENTER);

        JPanel rodape = Theme.transparente(new BorderLayout());
        JPanel previa = Theme.transparente(new FlowLayout(FlowLayout.LEFT, 8, 0));
        previa.add(Theme.label("Valor final calculado:", Font.PLAIN, 13f, Theme.MUTED));
        previa.add(valorFinal);
        rodape.add(previa, BorderLayout.WEST);
        JPanel botoes = Theme.transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        RoundedButton limpar = new RoundedButton("Limpar", RoundedButton.Variant.SECONDARY);
        RoundedButton cadastrar = new RoundedButton("Cadastrar veículo", RoundedButton.Variant.PRIMARY);
        limpar.setName("veiculo.limpar");
        cadastrar.setName("veiculo.cadastrar");
        botoes.add(limpar);
        botoes.add(cadastrar);
        rodape.add(botoes, BorderLayout.EAST);
        form.add(rodape, BorderLayout.SOUTH);

        corpo.add(form, BorderLayout.NORTH);
        corpo.add(cardTabela, BorderLayout.CENTER);

        Runnable recalcular = this::atualizarPrevia;
        for (HintTextField campo : new HintTextField[]{marca, preco, anos, km}) {
            Theme.aoDigitar(campo, recalcular);
        }
        for (HintTextField campo : new HintTextField[]{placa, marca, modelo, preco, anos, km}) {
            Theme.aoDigitar(campo, banner::ocultar);
        }
        limpar.addActionListener(e -> limparCampos());
        cadastrar.addActionListener(e -> executar(() -> {
            Veiculo v = service.cadastrarVeiculo(placa.getText(), modelo.getText(), marca.getText(),
                    preco.getText(), anos.getText(), km.getText());
            limparCampos();
            banner.sucesso("Veículo " + v.getPlaca() + " cadastrado. Valor final calculado: "
                    + Formatador.moeda(v.calcularValorFinal()));
        }));
        atualizar();
    }

    private void atualizarPrevia() {
        Double valor = service.simularValorFinal(marca.getText(), preco.getText(), anos.getText(), km.getText());
        valorFinal.setText(valor == null ? "—" : Formatador.moeda(valor));
    }

    private void limparCampos() {
        for (HintTextField campo : new HintTextField[]{placa, marca, modelo, preco, anos, km}) {
            campo.setText("");
        }
        placa.requestFocusInWindow();
    }

    @Override
    public void atualizar() {
        modeloTabela.setLinhas(service.getVeiculos());
        cardTabela.atualizar(service.getVeiculos().size());
    }
}
