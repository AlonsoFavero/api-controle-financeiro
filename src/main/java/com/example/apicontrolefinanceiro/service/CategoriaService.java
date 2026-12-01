
package com.example.apicontrolefinanceiro.service;

import com.example.apicontrolefinanceiro.model.Categoria;
import com.example.apicontrolefinanceiro.model.Despesa;
import com.example.apicontrolefinanceiro.model.Usuario;
import com.example.apicontrolefinanceiro.repository.CategoriaRepository;
import com.example.apicontrolefinanceiro.repository.DespesaRepository;
import com.example.apicontrolefinanceiro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final DespesaRepository despesaRepository;
    private final UsuarioRepository usuarioRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            DespesaRepository despesaRepository,
                            UsuarioRepository usuarioRepository) {
        this.categoriaRepository = categoriaRepository;
        this.despesaRepository = despesaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findByUsuarioId(buscarUsuarioAutenticado().getId());
    }

    public Categoria salvar(Categoria categoria) {
        categoria.setUsuario(buscarUsuarioAutenticado());
        return categoriaRepository.save(categoria);
    }

    public Categoria buscarPorId(Long id) {
        return buscarCategoriaDoUsuario(id);
    }

    public Categoria atualizar(Long id, String nome) {
        Categoria categoria = buscarCategoriaDoUsuario(id);
        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    public void excluir(Long id) {
        Usuario usuario = buscarUsuarioAutenticado();
        Categoria categoria = buscarCategoriaDoUsuario(id);

        List<Despesa> despesas =
                despesaRepository.findByCategoriaIdAndUsuarioId(id, usuario.getId());

        if (!despesas.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "categoria possui despesas vinculadas"
            );
        }

        categoriaRepository.delete(categoria);
    }

    private Categoria buscarCategoriaDoUsuario(Long id) {
        return categoriaRepository.findByIdAndUsuarioId(
                id,
                buscarUsuarioAutenticado().getId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Categoria não encontrada"
        ));
    }

    private Usuario buscarUsuarioAutenticado() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));
    }
}
