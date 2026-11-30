package plataforma.domain;

import java.io.Serializable;
import java.time.Duration;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Tipo de dado (<<dataType>>) com os campos informados para criar ou editar um conteúdo. */
public class Dados implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, String> campos = new LinkedHashMap<>();

    public Dados com(String campo, String valor) {
        campos.put(campo, valor);
        return this;
    }

    public boolean tem(String campo) {
        return campos.containsKey(campo);
    }

    public String get(String campo) {
        return campos.get(campo);
    }

    public Collection<String> valores() {
        return campos.values();
    }

    public boolean estaVazio() {
        return campos.isEmpty();
    }

    public int getInteiro(String campo) {
        try {
            return Integer.parseInt(get(campo).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo '" + campo + "' deve ser um número inteiro.");
        }
    }

    /** Lê um tempo nos formatos "mm:ss" ou "hh:mm:ss". */
    public Duration getTempo(String campo) {
        return lerTempo(get(campo));
    }

    public static Duration lerTempo(String texto) {
        String[] partes = texto.trim().split(":");
        try {
            long segundos = 0;
            for (String parte : partes) {
                segundos = segundos * 60 + Long.parseLong(parte.trim());
            }
            if (partes.length < 2 || partes.length > 3) {
                throw new NumberFormatException();
            }
            return Duration.ofSeconds(segundos);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Tempo inválido: '" + texto + "' (use mm:ss ou hh:mm:ss).");
        }
    }

    public static String formatarTempo(Duration tempo) {
        long s = tempo.getSeconds();
        return s >= 3600 ? String.format("%d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
                         : String.format("%02d:%02d", s / 60, s % 60);
    }
}
