import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * AgroJava - Sistema Integrado do Agronegócio
 * SENAI-SP | Lógica de Programação e Algoritmos
 *
 * Base: RF01 a RF03 | Evolução 1 (Analytics): RF04 a RF07 | Evolução 2 (SmartFarm): RF08 a RF12
 *
 * Compilar: javac -encoding UTF-8 AgroJava.java
 * Executar: java -Dfile.encoding=UTF-8 AgroJava
 */
public class AgroJava {

    // ===================== CONSTANTES =====================
    static final int DIAS = 7;
    static final int LINHAS = 4;
    static final int COLUNAS = 4;
    static final double LIMITE_CRITICO = 20.0;   // < 20  -> Crítico
    static final double LIMITE_ATENCAO = 30.0;   // 20-30 -> Atenção | > 30 -> Adequado

    static final String[] NOMES_DIAS = {
            "segunda-feira", "terça-feira", "quarta-feira", "quinta-feira",
            "sexta-feira", "sábado", "domingo"
    };

    static final Path ARQ_CHUVAS = Paths.get("historico_chuvas.csv");
    static final Path ARQ_MAPA = Paths.get("mapa_umidade.csv");
    static final Path ARQ_CLASSIFICADO = Paths.get("mapa_classificado.csv");
    static final Path ARQ_RELATORIO = Paths.get("relatorio_fazenda.txt");

    static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // ===================== DADOS EM MEMÓRIA =====================
    static final Scanner entrada = new Scanner(System.in);
    static final double[] chuvas = new double[DIAS];          // RF01
    static final double[][] umidade = new double[LINHAS][COLUNAS]; // RF02
    static boolean umidadeCadastrada = false;

