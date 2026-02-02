package com.todo.demo.controller;

import com.todo.demo.entity.Task;
import com.todo.demo.entity.User;
import com.todo.demo.repository.TaskRepository;
import com.todo.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/tarefas")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;



    @GetMapping
    public String listarMinhasTarefas(
            Model model,
            @AuthenticationPrincipal OidcUser oidcUser) {  // ← use OidcUser para Keycloak

        if (oidcUser == null) {
            return "redirect:/login";
        }

        String keycloakId = oidcUser.getSubject();
        String username = oidcUser.getPreferredUsername();

        // Busca ou cria usuário local sincronizado com Keycloak
        User usuario = userRepository.findByKeycloakId(keycloakId)
                .orElseGet(() -> {
                    User novo = new User();
                    novo.setKeycloakId(keycloakId);
                    novo.setUsername(username);
                    //novo.setEmail(oidcUser.getEmail());
                    return userRepository.save(novo);
                });

        List<Task> tarefas = taskRepository.findByUser(usuario);
        model.addAttribute("tarefas", tarefas);

        return "list_tasks";  // seu template de lista
    }   

    // Formulário para adicionar nova tarefa
    // Pode ser acessado diretamente ou por link na lista
    @GetMapping("/nova")
    public String mostrarFormulario(Model model) {
        model.addAttribute("novaTarefa", new Task());
        return "tarefas";  // seu template com o formulário
    }

    // Salvar nova tarefa
   /* @PostMapping
    public String salvarTarefa(
            @ModelAttribute("novaTarefa") Task tarefa,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            redirectAttributes.addFlashAttribute("erro", "Faça login para adicionar tarefas.");
            System.out.println("??????????????????????????????");
            return "redirect:/login";
        }

        
        User usuario = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        tarefa.setUser(usuario);
        taskRepository.save(tarefa);

        redirectAttributes.addFlashAttribute("mensagem", "Tarefa adicionada com sucesso!");

        return "redirect:/tarefas";  // volta para a lista
    }
*/
@PostMapping  // ← sem path = POST /tarefas
public String salvarTarefa(
        @ModelAttribute("novaTarefa") Task tarefa,
        RedirectAttributes redirectAttributes,
        @AuthenticationPrincipal OidcUser oidcUser) {

    if (oidcUser == null) {
        redirectAttributes.addFlashAttribute("erro", "Sessão expirada. Faça login novamente.");
        return "redirect:/login";
    }

    String keycloakId = oidcUser.getSubject();

    User usuario = userRepository.findByKeycloakId(keycloakId)
            .orElseThrow(() -> new RuntimeException("Usuário sincronizado não encontrado"));

    tarefa.setUser(usuario);
    taskRepository.save(tarefa);

    redirectAttributes.addFlashAttribute("mensagem", "Tarefa adicionada com sucesso!");
    return "redirect:/tarefas";
}


    // Exclusão de tarefa

@PostMapping("/delete/{id}")
public String deletarTarefa(
        @PathVariable Long id,
        RedirectAttributes redirectAttributes,
        @AuthenticationPrincipal OidcUser oidcUser) {

    if (oidcUser == null) {
        redirectAttributes.addFlashAttribute("erro", "Sessão expirada. Faça login novamente.");
        return "redirect:/login";
    }

    String keycloakId = oidcUser.getSubject();

    Task tarefa = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));

    User usuarioLogado = userRepository.findByKeycloakId(keycloakId)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

    if (!tarefa.getUser().getId().equals(usuarioLogado.getId())) {
        redirectAttributes.addFlashAttribute("erro", "Você não tem permissão para excluir esta tarefa.");
        return "redirect:/tarefas";
    }

    taskRepository.deleteById(id);

    redirectAttributes.addFlashAttribute("mensagem", "Tarefa excluída com sucesso!");
    return "redirect:/tarefas";
}
/*@DeleteMapping("/delete/{id}")
public String deletarTarefa(
        @PathVariable Long id,
        RedirectAttributes redirectAttributes,
        @AuthenticationPrincipal UserDetails userDetails) {

    if (userDetails == null) {
        redirectAttributes.addFlashAttribute("erro", "Você precisa estar logado.");
        return "redirect:/login";
    }

    Task tarefa = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));

    // Segurança: só permite deletar tarefa do próprio usuário
    User usuarioLogado = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

    if (!tarefa.getUser().getId().equals(usuarioLogado.getId())) {
        redirectAttributes.addFlashAttribute("erro", "Você não tem permissão para excluir esta tarefa.");
        return "redirect:/tarefas";
    }

    taskRepository.deleteById(id);

    redirectAttributes.addFlashAttribute("mensagem", "Tarefa excluída com sucesso!");

    return "redirect:/tarefas";
}*/
}