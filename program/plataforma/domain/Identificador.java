package plataforma.domain;

/** Gera identificadores únicos para as entidades do domínio. */
public final class Identificador {
    private static int ultimo = 0;

    private Identificador() {
    }

    public static synchronized int proximo() {
        return ++ultimo;
    }

    public static synchronized int atual() {
        return ultimo;
    }

    /** Usado ao carregar dados persistidos, para não repetir identificadores. */
    public static synchronized void restaurar(int valor) {
        ultimo = Math.max(ultimo, valor);
    }
}
