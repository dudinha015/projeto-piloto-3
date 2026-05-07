package com.mariaeduarda.petshop.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mariaeduarda.petshop.entities.Produto;
import com.mariaeduarda.petshop.repositories.ProdutoRepository;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository repository;

    // SALVAR
    public Produto salvar(Produto produto) {
        return repository.save(produto);
    }

    // LISTAR TODOS
    public List<Produto> listarTodos() {
        return repository.findAll();
    }

    // BUSCAR POR ID
    public Produto buscarPorId(Integer id) {
        return repository.findById(id).orElse(null);
    }

    // ATUALIZAR
    public Produto atualizar(Integer id, Produto produtoAtualizado) {

        Produto produtoExistente = repository.findById(id).orElse(null);

        if (produtoExistente == null) {
            return null;
        }

        produtoExistente.setNome(produtoAtualizado.getNome());
        produtoExistente.setDescricao(produtoAtualizado.getDescricao());
        produtoExistente.setPreco(produtoAtualizado.getPreco());
        produtoExistente.setPrecoDesconto(produtoAtualizado.getPrecoDesconto());
        produtoExistente.setImagem(produtoAtualizado.getImagem());
        produtoExistente.setQtdEstoque(produtoAtualizado.getQtdEstoque());
        produtoExistente.setAtivo(produtoAtualizado.getAtivo());
        produtoExistente.setCategoria(produtoAtualizado.getCategoria());

        return repository.save(produtoExistente);
    }

    // EXCLUIR
    public void excluir(Integer id) {
        repository.deleteById(id);
    }

    // BUSCAR POR CATEGORIA
    public List<Produto> getProdutosPorCategoria(Integer idCategoria) {
        return repository.findByCategoriaIdAndAtivoTrue(idCategoria);
    }
}