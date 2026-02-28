package br.com._eacode.fipe_api.principal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import br.com._eacode.fipe_api.model.Dados;
import br.com._eacode.fipe_api.model.Modelos;
import br.com._eacode.fipe_api.model.Veiculo;
import br.com._eacode.fipe_api.service.ConsumoAPI;
import br.com._eacode.fipe_api.service.ConverteDados;

public class Principal {
    private Scanner scanner = new Scanner(System.in);
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConverteDados converteDados = new ConverteDados();

    private final String URL = "https://parallelum.com.br/fipe/api/v1";

    public void exibirMenu() {
        System.out.println("""
                Bem-vindo ao sistema de consulta de preços de veículos da FIPE!
                Escolha uma opção:
                Opções de veículos:
                Carros
                Motos
                Caminhões
                Digite a opção de veículo desejada: """);
        String selection = scanner.nextLine();
        String endereco;

        if (selection.toLowerCase().contains("carr")) {
            endereco = URL + "/carros/marcas";
        } else if (selection.toLowerCase().contains("mot")) {
            endereco = URL + "/motos/marcas";
        } else {
            endereco = URL + "/caminhoes/marcas";
        }

        var json = consumoAPI.obterDados(endereco);
        var marcas = converteDados.obterLista(json, Dados.class);

        marcas.stream()
                .sorted(Comparator.comparing(Dados::codigo))
                .forEach(System.out::println);

        System.out.println("Digite o código da marca desejada: ");
        var codigoMarca = scanner.nextLine();
        System.out.println();

        endereco += "/" + codigoMarca + "/modelos";

        json = consumoAPI.obterDados(endereco);
        var modeloLista = converteDados.converterDados(json, Modelos.class);

        System.out.println("Modelos disponíveis: ");
        modeloLista.modelos().stream()
                .sorted(Comparator.comparing(Dados::codigo))
                .forEach(System.out::println);

        System.out.println("Digite o nome do modelo desejado: ");
        var nomeModelo = scanner.nextLine();
        System.out.println();

        var listaNomeModelo = modeloLista.modelos()
                .stream()
                .filter(m -> m.nome().toLowerCase().contains(nomeModelo.toLowerCase()))
                .collect(Collectors.toList());

        listaNomeModelo.stream()
                .forEach(m -> System.out.println("Código: " + m.codigo() + " - Nome: " + m.nome()));

        System.out.println("Digite o código do modelo desejado: ");
        var codigoModelo = scanner.nextLine();
        System.out.println();

        endereco += "/" + codigoModelo + "/anos";

        json = consumoAPI.obterDados(endereco);
        List<Dados> anos = converteDados.obterLista(json, Dados.class);
        List<Veiculo> veiculos = new ArrayList<>();

        for (int i = 0; i < anos.size(); i++) {
            var enderecoAnos = endereco + "/" + anos.get(i).codigo();
            json = consumoAPI.obterDados(enderecoAnos);
            Veiculo veiculo = converteDados.converterDados(json, Veiculo.class);
            veiculos.add(veiculo);
        }

        System.out.println("Veículos disponíveis: ");
        veiculos.stream()
                .forEach(v -> System.out.println("Valor: " + v.valor() + " - Marca: " + v.marca() + " - Modelo: "
                        + v.modelo() + " - Ano: " + v.ano() + " - Tipo de Combustível: " + v.tipoCombustivel()));
    }

}
