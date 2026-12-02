package testafacil.controller;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Erro de preenchimento de formulário. Guarda uma mensagem por campo,
 * para a tela marcar cada campo com erro e mostrar o resumo no topo.
 */
public class ValidacaoException extends IllegalArgumentException {

    private final Map<String, String> erros;

    public ValidacaoException(Map<String, String> erros) {
        super(String.join(" ", erros.values()));
        this.erros = Collections.unmodifiableMap(new LinkedHashMap<>(erros));
    }

    /** Campo -> mensagem, na ordem em que os campos aparecem na tela. */
    public Map<String, String> getErros() {
        return erros;
    }

    /** Junta os erros de um formulário e lança a exceção se houver algum. */
    public static class Coletor {

        private final Map<String, String> erros = new LinkedHashMap<>();

        public Coletor exigir(boolean condicaoOk, String campo, String mensagem) {
            if (!condicaoOk && !erros.containsKey(campo)) {
                erros.put(campo, mensagem);
            }
            return this;
        }

        public void lancarSeHouver() {
            if (!erros.isEmpty()) {
                throw new ValidacaoException(erros);
            }
        }
    }

    /** true se o texto está vazio ou só tem espaços. */
    static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
