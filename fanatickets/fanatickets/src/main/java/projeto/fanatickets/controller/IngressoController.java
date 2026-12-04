package projeto.fanatickets.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import projeto.fanatickets.model.Ingresso;
import projeto.fanatickets.model.Show;
import projeto.fanatickets.repository.IngressoRepository;
import projeto.fanatickets.repository.ShowRepository;

@Controller
@RequestMapping("/ingressos")
public class IngressoController {

    @Autowired
    private IngressoRepository ingressoRepository;

    @Autowired
    private ShowRepository showRepository;

    @GetMapping("/novo/{showId}")
    public String formularioNovoIngresso(@PathVariable Long showId, Model model) {
        Show show = showRepository.findById(showId).orElseThrow();
        
        Ingresso ingresso = new Ingresso();
        ingresso.setShow(show);

        model.addAttribute("ingresso", ingresso);
        model.addAttribute("show", show);
        model.addAttribute("listaIngressos", ingressoRepository.findByShowId(showId));
        
        return "cadastrar-ingresso";
    }

    @PostMapping("/salvar")
    public String salvarIngresso(@ModelAttribute Ingresso ingresso) {
        ingressoRepository.save(ingresso);
        return "redirect:/ingressos/novo/" + ingresso.getShow().getId();
    }
}