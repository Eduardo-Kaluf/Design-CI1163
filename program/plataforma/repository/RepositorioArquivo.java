package plataforma.repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import plataforma.domain.Aluno;
import plataforma.domain.Conteudo;
import plataforma.domain.Curso;
import plataforma.domain.Dados;
import plataforma.domain.Identificador;
import plataforma.domain.Modulo;
import plataforma.domain.Professor;

/** Repositório que persiste usuários e cursos em um arquivo local (serialização Java). */
public class RepositorioArquivo implements IRepositorioDados {
    /** Estado gravado no arquivo. */
    private static class Base implements Serializable {
        private static final long serialVersionUID = 2L;
        private final List<Aluno> usuarios = new ArrayList<>();
        private final List<Curso> cursos = new ArrayList<>();
        private int ultimoId;
    }

    private final String caminhoArquivo;
    private Base base;

    public RepositorioArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
        carregarOuInicializar();
    }

    private void carregarOuInicializar() {
        File arquivo = new File(caminhoArquivo);
        if (arquivo.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
                base = (Base) ois.readObject();
                Identificador.restaurar(base.ultimoId);
                return;
            } catch (Exception e) {
                System.out.println("[AVISO] Base local incompatível; recriando com os dados de exemplo.");
            }
        }
        base = new Base();
        popularDadosIniciais();
        persistir();
    }

    private void popularDadosIniciais() {
        Aluno demo = new Aluno("Aluno Demonstração", "aluno@ufpr.br", "Senha@1234");
        Professor prof = demo.ativarPerfilProfessor();
        prof.especialidade = "Engenharia de Software";

        Curso python = prof.criarCurso("Programação Python na Prática",
            "Entrada padrão, operadores e saída formatada.", new String[] {"Python"}, 1);
        Modulo m1 = python.criarModulo("Primeiros Passos", "Leitura e escrita no console.");
        m1.criarConteudo(Conteudo.AULA, new Dados()
            .com("titulo", "Entrada e Saída em Python")
            .com("videoURL", "https://plataforma.edu/videos/py-101.mp4")
            .com("duracao", "12:30")
            .com("transcricao", "Nesta aula usamos input() para ler dados e print() para exibir resultados.")
            .com("resumo", "Uso de input(), conversão com int() e saída com print()."));
        m1.criarConteudo(Conteudo.EXERCICIO, new Dados()
            .com("enunciado", "Leia dois inteiros (um por linha) e imprima a soma deles.")
            .com("codigoApoio", "a = int(input())\nb = int(input())\n# imprima a soma")
            .com("dificuldade", "1")
            .com("entradaTeste", "7\n5\n")
            .com("saidaEsperada", "12"));
        m1.criarConteudo(Conteudo.MATERIAL, new Dados()
            .com("nomeArquivo", "guia_rapido_python.pdf")
            .com("urlDownload", "https://plataforma.edu/materiais/guia_py.pdf")
            .com("tipoArquivo", "PDF"));

        Curso c = prof.criarCurso("Estruturas de Dados em C",
            "Ponteiros, alocação dinâmica e compilação com GCC.", new String[] {"C"}, 3);
        Modulo m2 = c.criarModulo("Fundamentos de C", "Estrutura de programas C.");
        m2.criarConteudo(Conteudo.AULA, new Dados()
            .com("titulo", "Compilando seu primeiro programa C")
            .com("videoURL", "https://plataforma.edu/videos/c-102.mp4")
            .com("duracao", "15:00")
            .com("transcricao", "Todo programa C começa pela função int main(void).")
            .com("resumo", "Estrutura básica e uso de printf."));
        m2.criarConteudo(Conteudo.AULA, new Dados()
            .com("titulo", "Aritmética de Ponteiros")
            .com("videoURL", "https://plataforma.edu/videos/c-103.mp4")
            .com("duracao", "20:00")
            .com("transcricao", "Somar um inteiro a um ponteiro avança elementos do tipo apontado.")
            .com("resumo", "Ponteiros, endereços e o operador *."));

        base.usuarios.add(demo);
        base.cursos.add(python);
        base.cursos.add(c);
    }

    private void persistir() {
        base.ultimoId = Identificador.atual();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(caminhoArquivo))) {
            oos.writeObject(base);
        } catch (IOException e) {
            System.err.println("[ERRO PERSISTÊNCIA] " + e.getMessage());
        }
    }

    @Override
    public List<Curso> listarCursos() {
        return Collections.unmodifiableList(base.cursos);
    }

    @Override
    public Curso buscarCursoPorId(int idCurso) {
        for (Curso c : base.cursos) {
            if (c.getIdCurso() == idCurso) return c;
        }
        return null;
    }

    @Override
    public void salvarCurso(Curso c) {
        base.cursos.removeIf(x -> x.getIdCurso() == c.getIdCurso() && x != c);
        if (!base.cursos.contains(c)) base.cursos.add(c);
        persistir();
    }

    @Override
    public void salvarUsuario(Aluno a) {
        base.usuarios.removeIf(x -> x.getIdDoUsuario() == a.getIdDoUsuario() && x != a);
        if (!base.usuarios.contains(a)) base.usuarios.add(a);
        persistir();
    }

    @Override
    public Aluno buscarUsuarioPorEmail(String email) {
        for (Aluno a : base.usuarios) {
            if (a.getEmail().equalsIgnoreCase(email.trim())) return a;
        }
        return null;
    }
}