    // ===================== MAIN / MENUS =====================
    public static void main(String[] args) {
        carregarMapaSalvo();
        int opcao;
        do {
            opcao = menuPrincipal();
            switch (opcao) {
                case 1: menuCadastro(); break;
                case 2: exibirMapaCampo(); break;
                case 3: exibirAlertasIrrigacao(); break;
                case 4: consultarHistoricoChuvas(); break;
                case 5: exibirSemanaMaisChuvosa(); break;
                case 6: gerarDashboardClimatico(); break;
                case 7: exibirRelatorioFazenda(); break;
                case 8: exportarRelatorios(); break;
                case 0: System.out.println("\nEncerrando o AgroJava. Boa safra!"); break;
                default: System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    static int menuPrincipal() {
        System.out.println("\n========== AGROJAVA ==========");
        System.out.println("1) Cadastrar Dados");
        System.out.println("2) Exibir Mapa do Campo");
        System.out.println("3) Relatório de Alertas de Irrigação");
        System.out.println("4) Consultar Histórico de Chuvas");
        System.out.println("5) Semana Mais Chuvosa");
        System.out.println("6) Dashboard Climático");
        System.out.println("7) Relatório Gerencial da Fazenda");
        System.out.println("8) Exportar Relatórios (relatorio_fazenda.txt)");
        System.out.println("0) Sair");
        return lerInteiro("Escolha: ", 0, 8);
    }

    static void menuCadastro() {
        System.out.println("\n--- Cadastrar Dados ---");
        System.out.println("1) Registrar Semana Agrícola (chuvas)");
        System.out.println("2) Mapear Umidade dos Talhões");
        System.out.println("0) Voltar");
        int opcao = lerInteiro("Escolha: ", 0, 2);
        if (opcao == 1) cadastrarChuvas();
        else if (opcao == 2) cadastrarTalhoes();
    }

    // ===================== RF01 / RF04 - CHUVAS =====================
    static void cadastrarChuvas() {
        System.out.println("\n--- Registro de Chuvas da Semana ---");
        String data = lerData("Data da semana (dd/MM/aaaa): ");
        for (int i = 0; i < DIAS; i++) {
            chuvas[i] = lerDouble("Chuva de " + NOMES_DIAS[i] + " (mm): ", 0, 1000);
        }

        double total = somar(chuvas);
        double media = total / DIAS;
        int diaMaior = indiceMaior(chuvas);

        System.out.println("\nTotal da semana: " + formatar(total) + " mm");
        System.out.println("Média semanal: " + formatar(media) + " mm");
        System.out.println("Dia mais chuvoso: " + NOMES_DIAS[diaMaior]
                + " (" + formatar(chuvas[diaMaior]) + " mm)");

        salvarHistoricoChuvas(data);
    }

    static void salvarHistoricoChuvas(String data) {
        double total = somar(chuvas);
        double media = total / DIAS;
        boolean novoArquivo = !Files.exists(ARQ_CHUVAS);

        try (BufferedWriter bw = Files.newBufferedWriter(ARQ_CHUVAS, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (novoArquivo) {
                bw.write("data,seg,ter,qua,qui,sex,sab,dom,media,total");
                bw.newLine();
            }
            StringBuilder linha = new StringBuilder(data);
            for (double c : chuvas) linha.append(',').append(formatar(c));
            linha.append(',').append(String.format(Locale.US, "%.1f", media));
            linha.append(',').append(formatar(total));
            bw.write(linha.toString());
            bw.newLine();
            System.out.println("Semana gravada em " + ARQ_CHUVAS + ".");
        } catch (IOException e) {
            System.out.println("Erro ao gravar o histórico: " + e.getMessage());
        }
    }

    /** Lê o CSV e devolve uma lista de {data, media, total}. */
    static List<String[]> lerHistorico() {
        List<String[]> registros = new ArrayList<>();
        if (!Files.exists(ARQ_CHUVAS)) return registros;

        try (BufferedReader br = Files.newBufferedReader(ARQ_CHUVAS, StandardCharsets.UTF_8)) {
            br.readLine(); // ignora o cabeçalho
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.trim().isEmpty()) continue;
                String[] c = linha.split(",");
                if (c.length < 10) continue; // linha malformada
                try {
                    Double.parseDouble(c[8]);
                    Double.parseDouble(c[9]);
                } catch (NumberFormatException e) {
                    continue;
                }
                registros.add(new String[] {c[0], c[8], c[9]});
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler o histórico: " + e.getMessage());
        }
        return registros;
    }

    // ===================== RF05 - CONSULTAR HISTÓRICO =====================
    static void consultarHistoricoChuvas() {
        List<String[]> registros = lerHistorico();
        System.out.println("\n===== HISTÓRICO DE CHUVAS =====");
        if (registros.isEmpty()) {
            System.out.println("Nenhuma semana registrada ainda.");
            return;
        }
        for (String[] r : registros) {
            System.out.println("Semana: " + r[0]);
            System.out.println("Média: " + formatar(Double.parseDouble(r[1])) + " mm");
            System.out.println("Total: " + formatar(Double.parseDouble(r[2])) + " mm");
            System.out.println();
        }
    }

    // ===================== RF06 - SEMANA MAIS CHUVOSA =====================
    static void exibirSemanaMaisChuvosa() {
        List<String[]> registros = lerHistorico();
        if (registros.isEmpty()) {
            System.out.println("\nNenhuma semana registrada ainda.");
            return;
        }
        String[] maior = registros.get(0);
        for (String[] r : registros) {
            if (Double.parseDouble(r[2]) > Double.parseDouble(maior[2])) maior = r;
        }
        System.out.println("\nSemana mais chuvosa:");
        System.out.println(maior[0]);
        System.out.println("Total:");
        System.out.println(formatar(Double.parseDouble(maior[2])) + " mm");
    }

    // ===================== RF07 - DASHBOARD CLIMÁTICO =====================
    static void gerarDashboardClimatico() {
        System.out.print("\n" + montarDashboardClimatico());
    }

    static String montarDashboardClimatico() {
        List<String[]> registros = lerHistorico();
        StringBuilder sb = new StringBuilder("===== DASHBOARD =====\n");
        if (registros.isEmpty()) {
            return sb.append("Nenhuma semana registrada ainda.\n").toString();
        }

        double volume = 0;
        String[] chuvosa = registros.get(0);
        String[] seca = registros.get(0);
        for (String[] r : registros) {
            double total = Double.parseDouble(r[2]);
            volume += total;
            if (total > Double.parseDouble(chuvosa[2])) chuvosa = r;
            if (total < Double.parseDouble(seca[2])) seca = r;
        }
        double mediaGeral = volume / registros.size();

        sb.append("Semanas cadastradas: ").append(registros.size()).append('\n');
        sb.append("Volume acumulado: ").append(formatar(volume)).append(" mm\n");
        sb.append("Semana mais chuvosa: ").append(chuvosa[0]).append('\n');
        sb.append("Maior chuva:\n").append(formatar(Double.parseDouble(chuvosa[2]))).append(" mm\n");
        sb.append("Semana mais seca: ").append(seca[0]).append('\n');
        sb.append("Menor chuva:\n").append(formatar(Double.parseDouble(seca[2]))).append(" mm\n");
        sb.append("Média geral:\n").append(String.format(Locale.US, "%.1f", mediaGeral)).append(" mm\n");
        return sb.toString();
    }

    // ===================== RF02 / RF08 - MAPA DE UMIDADE =====================
    static void cadastrarTalhoes() {
        System.out.println("\n--- Umidade do Solo (matriz " + LINHAS + "x" + COLUNAS + ") ---");
        for (int i = 0; i < LINHAS; i++) {
            for (int j = 0; j < COLUNAS; j++) {
                umidade[i][j] = lerDouble("Umidade do talhão " + nomeTalhao(i, j) + " (%): ", 0, 100);
            }
        }
        umidadeCadastrada = true;
        exibirMapaCampo();
        salvarMapaTalhoes();
    }

    static void exibirMapaCampo() {
        if (!umidadeCadastrada) {
            System.out.println("\nCadastre a umidade dos talhões primeiro (opção 1 > 2).");
            return;
        }
        System.out.println("\n===== MAPA DO CAMPO (umidade %) =====");
        System.out.print("     ");
        for (int j = 0; j < COLUNAS; j++) System.out.printf("%9d", j + 1);
        System.out.println();
        for (int i = 0; i < LINHAS; i++) {
            System.out.print("  " + (char) ('A' + i) + "  ");
            for (int j = 0; j < COLUNAS; j++) {
                String marca = precisaIrrigacao(umidade[i][j]) ? "*" : " ";
                System.out.print(String.format(Locale.US, "%7.1f%%%s", umidade[i][j], marca));
            }
            System.out.println();
        }
        System.out.println("(* = talhão que necessita de irrigação)");
    }

    static void salvarMapaTalhoes() {
        try (BufferedWriter bw = Files.newBufferedWriter(ARQ_MAPA, StandardCharsets.UTF_8);
             BufferedWriter bwc = Files.newBufferedWriter(ARQ_CLASSIFICADO, StandardCharsets.UTF_8)) {
            bw.write("talhao,umidade");
            bw.newLine();
            bwc.write("talhao,umidade,status");
            bwc.newLine();
            for (int i = 0; i < LINHAS; i++) {
                for (int j = 0; j < COLUNAS; j++) {
                    String nome = nomeTalhao(i, j);
                    bw.write(nome + "," + formatar(umidade[i][j]));
                    bw.newLine();
                    bwc.write(nome + "," + formatar(umidade[i][j]) + "," + classificar(umidade[i][j]));
                    bwc.newLine();
                }
            }
            System.out.println("Mapa salvo em " + ARQ_MAPA + " e " + ARQ_CLASSIFICADO + " (16 talhões).");
        } catch (IOException e) {
            System.out.println("Erro ao salvar o mapa: " + e.getMessage());
        }
    }

    /** Recarrega o último mapa salvo, para os relatórios funcionarem após reiniciar. */
    static void carregarMapaSalvo() {
        if (!Files.exists(ARQ_MAPA)) return;
        double[][] lido = new double[LINHAS][COLUNAS];
        int contador = 0;
        try (BufferedReader br = Files.newBufferedReader(ARQ_MAPA, StandardCharsets.UTF_8)) {
            br.readLine(); // cabeçalho
            String linha;
            while ((linha = br.readLine()) != null && contador < LINHAS * COLUNAS) {
                String[] c = linha.split(",");
                if (c.length < 2) continue;
                lido[contador / COLUNAS][contador % COLUNAS] = Double.parseDouble(c[1]);
                contador++;
            }
        } catch (IOException | NumberFormatException e) {
            return; // arquivo corrompido: ignora e começa vazio
        }
        if (contador == LINHAS * COLUNAS) {
            for (int i = 0; i < LINHAS; i++) umidade[i] = lido[i];
            umidadeCadastrada = true;
        }
    }

    // ===================== RF09 - CLASSIFICAÇÃO =====================
    static String classificar(double u) {
        if (u < LIMITE_CRITICO) return "Crítico";
        if (u <= LIMITE_ATENCAO) return "Atenção";
        return "Adequado";
    }

    static boolean precisaIrrigacao(double u) {
        return !classificar(u).equals("Adequado");
    }

    // ===================== RF03 / RF10 - ALERTAS =====================
    static void exibirAlertasIrrigacao() {
        if (!umidadeCadastrada) {
            System.out.println("\nCadastre a umidade dos talhões primeiro (opção 1 > 2).");
            return;
        }
        System.out.print("\n" + montarAlertas());
    }

    static String montarAlertas() {
        StringBuilder sb = new StringBuilder("===== ALERTAS =====\n");
        int total = 0;
        for (int i = 0; i < LINHAS; i++) {
            for (int j = 0; j < COLUNAS; j++) {
                if (precisaIrrigacao(umidade[i][j])) {
                    sb.append(nomeTalhao(i, j)).append(" - ")
                            .append(semAcento(classificar(umidade[i][j]))).append('\n');
                    total++;
                }
            }
        }
        if (total == 0) sb.append("Nenhum talhão necessita de irrigação.\n");
        sb.append("Total de alertas: ").append(total).append('\n');
        return sb.toString();
    }

    // ===================== RF11 - RELATÓRIO GERENCIAL =====================
    static void exibirRelatorioFazenda() {
        if (!umidadeCadastrada) {
            System.out.println("\nCadastre a umidade dos talhões primeiro (opção 1 > 2).");
            return;
        }
        System.out.print("\n" + montarRelatorioFazenda(false));
    }

    static String montarRelatorioFazenda(boolean comData) {
        double soma = 0;
        int criticos = 0, atencao = 0, adequados = 0;
        int iSeco = 0, jSeco = 0, iUmido = 0, jUmido = 0;

        for (int i = 0; i < LINHAS; i++) {
            for (int j = 0; j < COLUNAS; j++) {
                double u = umidade[i][j];
                soma += u;
                String status = classificar(u);
                if (status.equals("Crítico")) criticos++;
                else if (status.equals("Atenção")) atencao++;
                else adequados++;
                if (u < umidade[iSeco][jSeco]) { iSeco = i; jSeco = j; }
                if (u > umidade[iUmido][jUmido]) { iUmido = i; jUmido = j; }
            }
        }
        int totalTalhoes = LINHAS * COLUNAS;
        double media = soma / totalTalhoes;
        double percIrrigacao = 100.0 * (criticos + atencao) / totalTalhoes;

        StringBuilder sb = new StringBuilder("===== RELATORIO DA FAZENDA =====\n");
        if (comData) {
            sb.append("Data: ").append(LocalDate.now().format(FORMATO_DATA)).append('\n');
        }
        sb.append("Media Geral: ").append(String.format(Locale.US, "%.1f%%", media)).append('\n');
        sb.append("Talhoes Criticos: ").append(criticos).append('\n');
        sb.append("Talhoes em Atencao: ").append(atencao).append('\n');
        sb.append("Talhoes Adequados: ").append(adequados).append('\n');
        sb.append("Necessidade de Irrigacao:\n")
                .append(String.format(Locale.US, "%.1f%%", percIrrigacao)).append('\n');
        sb.append("Talhao mais seco:\n").append(nomeTalhao(iSeco, jSeco)).append(" - ")
                .append(formatar(umidade[iSeco][jSeco])).append("%\n");
        sb.append("Talhao mais umido:\n").append(nomeTalhao(iUmido, jUmido)).append(" - ")
                .append(formatar(umidade[iUmido][jUmido])).append("%\n");
        return sb.toString();
    }

    // ===================== RF12 - EXPORTAÇÃO =====================
    static void exportarRelatorios() {
        if (!umidadeCadastrada) {
            System.out.println("\nCadastre a umidade dos talhões primeiro (opção 1 > 2).");
            return;
        }
        try (BufferedWriter bw = Files.newBufferedWriter(ARQ_RELATORIO, StandardCharsets.UTF_8)) {
            bw.write(montarRelatorioFazenda(true));
            bw.newLine();
            bw.write(montarAlertas());
            bw.newLine();
            bw.write(montarDashboardClimatico());
            System.out.println("\nRelatórios exportados para " + ARQ_RELATORIO + ".");
        } catch (IOException e) {
            System.out.println("Erro ao exportar relatórios: " + e.getMessage());
        }
    }

    // ===================== UTILITÁRIOS DE CÁLCULO =====================
    static double somar(double[] v) {
        double s = 0;
        for (double x : v) s += x;
        return s;
    }

    static int indiceMaior(double[] v) {
        int pos = 0;
        for (int i = 1; i < v.length; i++) {
            if (v[i] > v[pos]) pos = i;
        }
        return pos;
    }

    static String nomeTalhao(int linha, int coluna) {
        return "" + (char) ('A' + linha) + (coluna + 1);
    }

    /** Mostra inteiros sem casas decimais (10) e fracionários com uma casa (10.5). */
    static String formatar(double valor) {
        if (valor == Math.rint(valor)) return String.valueOf((long) valor);
        return String.format(Locale.US, "%.1f", valor);
    }

    static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    // ===================== UTILITÁRIOS DE ENTRADA =====================
    static int lerInteiro(String msg, int min, int max) {
        while (true) {
            System.out.print(msg);
            try {
                int v = Integer.parseInt(entrada.nextLine().trim());
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException e) {
                // cai na mensagem abaixo
            }
            System.out.println("Digite um número inteiro entre " + min + " e " + max + ".");
        }
    }

    static double lerDouble(String msg, double min, double max) {
        while (true) {
            System.out.print(msg);
            try {
                double v = Double.parseDouble(entrada.nextLine().trim().replace(',', '.'));
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException e) {
                // cai na mensagem abaixo
            }
            System.out.println("Digite um valor numérico entre " + formatar(min) + " e " + formatar(max) + ".");
        }
    }

    static String lerData(String msg) {
        while (true) {
            System.out.print(msg);
            String texto = entrada.nextLine().trim();
            try {
                return LocalDate.parse(texto, FORMATO_DATA).format(FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/MM/aaaa (ex.: 10/11/2026).");
            }
        }
    }
}