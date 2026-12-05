package sistemanotas;

import java.util.List;

/**
 * Interface que define o contrato de persistência de notas,
 * desacoplando o serviço coordenador da tecnologia de banco de dados.
 */
public interface RepositorioNotas {

    /**
     * Persiste as notas associadas a uma matrícula de aluno.
     *
     * @param matricula identificador do aluno
     * @param notas     lista de notas a ser salva
     */
    void salvar(String matricula, List<Double> notas);
}
