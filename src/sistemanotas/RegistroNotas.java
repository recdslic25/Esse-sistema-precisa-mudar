package sistemanotas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Responsável exclusivamente pelas regras de negócio das notas:
 * armazenamento encapsulado, validação de valores, consulta somente leitura e cálculo da média.
 */
public class RegistroNotas {

    private static final double NOTA_MINIMA = 0.0;
    private static final double NOTA_MAXIMA = 10.0;

    private final List<Double> notas = new ArrayList<>();

    /**
     * Adiciona uma nota válida (valor numérico finito entre 0 e 10).
     *
     * @param nota valor da nota a ser registrada
     * @throws IllegalArgumentException se a nota for NaN, infinita ou estiver fora do intervalo [0, 10]
     */
    public void adicionarNota(double nota) {
        if (!Double.isFinite(nota) || nota < NOTA_MINIMA || nota > NOTA_MAXIMA) {
            throw new IllegalArgumentException(
                    "Nota inválida (" + nota + "). Informe um valor numérico finito entre 0 e 10."
            );
        }
        notas.add(nota == 0.0 ? 0.0 : nota);
    }

    /**
     * Retorna uma visão imutável das notas registradas, impedindo alterações
     * diretas na coleção interna.
     *
     * @return lista somente leitura com as notas registradas
     */
    public List<Double> getNotas() {
        return Collections.unmodifiableList(new ArrayList<>(notas));
    }

    /**
     * Calcula a média aritmética das notas registradas.
     *
     * @return média aritmética ou 0.0 caso não existam notas registradas
     */
    public double calcularMedia() {
        return notas.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }
}
