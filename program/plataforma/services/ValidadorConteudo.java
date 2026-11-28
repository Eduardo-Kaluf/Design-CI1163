package plataforma.services;

import java.util.Arrays;
import java.util.List;

import plataforma.exceptions.RegraNegocioException;

public class ValidadorConteudo {
    private static final List<String> TERMOS_PROIBIDOS = Arrays.asList("spam", "inadequado", "ofensivo", "ilegal");

    public void validar(String texto) throws RegraNegocioException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new RegraNegocioException("E1 / RN02: O conteúdo não pode estar vazio.");
        }
        String lower = texto.toLowerCase();
        for (String termo : TERMOS_PROIBIDOS) {
            if (lower.contains(termo)) {
                throw new RegraNegocioException("E1 / RN02: Conteúdo bloqueado pela validação automática.");
            }
        }
    }
}
