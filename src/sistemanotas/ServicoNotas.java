package sistemanotas;

import java.util.List;
import java.util.Objects;

/**
 * Serviço coordenador que integra a gestão de notas, a persistência (via abstração RepositorioNotas)
 * e o envio de e-mails, sem depender de uma tecnologia específica de banco de dados.
 */
public class ServicoNotas {

    private final RegistroNotas registroNotas;
    private final RepositorioNotas repositorioNotas;
    private final ServicoEmail servicoEmail;

    public ServicoNotas(RepositorioNotas repositorioNotas, ServicoEmail servicoEmail) {
        this(new RegistroNotas(), repositorioNotas, servicoEmail);
    }

    public ServicoNotas(RegistroNotas registroNotas, RepositorioNotas repositorioNotas, ServicoEmail servicoEmail) {
        this.registroNotas = Objects.requireNonNull(registroNotas, "O registro de notas não pode ser nulo.");
        this.repositorioNotas = Objects.requireNonNull(repositorioNotas, "O repositório de notas não pode ser nulo.");
        this.servicoEmail = Objects.requireNonNull(servicoEmail, "O serviço de e-mail não pode ser nulo.");
    }

    public void adicionarNota(double nota) {
        registroNotas.adicionarNota(nota);
    }

    public List<Double> consultarNotas() {
        return registroNotas.getNotas();
    }

    public double calcularMedia() {
        return registroNotas.calcularMedia();
    }

    public void salvarNotas(String matricula) {
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("A matrícula não pode ser nula ou vazia.");
        }
        repositorioNotas.salvar(matricula, registroNotas.getNotas());
    }

    public void enviarNotasPorEmail(String destinatario) {
        if (destinatario == null || destinatario.isBlank()) {
            throw new IllegalArgumentException("O destinatário não pode ser nulo ou vazio.");
        }
        servicoEmail.enviar(destinatario, registroNotas.getNotas(), registroNotas.calcularMedia());
    }
}
