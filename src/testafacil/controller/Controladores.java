package testafacil.controller;

/**
 * Ponto único de acesso aos controllers usados pelas telas.
 * Os controllers não guardam dados (tudo fica no MySQL), por isso uma instância de cada basta.
 */
public final class Controladores {

    private static final Controladores INSTANCIA = new Controladores();

    private final UsuarioController usuarios = new UsuarioController();
    private final ProjetoController projetos = new ProjetoController();
    private final BugController bugs = new BugController();
    private final TesteController testes = new TesteController(bugs);

    private Controladores() {
    }

    public static Controladores get() {
        return INSTANCIA;
    }

    public UsuarioController usuarios() { return usuarios; }

    public ProjetoController projetos() { return projetos; }

    public BugController bugs() { return bugs; }

    public TesteController testes() { return testes; }
}
