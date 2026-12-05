package sistemanotas;

import java.util.List;
import java.util.Locale;

/**
 * Classe principal que demonstra o funcionamento da refatoração do Sistema de Notas.
 */
public class Main {

    public static void main(String[] args) {
        RepositorioNotas repositorioMySQL = new RepositorioNotasMySQL();
        ServicoEmail servicoEmail = new ServicoEmail();
        RegistroNotas registroNotas = new RegistroNotas();

        ServicoNotas servicoComMySQL = new ServicoNotas(registroNotas, repositorioMySQL, servicoEmail);

        System.out.println("=== 1. Adição de notas válidas e cálculo da média ===");
        System.out.printf(Locale.US, "Média inicial (sem notas): %.2f%n", servicoComMySQL.calcularMedia());

        servicoComMySQL.adicionarNota(8.0);
        servicoComMySQL.adicionarNota(9.0);
        servicoComMySQL.adicionarNota(7.0);

        System.out.println("Notas registradas: " + servicoComMySQL.consultarNotas());
        System.out.printf(Locale.US, "Média calculada: %.2f%n%n", servicoComMySQL.calcularMedia());

        System.out.println("=== 2. Validação de nota inválida (12.0) e proteção da coleção ===");
        try {
            servicoComMySQL.adicionarNota(12.0);
        } catch (IllegalArgumentException e) {
            System.out.println("Exceção capturada ao tentar adicionar 12.0: " + e.getMessage());
        }

        // Comprova que a nota inválida não foi incluída
        System.out.println("Notas após tentativa inválida: " + servicoComMySQL.consultarNotas());
        System.out.printf(Locale.US, "Média permanece inalterada: %.2f%n", servicoComMySQL.calcularMedia());

        // Comprova que a coleção consultada não permite modificação externa
        try {
            List<Double> notasConsultadas = servicoComMySQL.consultarNotas();
            notasConsultadas.add(15.0);
        } catch (UnsupportedOperationException e) {
            System.out.println("Proteção confirmada: tentativa de alterar a lista retornada foi bloqueada.");
        }
        System.out.println();

        System.out.println("=== 3. Persistência (MySQL) e envio de e-mail ===");
        servicoComMySQL.salvarNotas("2026001");
        servicoComMySQL.enviarNotasPorEmail("aluno@universidade.edu.br");
        System.out.println();

        System.out.println("=== 4. Substituição do MySQL por PostgreSQL sem alterar ServicoNotas ===");
        RepositorioNotas repositorioPostgreSQL = new RepositorioNotasPostgreSQL();
        ServicoNotas servicoComPostgreSQL = new ServicoNotas(registroNotas, repositorioPostgreSQL, servicoEmail);

        servicoComPostgreSQL.salvarNotas("2026001");
        servicoComPostgreSQL.enviarNotasPorEmail("aluno@universidade.edu.br");
    }
}
