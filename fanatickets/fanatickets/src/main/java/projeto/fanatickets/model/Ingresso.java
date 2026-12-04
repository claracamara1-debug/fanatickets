package projeto.fanatickets.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "tb_ingressos")
public class Ingresso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipo;
    private Double preco;
    private Integer quantidadeDisponivel;

    @ManyToOne
    @JoinColumn(name = "show_id")
    private Show show;

    @OneToMany(mappedBy = "ingresso")
    private List<ItemCompra> itensCompra;

    public Ingresso() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    public Integer getQuantidadeDisponivel() { return quantidadeDisponivel; }
    public void setQuantidadeDisponivel(Integer quantidadeDisponivel) { this.quantidadeDisponivel = quantidadeDisponivel; }

    public Show getShow() { return show; }
    public void setShow(Show show) { this.show = show; }

    public List<ItemCompra> getItensCompra() { return itensCompra; }
    public void setItensCompra(List<ItemCompra> itensCompra) { this.itensCompra = itensCompra; }
}