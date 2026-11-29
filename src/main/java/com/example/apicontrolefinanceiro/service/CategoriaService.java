package com.example.apicontrolefinanceiro.service;

import com.example.apicontrolefinanceiro.model.Categoria;
import com.example.apicontrolefinanceiro.model.Despesa;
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

    public CategoriaService(CategoriaRepository categoriaRepository, DespesaRepository despesaRepository, UsuarioRepository usuarioRepository) {

        this.categoriaRepository = categoriaRepository;
        this.despesaRepository = despesaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Categoria> listar(){

        return categoriaRepository.findAll();
    }

    public Categoria salvar(Categoria categoria){

        return categoriaRepository.save(categoria);
    }

    public Categoria buscarPorId(Long id){

        return categoriaRepository.findById(id).orElseThrow();
    }

    public Categoria atualizar(Long id, String nome){

        Categoria categoria = buscarPorId(id);
        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    public void excluir(Long id){

        Long usuarioId = usuarioRepository.findByEmail(
                SecurityContextHolder.getContext().getAuthentication().getName()
        ).orElseThrow().getId();

        Categoria categoria = buscarPorId(id);
       List<Despesa> despesas = despesaRepository.findByCategoriaIdAndUsuarioId(id, usuarioId);

        if(!despesas.isEmpty()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "categoria possui despesas vinculadas");
        }
         categoriaRepository.delete(categoria);
    }
}
