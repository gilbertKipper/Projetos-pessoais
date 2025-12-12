import java.sql.*;
import java.util.Random;
import java.util.Scanner;
import java.sql.Date;
import java.time.LocalDate;



class Main {
    public static void main(String[] args) {

        Scanner scan = new Scanner(System.in);

        Connection conexao = null;

        try{

            Class.forName("com.mysql.cj.jdbc.Driver");

            // Estabelecer conexão
            conexao = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/Detran",
                    "root",
                    "root"
            );
            System.out.println("conexão realizada com sucesso!");

        }catch(Exception e){

            System.out.println("erro ao conectar no banco: " + e.getMessage());
            return;


        }



            int escolha = 0;



        while (escolha!=6){

            System.out.println("1.CADASTRO DE VEICULOS");
            System.out.println("2.REVISAR VEICULOS EXISTENTES");
            System.out.println("3.REMOVER VEICULOS");
            System.out.println("4.TRANSFERENCIA DE VEICULOS");
            System.out.println("5.PPOPRIETARIOS");
            System.out.println("6.SAIR DO SISTEMA");
            escolha = scan.nextInt();

            scan.nextLine();

            switch (escolha){

                case 1:


                    System.out.println("!!!!!!!!!!cadastro!!!!!!!!!!");

      // geração da placa
                    String placa;
                    try {
                        placa = gerarPlacaMercosul(); // ✅
                        System.out.println("Placa gerada automaticamente: " + placa);
                    } catch (Exception e) {
                        System.out.println("Erro ao gerar placa Mercosul: " + e.getMessage());
                        break;
                    }

                    String tipoPlaca = "mercosul";

                    System.out.println("marca do carro");
                    String Marca = scan.nextLine();

                    System.out.println("modelo do carro");
                    String Modelo = scan.nextLine();

                    System.out.println("Ano do carro");
                    int Ano = scan.nextInt();
                    scan.nextLine();

                    System.out.println("cor do carro");
                    String Cor = scan.nextLine();

                    System.out.println("nome do portador: ");
                    String nome = scan.nextLine();

// validação de CPF ou CNPJ
                    System.out.println("Digite o CPF ou CNPJ");
                    String cpfcnpj = scan.nextLine().replaceAll("[^\\d]", "");

                    if (cpfcnpj.length() == 11) {
                        if (!ValidadorCPF.validar(cpfcnpj)) {
                            System.out.println("CPF inválido");
                            break;
                        }
                    } else if (cpfcnpj.length() == 14) {
                        if (!ValidadorCNPJ.validar(cpfcnpj)) {
                            System.out.println("CNPJ inválido");
                            break;
                        }
                    } else {
                        System.out.println("Entrada inválida");
                        break;
                    }

                    try {
      // inserir o proprietário
                        PreparedStatement insereProprietario = conexao.prepareStatement(
                                "INSERT IGNORE INTO proprietario (cpf, nome) VALUES (?, ?)"
                        );
                        insereProprietario.setString(1, cpfcnpj);
                        insereProprietario.setString(2, nome);
                        insereProprietario.executeUpdate();

                        PreparedStatement insereVeiculo = conexao.prepareStatement(
                                "INSERT INTO veiculo (placa, marca, modelo, ano, cor, cpf_proprietario) VALUES (?, ?, ?, ?, ?, ?)"
                        );
                        insereVeiculo.setString(1, placa.toUpperCase());
                        insereVeiculo.setString(2, Marca);
                        insereVeiculo.setString(3, Modelo);
                        insereVeiculo.setInt(4, Ano);
                        insereVeiculo.setString(5, Cor);
                        insereVeiculo.setString(6, cpfcnpj);

                        insereVeiculo.executeUpdate();
                        System.out.println("Veículo cadastrado com sucesso!");

                    } catch (SQLException e) {
                        System.out.println("Erro ao cadastrar: " + e.getMessage());
                    }

                    break;
                case 2:

                    System.out.println("consultar veiculos");

                    try {
                        PreparedStatement consulta = conexao.prepareStatement(
                                "SELECT v.placa, v.marca, v.modelo, v.ano, v.cor, v.tipo_placa, p.nome " +
                                        "FROM veiculo v " +
                                        "JOIN proprietario p ON v.cpf_proprietario = p.cpf " +
                                        "WHERE v.ativo = TRUE"
                        );

                        var resultado = consulta.executeQuery();

                        System.out.println("Veículos cadastrados:");
                        while (resultado.next()) {
                            System.out.println("-------------------------------");
                            System.out.println("Placa: " + resultado.getString("placa"));
                            System.out.println("Marca: " + resultado.getString("marca"));
                            System.out.println("Modelo: " + resultado.getString("modelo"));
                            System.out.println("Ano: " + resultado.getInt("ano"));
                            System.out.println("Cor: " + resultado.getString("cor"));
                            System.out.println("Tipo de Placa: " + resultado.getString("tipo_placa"));
                            System.out.println("Proprietário: " + resultado.getString("nome"));
                        }
                    } catch (SQLException e) {
                        System.out.println("Erro ao consultar veículos: " + e.getMessage());
                    }





                    break;
                case 3:
                    System.out.println("remover veiculos");

                    System.out.println("Digite a placa do veículo que deseja remover:");
                    String placaRemover = scan.nextLine().toUpperCase();

                    try {

     // derificar existencia do veiculo


                        PreparedStatement verifica = conexao.prepareStatement(
                                "SELECT * FROM veiculo WHERE placa = ? AND ativo = TRUE"
                        );
                        verifica.setString(1, placaRemover);
                        var rs = verifica.executeQuery();

                        if (!rs.next()) {
                            System.out.println("Veículo não encontrado ou já está desativado.");
                        } else {
           // desativar o veículo
                            PreparedStatement desativa = conexao.prepareStatement(
                                    "UPDATE veiculo SET ativo = FALSE WHERE placa = ?"
                            );
                            desativa.setString(1, placaRemover);
                            desativa.executeUpdate();

                            System.out.println("Veículo removido (desativado) com sucesso!");
                        }
                    } catch (SQLException e) {
                        System.out.println("Erro ao remover veículo: " + e.getMessage());
                    }










                    break;

                case 4:
                    System.out.println("TRANSFERÊNCIA DE VEÍCULO");

                    try {
                        System.out.print("Digite a placa do veículo a ser transferido: ");
                        String placaTransferencia = scan.nextLine().toUpperCase();


                        PreparedStatement psCheck = conexao.prepareStatement(
                                "SELECT placa, cpf_proprietario, tipo_placa FROM veiculo WHERE placa = ? AND ativo = TRUE"
                        );
                        psCheck.setString(1, placaTransferencia);
                        ResultSet rsCheck = psCheck.executeQuery();

                        if (!rsCheck.next()) {
                            System.out.println("Veículo não encontrado ou está inativo.");
                            break;
                        }

                        String placaAtual = rsCheck.getString("placa");
                        String cpfAntigo = rsCheck.getString("cpf_proprietario");
                        String tipoPlacaAtual = rsCheck.getString("tipo_placa");

                        // Solicita novo CPF/CNPJ
                        System.out.print("Digite o CPF do novo proprietário: ");
                        String novoCpf = scan.nextLine().replaceAll("[^\\d]", "");

                        if (novoCpf.length() == 11) {
                            if (!ValidadorCPF.validar(novoCpf)) {
                                System.out.println("CPF inválido.");
                                break;
                            }
                        } else if (novoCpf.length() == 14) {
                            if (!ValidadorCNPJ.validar(novoCpf)) {
                                System.out.println("CNPJ inválido.");
                                break;
                            }
                        } else {
                            System.out.println("CPF/CNPJ inválido.");
                            break;
                        }

        // verificação do novo proprietario
                        PreparedStatement psVerifica = conexao.prepareStatement(
                                "SELECT * FROM proprietario WHERE cpf = ?"
                        );
                        psVerifica.setString(1, novoCpf);
                        ResultSet rsVerifica = psVerifica.executeQuery();

                        if (!rsVerifica.next()) {
                            System.out.println("Novo proprietário não encontrado. Cadastre primeiro.");
                            break;
                        }

         // Se a placa for antiga converter para Mercosul
                        String novaPlaca = placaAtual;
                        String novoTipoPlaca = tipoPlacaAtual;

                        if (placaAtual.matches("[A-Z]{3}[0-9]{4}")) {
                            novaPlaca = converterPlacaAntigaParaMercosul(placaAtual);
                            novoTipoPlaca = "mercosul";
                        }

          // Atualizar o veículo
                        PreparedStatement psUpdate = conexao.prepareStatement(
                                "UPDATE veiculo SET placa = ?, cpf_proprietario = ? WHERE placa = ?"
                        );
                        psUpdate.setString(1, novaPlaca);
                        psUpdate.setString(2, novoCpf);
                        psUpdate.setString(3, placaAtual);
                        psUpdate.executeUpdate();

      // Grava no banco as informações
                        PreparedStatement psHistorico = conexao.prepareStatement(
                                "INSERT INTO transferencia (placa, cpf_antigo, cpf_novo, data_transferencia) VALUES (?, ?, ?, ?)"
                        );
                        psHistorico.setString(1, novaPlaca);
                        psHistorico.setString(2, cpfAntigo);
                        psHistorico.setString(3, novoCpf);
                        psHistorico.setDate(4, Date.valueOf(LocalDate.now()));
                        psHistorico.executeUpdate();

                        System.out.println("Transferência realizada com sucesso. Nova placa (se alterada): " + novaPlaca);

                    } catch (SQLException e) {
                        System.out.println("Erro ao transferir veículo: " + e.getMessage());
                    }

                    break;
                case 5:



                    System.out.println("proprietarios");

                    try {
                        PreparedStatement listaProprietarios = conexao.prepareStatement(
                                "SELECT p.cpf, p.nome, COUNT(v.placa) AS total_veiculos " +
                                        "FROM proprietario p " +
                                        "LEFT JOIN veiculo v ON p.cpf = v.cpf_proprietario AND v.ativo = TRUE " +
                                        "GROUP BY p.cpf, p.nome"
                        );

                        var rs = listaProprietarios.executeQuery();

                        System.out.println("Lista de Proprietários:");
                        while (rs.next()) {
                            System.out.println("-------------------------------");
                            System.out.println("CPF/CNPJ: " + rs.getString("cpf"));
                            System.out.println("Nome: " + rs.getString("nome"));
                            System.out.println("Total de veículos: " + rs.getInt("total_veiculos"));
                        }

                    } catch (SQLException e) {
                        System.out.println("Erro ao listar proprietários: " + e.getMessage());
                    }




                    break;

                case 6:
                    System.out.println("saindo do sistema");
                    break;

                default:
                    System.out.println("opção invalida");

            }





        }



    }

    public static String converterPlacaAntigaParaMercosul(String placaAntiga) {

        placaAntiga = placaAntiga.replace("-", "").toUpperCase();

        if (!placaAntiga.matches("[A-Z]{3}[0-9]{4}")) {
            throw new IllegalArgumentException("Formato de placa antiga inválido.");
        }

        char letra1 = placaAntiga.charAt(0);
        char letra2 = placaAntiga.charAt(1);
        char letra3 = placaAntiga.charAt(2);
        char numero1 = placaAntiga.charAt(3);
        char numero2 = placaAntiga.charAt(4);
        char numero3 = placaAntiga.charAt(5);
        char numero4 = placaAntiga.charAt(6);


        int digito = Character.getNumericValue(numero2);
        char letraConvertida = (char) ('A' + digito);


        return "" + letra1 + letra2 + letra3 + numero1 + letraConvertida + numero3 + numero4;
    }

    public static String gerarPlacaMercosul() {
        Random random = new Random();


        String letras = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder placa = new StringBuilder();


        for (int i = 0; i < 3; i++) {
            placa.append(letras.charAt(random.nextInt(26)));
        }

        placa.append(random.nextInt(10));

        placa.append(letras.charAt(random.nextInt(26)));

        placa.append(String.format("%02d", random.nextInt(100)));

        return placa.toString();
    }



}