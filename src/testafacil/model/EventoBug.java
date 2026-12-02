package testafacil.model;

import java.time.LocalDateTime;

/**
 * Item do histórico de um bug: mudança de status ou de responsável.
 * Fica na tabela evento_bug e aparece na linha do tempo da tela "Bugs".
 */
public class EventoBug {

    private int id;
    private int bugId;
    private String titulo;     // ex.: "Aberto", "Em Correção", "Responsável: Luana Dev"
    private String detalhe;    // ex.: "reteste falhou", "CT-007 falhou"
    private Usuario usuario;
    private LocalDateTime dataHora;

    public EventoBug() {
        this.dataHora = LocalDateTime.now();
    }

    public EventoBug(int bugId, String titulo, String detalhe, Usuario usuario) {
        this();
        this.bugId = bugId;
        this.titulo = titulo;
        this.detalhe = detalhe;
        this.usuario = usuario;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBugId() { return bugId; }
    public void setBugId(int bugId) { this.bugId = bugId; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDetalhe() { return detalhe; }
    public void setDetalhe(String detalhe) { this.detalhe = detalhe; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
