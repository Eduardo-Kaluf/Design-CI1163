package plataforma.repository;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import plataforma.domain.*;

public class RepositorioArquivo implements IRepositorioDados, Serializable {
    private static final long serialVersionUID = 1L;

    private transient String caminhoArquivo;
    private List<Aluno> usuarios;
    private List<Curso> cursos;
    private List<Certificado> certificados;

    public RepositorioArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
        this.usuarios = new ArrayList<>();
        this.cursos = new ArrayList<>();
        this.certificados = new ArrayList<>();
        carregarOuInicializar();
    }

    private void carregarOuInicializar() {
        File arquivo = new File(caminhoArquivo);
        if (arquivo.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
                RepositorioArquivo carregado = (RepositorioArquivo) ois.readObject();
                this.usuarios = carregado.usuarios;
                this.cursos = carregado.cursos;
                this.certificados = carregado.certificados;
                return;
            } catch (Exception e) {
                System.out.println("[AVISO] Reinicializando base local: " + e.getMessage());
            }
        }
        popularDadosIniciais();
        persistir();
    }

    private void popularDadosIniciais() {
        Aluno demo = new Aluno(1, "Aluno Demonstracao", "aluno@ufpr.br", "Senha@1234", LocalDate.now(), 21);
        demo.promoverAProfessor("Engenharia de Software", "Monitor de Computação - UFPR");
        usuarios.add(demo);

        // Curso 1: Permite completar 100% rapidamente e testar emissão de certificado
        Curso c1 = new Curso(
            1, 1,
            "Programação Python na Prática",
            "Fundamentos de entrada padrão, operadores e saída formatada.",
            Arrays.asList("Python"),
            1,
            "8h"
        );
        Modulo m1 = new Modulo(1, "Primeiros Passos", 1, "Leitura e escrita no console.");
        m1.adicionarAula(new Aula(
            101,
            "Entrada e Saída em Python",
            "https://plataforma.edu/videos/py-101.mp4",
            "12:30",
            "Nesta aula utilizamos input() para ler dados e print() para exibir resultados...",
            "Uso de input(), conversão com int() e saída com print().",
            true
        ));
        m1.adicionarExercicio(new Exercicio(
            201,
            "Leia dois inteiros (um por linha) e imprima a soma deles.",
            "a = int(input())\nb = int(input())\n# imprima a soma",
            1,
            "7\n5\n",
            "12"
        ));
        m1.adicionarMaterial(new MaterialDeApoio(
            301, "guia_rapido_python.pdf", "https://plataforma.edu/materiais/guia_py.pdf", "PDF"
        ));
        c1.adicionarModulo(m1);

        // Curso 2: Possui aula indisponível (E2) e bloqueio de certificado incompleto (E1)
        Curso c2 = new Curso(
            2, 1,
            "Estruturas de Dados em C",
            "Ponteiros, alocação dinâmica e compilação com GCC.",
            Arrays.asList("C"),
            3,
            "20h"
        );
        Modulo m2 = new Modulo(2, "Fundamentos de C", 1, "Estrutura de programas C.");
        m2.adicionarAula(new Aula(
            102,
            "Compilando seu primeiro programa C",
            "https://plataforma.edu/videos/c-102.mp4",
            "15:00",
            "Todo programa C começa pela função int main(void)...",
            "Estrutura básica e uso de printf.",
            true
        ));
        m2.adicionarAula(new Aula(
            103,
            "Aritmética de Ponteiros (Em gravação)",
            "",
            "20:00",
            "",
            "Conteúdo indisponível temporariamente.",
            false
        ));
        c2.adicionarModulo(m2);

        cursos.add(c1);
        cursos.add(c2);
    }

    @Override
    public void persistir() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(caminhoArquivo))) {
            oos.writeObject(this);
        } catch (IOException e) {
            System.err.println("[ERRO PERSISTÊNCIA] " + e.getMessage());
        }
    }

    @Override
    public List<Aluno> listarUsuarios() {
        return usuarios;
    }

    @Override
    public Aluno buscarUsuarioPorEmail(String email) {
        for (Aluno a : usuarios) {
            if (a.getEmail().equalsIgnoreCase(email.trim())) {
                return a;
            }
        }
        return null;
    }

    @Override
    public void salvarUsuario(Aluno aluno) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getIdDoUsuario() == aluno.getIdDoUsuario()) {
                usuarios.set(i, aluno);
                persistir();
                return;
            }
        }
        usuarios.add(aluno);
        persistir();
    }

    @Override
    public List<Curso> listarCursos() {
        return cursos;
    }

    @Override
    public Curso buscarCursoPorId(int idCurso) {
        for (Curso c : cursos) {
            if (c.getIdCurso() == idCurso) {
                return c;
            }
        }
        return null;
    }

    @Override
    public void salvarCurso(Curso curso) {
        for (int i = 0; i < cursos.size(); i++) {
            if (cursos.get(i).getIdCurso() == curso.getIdCurso()) {
                cursos.set(i, curso);
                persistir();
                return;
            }
        }
        cursos.add(curso);
        persistir();
    }

    @Override
    public List<Certificado> listarCertificados() {
        return certificados;
    }

    @Override
    public Certificado buscarCertificadoPorToken(String token) {
        for (Certificado c : certificados) {
            if (c.getTokenValidacao().equalsIgnoreCase(token.trim())) {
                return c;
            }
        }
        return null;
    }

    @Override
    public void salvarCertificado(Certificado certificado) {
        certificados.add(certificado);
        persistir();
    }
}
