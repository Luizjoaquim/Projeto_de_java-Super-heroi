package school.sptech.service;

import school.sptech.Concessionaria;
import school.sptech.Empresa;
import school.sptech.Pessoa;
import school.sptech.TipoEmpresa;
import school.sptech.Veiculo;
import school.sptech.financiamento.Financiamento;
import school.sptech.financiamento.FinanciamentoPF;
import school.sptech.financiamento.FinanciamentoPJ;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Camada entre a interface gráfica e as classes de negócio.
 * Guarda os cadastros (veículos, pessoas e empresas) e delega à
 * {@link Concessionaria} tudo o que é regra de financiamento, pagamento e busca.
 */
public class ConcessionariaService {

    private final Concessionaria concessionaria;
    private final List<Veiculo> veiculos = new ArrayList<>();
    private final List<Pessoa> pessoas = new ArrayList<>();
    private final List<Empresa> empresas = new ArrayList<>();
    private final List<Runnable> ouvintes = new ArrayList<>();

    public ConcessionariaService(String nomeConcessionaria) {
        this.concessionaria = new Concessionaria(nomeConcessionaria);
    }

    // ---------------------------------------------------------------- ouvintes

    public void adicionarOuvinte(Runnable ouvinte) {
        ouvintes.add(ouvinte);
    }

    private void notificar() {
        for (Runnable ouvinte : ouvintes) {
            ouvinte.run();
        }
    }

    // ---------------------------------------------------------------- consultas

    public String getNomeConcessionaria() {
        return concessionaria.getNome();
    }

