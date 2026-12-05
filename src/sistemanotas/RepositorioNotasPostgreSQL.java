package sistemanotas;

import java.util.List;

/**
 * Implementação alternativa de persistência de notas para o banco de dados PostgreSQL (simulada via console),
 * usada para demonstrar a substituição do MySQL sem alterar o serviço coordenador.
 */
public class RepositorioNotasPostgreSQL implements RepositorioNotas {

    @Override
    public void salvar(String matricula, List<Double> notas) {
        System.out.println("[PostgreSQL] Abrindo conexão com o banco de dados PostgreSQL...");
        System.out.println("[PostgreSQL] Notas salvas com sucesso para a matrícula " + matricula + ": " + notas);
    }
}
