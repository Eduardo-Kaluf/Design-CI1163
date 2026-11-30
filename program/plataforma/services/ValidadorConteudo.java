package plataforma.services;

import java.util.List;

import plataforma.domain.Dados;

/** Validação automática de conteúdo (RN01 de Gerenciar Conteúdo do Curso). */
public class ValidadorConteudo {
    private static final List<String> TERMOS_PROIBIDOS = List.of("spam", "inadequado", "ofensivo", "ilegal");

    /** Aprova os dados se houver ao menos um campo e nenhum estiver vazio ou contiver termo proibido. */
    public boolean validar(Dados dados) {
        if (dados == null || dados.estaVazio()) {
            return false;
        }
        for (String valor : dados.valores()) {
            if (valor == null || valor.isBlank()) {
                return false;
            }
            String texto = valor.toLowerCase();
            for (String termo : TERMOS_PROIBIDOS) {
                if (texto.contains(termo)) return false;
            }
        }
        return true;
    }
}
