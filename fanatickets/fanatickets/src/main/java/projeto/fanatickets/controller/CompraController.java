package projeto.fanatickets.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import projeto.fanatickets.model.Compra;
import projeto.fanatickets.model.Ingresso;
import projeto.fanatickets.model.ItemCompra;
import projeto.fanatickets.model.Usuario;
import projeto.fanatickets.repository.CompraRepository;
import projeto.fanatickets.repository.IngressoRepository;
import projeto.fanatickets.repository.ItemCompraRepository;
import projeto.fanatickets.repository.ShowRepository;

@Controller
@RequestMapping("/compras")
public class CompraController {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private IngressoRepository ingressoRepository;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private ItemCompraRepository itemCompraRepository;

    @GetMapping("/comprar/{showId}")
    public String detalheShowComprar(@PathVariable Long showId, Model model, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        
        // TRAVA: Se não estiver logado, manda para a tela de login
        if (usuarioLogado == null) {
            return "redirect:/usuarios/login";
        }

        model.addAttribute("show", showRepository.findById(showId).orElseThrow());
        model.addAttribute("ingressos", ingressoRepository.findByShowId(showId));
        model.addAttribute("usuarioLogado", usuarioLogado);
        return "comprar-ingresso";
    }

    @PostMapping("/finalizar")
    public String finalizarCompra(@RequestParam Long ingressoId, 
                                  @RequestParam Integer quantidade, 
                                  @RequestParam String formaPagamento,
                                  HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");

        // TRAVA: Impede finalizar compra sem conta logada
        if (usuarioLogado == null) {
            return "redirect:/usuarios/login";
        }

        Ingresso ingresso = ingressoRepository.findById(ingressoId).orElseThrow();

        if (ingresso.getQuantidadeDisponivel() >= quantidade) {
            ingresso.setQuantidadeDisponivel(ingresso.getQuantidadeDisponivel() - quantidade);
            ingressoRepository.save(ingresso);

            Double valorTotal = ingresso.getPreco() * quantidade;
            Compra compra = new Compra(null, valorTotal, formaPagamento, usuarioLogado);
            compra = compraRepository.save(compra);

            ItemCompra item = new ItemCompra(null, quantidade, ingresso.getPreco(), compra, ingresso);
            itemCompraRepository.save(item);

            return "redirect:/compras/sucesso/" + compra.getId();
        }

        return "redirect:/compras/comprar/" + ingresso.getShow().getId() + "?erro=estoque";
    }

    @GetMapping("/sucesso/{compraId}")
    public String sucessoCompra(@PathVariable Long compraId, Model model, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/usuarios/login";
        }

        Compra compra = compraRepository.findById(compraId).orElseThrow();
        model.addAttribute("compra", compra);
        model.addAttribute("usuarioLogado", usuarioLogado);
        return "sucesso-compra";
    }

    @GetMapping("/meus-ingressos")
    public String meusIngressos(HttpSession session, Model model) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/usuarios/login";
        }

        model.addAttribute("compras", compraRepository.findByUsuarioId(usuarioLogado.getId()));
        model.addAttribute("usuarioLogado", usuarioLogado);
        return "meus-ingressos";
    }

    @GetMapping("/cancelar/{compraId}")
    public String cancelarCompra(@PathVariable Long compraId, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/usuarios/login";
        }

        Compra compra = compraRepository.findById(compraId).orElse(null);
        if (compra != null && compra.getUsuario() != null && compra.getUsuario().getId().equals(usuarioLogado.getId())) {
            if (compra.getItens() != null) {
                for (ItemCompra item : compra.getItens()) {
                    Ingresso ingresso = item.getIngresso();
                    if (ingresso != null) {
                        ingresso.setQuantidadeDisponivel(ingresso.getQuantidadeDisponivel() + item.getQuantidade());
                        ingressoRepository.save(ingresso);
                    }
                }
            }
            compraRepository.delete(compra);
        }

        return "redirect:/compras/meus-ingressos?sucesso=cancelado";
    }
}