package projeto.fanatickets.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import projeto.fanatickets.model.Usuario;
import projeto.fanatickets.repository.UsuarioRepository;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/login")
    public String loginForm() { return "login"; }

    @PostMapping("/autenticar")
    public String autenticar(@RequestParam String email, @RequestParam String senha, HttpSession session, Model model) {
        Usuario usuario = usuarioRepository.findByEmailAndSenha(email, senha);
        if (usuario != null) {
            session.setAttribute("usuarioLogado", usuario);
            return "redirect:/";
        }
        model.addAttribute("erro", "E-mail ou palavra-passe inválidos!");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/novo")
    public String novoUsuario(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "cadastrar-usuario";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Usuario usuario) {
        if (usuario.getPerfil() == null || usuario.getPerfil().isEmpty()) {
            usuario.setPerfil("CLIENTE");
        }
        usuarioRepository.save(usuario);
        return "redirect:/usuarios/login";
    }

    @GetMapping("/esqueci-senha")
    public String esqueciSenhaForm() { return "esqueci-senha"; }

    @PostMapping("/esqueci-senha")
    public String redefinirSenha(@RequestParam String email, @RequestParam String novaSenha, Model model) {
        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario == null) {
            model.addAttribute("erro", "E-mail não encontrado!");
            return "esqueci-senha";
        }
        usuario.setSenha(novaSenha);
        usuarioRepository.save(usuario);
        return "redirect:/usuarios/login?sucesso=true";
    }

    @GetMapping("/listar")
    public String listar(Model model, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado == null || !logado.getPerfil().equals("ADMIN")) return "redirect:/";
        model.addAttribute("usuarios", usuarioRepository.findAll());
        model.addAttribute("usuarioLogado", logado);
        return "listar-usuarios";
    }

    @GetMapping("/deletar/{id}")
    public String deletar(@PathVariable Long id, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado != null && logado.getPerfil().equals("ADMIN")) {
            usuarioRepository.deleteById(id);
        }
        return "redirect:/usuarios/listar";
    }
}