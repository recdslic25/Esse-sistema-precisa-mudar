package sistemanotas;

import java.util.List;
import java.util.Locale;

/**
 * Responsável exclusivamente pelo envio de notificações de notas por e-mail (simulado via console).
 */
public class ServicoEmail {

    /**
     * Simula o envio das notas e da média calculada para o destinatário informado.
     *
     * @param destinatario endereço de e-mail de destino
     * @param notas        lista de notas do aluno
     * @param media        média aritmética calculada
     */
    public void enviar(String destinatario, List<Double> notas, double media) {
        System.out.println("[E-mail] Conectando ao servidor de e-mail...");
        System.out.printf(
                Locale.US,
                "[E-mail] Notificação enviada para %s -> Notas: %s | Média: %.2f%n",
                destinatario,
                notas,
                media
        );
    }
}
