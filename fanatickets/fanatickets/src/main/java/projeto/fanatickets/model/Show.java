package projeto.fanatickets.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "tb_shows")
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String local;
    private String dataHora;
    private String descricao;
    private String imagemUrl;

    @OneToMany(mappedBy = "show", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Ingresso> ingressos;

    public Show() {}

    public Show(Long id, String nome, String local, String dataHora, String descricao, String imagemUrl) {
        this.id = id;
        this.nome = nome;
        this.local = local;
        this.dataHora = dataHora;
        this.descricao = descricao;
        this.imagemUrl = imagemUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public String getDataHora() { return dataHora; }
    public void setDataHora(String dataHora) { this.dataHora = dataHora; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl; }

    public List<Ingresso> getIngressos() { return ingressos; }
    public void setIngressos(List<Ingresso> ingressos) { this.ingressos = ingressos; }
}