    public List<Veiculo> getVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }

    public List<Pessoa> getPessoas() {
        return Collections.unmodifiableList(pessoas);
    }

    public List<Empresa> getEmpresas() {
        return Collections.unmodifiableList(empresas);
    }

    public List<Financiamento> getFinanciamentos() {
        return Collections.unmodifiableList(concessionaria.getFinanciamentos());
    }

    public Double totalValorPago() {
        return concessionaria.totalValorPago();
    }

    public Double totalValorAPagar() {
        return concessionaria.totalValorAPagar();
    }

    public boolean veiculoFinanciado(Veiculo veiculo) {
        for (Financiamento f : concessionaria.getFinanciamentos()) {
            if (f.getVeiculo() == veiculo || f.getVeiculo().getPlaca().equalsIgnoreCase(veiculo.getPlaca())) {
                return true;
            }
        }
        return false;
    }

    public List<Veiculo> veiculosDisponiveis() {
        List<Veiculo> livres = new ArrayList<>();
        for (Veiculo v : veiculos) {
            if (!veiculoFinanciado(v)) {
                livres.add(v);
            }
        }
        return livres;
    }

    public int contarFinanciamentosDaPessoa(Pessoa pessoa) {
        int total = 0;
        for (Financiamento f : concessionaria.getFinanciamentos()) {
            if (f instanceof FinanciamentoPF pf && pf.getPessoa() == pessoa) {
                total++;
            }
        }
        return total;
    }

    public int contarFinanciamentosDaEmpresa(Empresa empresa) {
        int total = 0;
        for (Financiamento f : concessionaria.getFinanciamentos()) {
            if (f instanceof FinanciamentoPJ pj && pj.getEmpresa() == empresa) {
                total++;
            }
        }
        return total;
    }

    public int contarQuitados() {
        int total = 0;
        for (Financiamento f : concessionaria.getFinanciamentos()) {
            if (FinanciamentoInfo.quitado(f)) {
                total++;
            }
        }
        return total;
    }

    public List<Financiamento> financiamentosPessoaFisica() {
        List<Financiamento> lista = new ArrayList<>();
        for (Financiamento f : concessionaria.getFinanciamentos()) {
            if (f instanceof FinanciamentoPF) {
                lista.add(f);
            }
        }
        return lista;
    }

    public List<Financiamento> financiamentosPessoaJuridica() {
        List<Financiamento> lista = new ArrayList<>();
        for (Financiamento f : concessionaria.getFinanciamentos()) {
            if (f instanceof FinanciamentoPJ) {
                lista.add(f);
            }
        }
        return lista;
    }

    // ---------------------------------------------------------------- cadastros

    /** Calcula o valor final com a regra de {@link Veiculo}; devolve null se os dados ainda não são válidos. */
    public Double simularValorFinal(String marca, String preco, String anos, String km) {
        try {
            Veiculo temporario = new Veiculo("SIM0000", "simulação",
                    Validador.textoObrigatorio(marca, "marca"),
                    Validador.decimal(preco, "preço base", false),
                    Validador.inteiro(anos, "anos de uso"),
                    Validador.inteiro(km, "quilometragem"));
            return temporario.calcularValorFinal();
        } catch (EntradaInvalidaException e) {
            return null;
        }
    }

    public Veiculo cadastrarVeiculo(String placa, String modelo, String marca, String preco, String anos, String km) {
        String placaValida = Validador.placa(placa);
        String modeloValido = Validador.textoObrigatorio(modelo, "modelo");
        String marcaValida = Validador.textoObrigatorio(marca, "marca");
        Double precoBase = Validador.decimal(preco, "preço base", false);
        Integer anosUso = Validador.inteiro(anos, "anos de uso");
        Integer kmRodados = Validador.inteiro(km, "quilometragem");
        if (anosUso > 100) {
            throw new EntradaInvalidaException("Anos de uso inválido. Informe um valor até 100.");
        }
        if (buscarVeiculo(placaValida) != null) {
            throw new EntradaInvalidaException("Já existe um veículo cadastrado com a placa " + placaValida + ".");
        }
        Veiculo veiculo = new Veiculo(placaValida, modeloValido, marcaValida, precoBase, anosUso, kmRodados);
        if (veiculo.calcularValorFinal() <= 0) {
            throw new EntradaInvalidaException(
                    "Com esses anos de uso e essa quilometragem o valor final ficaria zerado ou negativo. Revise os dados.");
        }
        veiculos.add(veiculo);
        notificar();
        return veiculo;
    }

    public Pessoa cadastrarPessoa(String nome, String cpf) {
        String nomeValido = Validador.nomePessoa(nome);
        String cpfValido = Validador.cpf(cpf);
        for (Pessoa p : pessoas) {
            if (p.getCpf().equals(cpfValido)) {
                throw new EntradaInvalidaException("Já existe uma pessoa cadastrada com o CPF " + Formatador.cpf(cpfValido) + ".");
            }
        }
        Pessoa pessoa = new Pessoa(nomeValido, cpfValido);
        pessoas.add(pessoa);
        notificar();
        return pessoa;
    }

    public Empresa cadastrarEmpresa(String razaoSocial, String cnpj, TipoEmpresa tipo) {
        String razaoValida = Validador.textoObrigatorio(razaoSocial, "razão social");
        String cnpjValido = Validador.cnpj(cnpj);
        if (tipo == null) {
            throw new EntradaInvalidaException("Selecione o tipo da empresa.");
        }
        for (Empresa e : empresas) {
            if (e.getCnpj().equals(cnpjValido)) {
                throw new EntradaInvalidaException("Já existe uma empresa cadastrada com o CNPJ " + Formatador.cnpj(cnpjValido) + ".");
            }
        }
        Empresa empresa = new Empresa(razaoValida, cnpjValido, tipo);
        empresas.add(empresa);
        notificar();
        return empresa;
    }

    public Veiculo buscarVeiculo(String placa) {
        for (Veiculo v : veiculos) {
            if (v.getPlaca().equalsIgnoreCase(placa)) {
                return v;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- financiamentos

    /** Cria (sem registrar) um financiamento PF para exibir a simulação. */
    public Financiamento simularPessoaFisica(Pessoa pessoa, Veiculo veiculo, Integer parcelas) {
        return new FinanciamentoPF(parcelas, veiculo, pessoa);
    }

    /** Cria (sem registrar) um financiamento PJ para exibir a simulação. */
    public Financiamento simularPessoaJuridica(Empresa empresa, Veiculo veiculo, Integer parcelas) {
        return new FinanciamentoPJ(parcelas, veiculo, empresa);
    }

    public Financiamento financiarPessoa(Pessoa pessoa, Veiculo veiculo, String parcelasTexto) {
        exigirSelecao(pessoa, veiculo, "uma pessoa física");
        Integer parcelas = Validador.inteiro(parcelasTexto, "quantidade de parcelas");
        concessionaria.financiarVeiculo(pessoa, veiculo, parcelas);
        return aoFinanciar();
    }

    public Financiamento financiarEmpresa(Empresa empresa, Veiculo veiculo, String parcelasTexto) {
        exigirSelecao(empresa, veiculo, "uma empresa");
        Integer parcelas = Validador.inteiro(parcelasTexto, "quantidade de parcelas");
        concessionaria.financiarVeiculo(empresa, veiculo, parcelas);
        return aoFinanciar();
    }

    private void exigirSelecao(Object cliente, Veiculo veiculo, String descricaoCliente) {
        if (cliente == null) {
            throw new EntradaInvalidaException("Selecione " + descricaoCliente + " cadastrada.");
        }
        if (veiculo == null) {
            throw new EntradaInvalidaException("Selecione um veículo disponível.");
        }
        if (veiculoFinanciado(veiculo)) {
            throw new EntradaInvalidaException("O veículo " + veiculo.getPlaca() + " já possui um financiamento.");
        }
    }

    private Financiamento aoFinanciar() {
        List<Financiamento> lista = concessionaria.getFinanciamentos();
        Financiamento criado = lista.get(lista.size() - 1);
        notificar();
        return criado;
    }

    public Financiamento buscarFinanciamentoPorPlaca(String placaTexto) {
        String placa = Validador.placa(placaTexto);
        for (Financiamento f : concessionaria.getFinanciamentos()) {
            if (f.getVeiculo().getPlaca().equalsIgnoreCase(placa)) {
                return f;
            }
        }
        throw new EntradaInvalidaException("Nenhum financiamento encontrado para a placa " + placa + ".");
    }

    /** Paga uma parcela usando {@link Concessionaria#pagarParcela(Double, String)}. */
    public Financiamento pagarParcela(String placaTexto, Double valor) {
        Financiamento financiamento = buscarFinanciamentoPorPlaca(placaTexto);
        if (FinanciamentoInfo.quitado(financiamento)) {
            throw new EntradaInvalidaException("Este financiamento já está quitado. Não há parcelas pendentes.");
        }
        concessionaria.pagarParcela(valor, financiamento.getVeiculo().getPlaca());
        notificar();
        return financiamento;
    }

    // ---------------------------------------------------------------- pesquisas

    public List<Financiamento> pesquisarPorCpf(String cpfTexto) {
        return concessionaria.buscarPorCpf(Validador.cpf(cpfTexto));
    }

    public List<Financiamento> pesquisarPorNomeOuRazaoSocial(String texto) {
        return concessionaria.buscarPorNomeOuRazaoSocial(Validador.textoObrigatorio(texto, "nome ou razão social"));
    }

    // ---------------------------------------------------------------- dados de exemplo

    public boolean semDados() {
        return veiculos.isEmpty() && pessoas.isEmpty() && empresas.isEmpty() && concessionaria.getFinanciamentos().isEmpty();
    }

    /** Carrega alguns registros de demonstração usando as mesmas operações da interface. */
    public void carregarExemplo() {
        List<Runnable> guardados = new ArrayList<>(ouvintes);
        ouvintes.clear();
        try {
            Veiculo corolla = cadastrarVeiculo("ABC1D23", "Corolla XEi", "Toyota", "125000", "3", "42000");
            Veiculo onix = cadastrarVeiculo("FGH2E45", "Onix LT", "Chevrolet", "80000", "3", "25000");
            cadastrarVeiculo("JKL3F67", "911 Carrera", "Porsche", "650000", "2", "15000");
            Veiculo compass = cadastrarVeiculo("MNO4G89", "Compass Longitude", "Jeep", "160000", "1", "8000");
            Veiculo hb20 = cadastrarVeiculo("PQR5H01", "HB20 Comfort", "Hyundai", "70000", "4", "60000");
            Veiculo sandero = cadastrarVeiculo("STU6I23", "Sandero Zen", "Renault", "62000", "2", "30000");
            cadastrarVeiculo("VWX7J45", "F8 Tributo", "Ferrari", "1500000", "2", "15000");

            Pessoa ana = cadastrarPessoa("Ana Silva", "529.982.247-25");
            Pessoa carlos = cadastrarPessoa("Carlos Eduardo Souza", "111.444.777-35");
            Pessoa mariana = cadastrarPessoa("Mariana Oliveira", "390.533.447-05");

            Empresa transportes = cadastrarEmpresa("Silva & Filhos Transportes", "11.222.333/0001-81", TipoEmpresa.LTDA);
            Empresa padaria = cadastrarEmpresa("Padaria Pão Quente", "45.723.174/0001-10", TipoEmpresa.ME);
            Empresa ong = cadastrarEmpresa("Instituto Esperança", "00.394.460/0001-41", TipoEmpresa.ONG);
            cadastrarEmpresa("Cooperativa Agro Vale", "12.345.678/0001-95", TipoEmpresa.COOPERATIVA);

            pagarVarias(financiarPessoa(ana, corolla, "48"), 12);
            pagarVarias(financiarPessoa(carlos, onix, "36"), 5);
            financiarPessoa(mariana, sandero, "12");
            pagarVarias(financiarEmpresa(transportes, compass, "60"), 20);
            pagarVarias(financiarEmpresa(ong, hb20, "24"), 24);
            Veiculo gol = cadastrarVeiculo("YZA8K67", "Argo Drive", "Fiat", "75000", "1", "9000");
            pagarVarias(financiarEmpresa(padaria, gol, "36"), 3);
        } finally {
            ouvintes.addAll(guardados);
        }
        notificar();
    }

    private void pagarVarias(Financiamento financiamento, int quantidade) {
        for (int i = 0; i < quantidade; i++) {
            concessionaria.pagarParcela(financiamento.calcularValorParcela(), financiamento.getVeiculo().getPlaca());
        }
    }
}
