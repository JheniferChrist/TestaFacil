package testafacil.model;

/**
 * Perfis de acesso do TestaFácil.
 * ADMINISTRADOR - cadastra usuários e projetos;
 * ANALISTA_QA   - escreve e executa casos de teste, fecha bugs após o reteste;
 * DESENVOLVEDOR - assume e corrige os bugs.
 */
public enum Perfil {
    ADMINISTRADOR("Administrador"),
    ANALISTA_QA("Analista de QA"),
    DESENVOLVEDOR("Desenvolvedor");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
