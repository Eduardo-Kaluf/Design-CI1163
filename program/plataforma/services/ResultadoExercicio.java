package plataforma.services;

public class ResultadoExercicio {
    private final boolean aprovado;
    private final String feedback;

    public ResultadoExercicio(boolean aprovado, String feedback) {
        this.aprovado = aprovado;
        this.feedback = feedback;
    }

    public boolean isAprovado() {
        return aprovado;
    }

    public String getFeedback() {
        return feedback;
    }
}
