package projeto.fanatickets.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import projeto.fanatickets.repository.ShowRepository;

@Controller
public class HomeController {

    @Autowired
    private ShowRepository showRepository;

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        model.addAttribute("shows", showRepository.findAll());
        model.addAttribute("usuarioLogado", session.getAttribute("usuarioLogado"));
        return "index";
    }
}