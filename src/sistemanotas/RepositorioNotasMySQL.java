package sistemanotas;

import java.util.List;

/**
 * Implementação de persistência de notas para o banco de dados MySQL (simulada via console).
 */
public class RepositorioNotasMySQL implements RepositorioNotas {

    @Override
    public void salvar(String matricula, List<Double> notas) {
        System.out.println("[MySQL] Abrindo conexão com o banco de dados MySQL...");
        System.out.println("[MySQL] Notas salvas com sucesso para a matrícula " + matricula + ": " + notas);
    }
}
