package projeto.fanatickets.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import projeto.fanatickets.model.*;
import projeto.fanatickets.repository.*;

import java.nio.file.*;
import java.util.UUID;

@Controller
@RequestMapping("/shows")
public class ShowController {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private ItemCompraRepository itemCompraRepository;

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    @GetMapping("/novo")
    public String novoShow(Model model, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado == null || logado.getPerfil().equals("CLIENTE")) return "redirect:/";
        model.addAttribute("show", new Show());
        model.addAttribute("usuarioLogado", logado);
        return "cadastrar-show";
    }

    @GetMapping("/editar/{id}")
    public String editarShow(@PathVariable Long id, Model model, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado == null || logado.getPerfil().equals("CLIENTE")) return "redirect:/";
        model.addAttribute("show", showRepository.findById(id).orElseThrow());
        model.addAttribute("usuarioLogado", logado);
        return "cadastrar-show";
    }

    @PostMapping("/salvar")
    public String salvarShow(@ModelAttribute Show show,
                             @RequestParam(value = "imagemFile", required = false) MultipartFile imagemFile,
                             HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado == null || logado.getPerfil().equals("CLIENTE")) return "redirect:/";

        try {
            if (imagemFile != null && !imagemFile.isEmpty()) {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
                String nomeArquivo = UUID.randomUUID() + "_" + imagemFile.getOriginalFilename();
                Files.copy(imagemFile.getInputStream(), uploadPath.resolve(nomeArquivo), StandardCopyOption.REPLACE_EXISTING);
                show.setImagemUrl("/uploads/" + nomeArquivo);
            } else if (show.getId() != null) {
                Show existente = showRepository.findById(show.getId()).orElse(null);
                if (existente != null) show.setImagemUrl(existente.getImagemUrl());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        showRepository.save(show);
        return "redirect:/";
    }

    @GetMapping("/deletar/{id}")
    public String deletarShow(@PathVariable Long id, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado == null || logado.getPerfil().equals("CLIENTE")) return "redirect:/";

        Show show = showRepository.findById(id).orElse(null);
        if (show != null) {
            if (show.getIngressos() != null) {
                for (Ingresso ingresso : show.getIngressos()) {
                    if (ingresso.getItensCompra() != null) {
                        for (ItemCompra item : ingresso.getItensCompra()) {
                            Compra compra = item.getCompra();
                            if (compra != null) {
                                compra.setStatus("ESTORNADA (Show Cancelado)");
                                compraRepository.save(compra);
                            }
                            item.setIngresso(null);
                            itemCompraRepository.save(item);
                        }
                    }
                }
            }
            showRepository.delete(show);
        }
        return "redirect:/";
    }
}