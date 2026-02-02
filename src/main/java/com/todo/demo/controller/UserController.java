package com.todo.demo.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.todo.demo.entity.User;
import com.todo.demo.repository.UserRepository;

@Controller
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;   // BCryptPasswordEncoder

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String mostrarFormularioCadastro(Model model) {
        model.addAttribute("novoUsuario", new User());
        return "register";
    }

    @PostMapping("/register")
    public String cadastrarUsuario(
            @ModelAttribute("novoUsuario") User usuario,
            RedirectAttributes redirectAttributes) {

        // Validações básicas
        if (usuario.getUsername() == null || usuario.getUsername().trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Nome de usuário é obrigatório.");
            return "redirect:/register";
        }

        if (usuario.getPassword() == null || usuario.getPassword().length() < 6) {
            redirectAttributes.addFlashAttribute("mensagemErro", "A senha deve ter pelo menos 6 caracteres.");
            return "redirect:/register";
        }

        // Verifica se já existe
        if (userRepository.findByUsername(usuario.getUsername()).isPresent()) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Este nome de usuário já está em uso.");
            return "redirect:/register";
        }

        // Criptografa a senha ANTES de salvar
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setEnabled(true); // ou false se quiser confirmação por email depois

        userRepository.save(usuario);

        redirectAttributes.addFlashAttribute("mensagemSucesso", "Usuário cadastrado com sucesso");
        return "redirect:/login";
    }
}