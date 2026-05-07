package com.mariaeduarda.petshop.controllers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mariaeduarda.petshop.dto.ProdutoDTO;
import com.mariaeduarda.petshop.entities.Categoria;
import com.mariaeduarda.petshop.entities.Produto;
import com.mariaeduarda.petshop.repositories.CategoriaRepository;
import com.mariaeduarda.petshop.repositories.ProdutoRepository;
import com.mariaeduarda.petshop.services.ProdutoService;

@RestController
@RequestMapping("/produtos")
@CrossOrigin(origins = "*")
public class ProdutoController {

    @Autowired
    private ProdutoService service;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    // LISTAR TODOS
    @GetMapping
    public ResponseEntity<List<Produto>> listar() {
        List<Produto> lista = service.listarTodos();
        return ResponseEntity.ok(lista);
    }

    // BUSCAR POR ID
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {

        Produto produto = service.buscarPorId(id);

        if (produto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Produto não encontrado!");
        }

        return ResponseEntity.ok(produto);
    }

    // CRIAR PRODUTO
    @PostMapping
    public ResponseEntity<?> criarProduto(@RequestBody ProdutoDTO dto) {

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElse(null);

        if (categoria == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Categoria não encontrada!");
        }

        Produto produto = new Produto();

        copiarDtoParaEntidade(dto, produto, categoria);

        produto.setAtivo(true);

        Produto novoProduto = produtoRepository.save(produto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(novoProduto);
    }

    // CRIAR VÁRIOS PRODUTOS
    @PostMapping("/bulk")
    public ResponseEntity<List<Produto>> criarProdutos(@RequestBody List<ProdutoDTO> dtos) {

        List<Produto> produtos = new ArrayList<>();

        for (ProdutoDTO dto : dtos) {

            Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                    .orElse(null);

            if (categoria != null) {

                Produto produto = new Produto();

                copiarDtoParaEntidade(dto, produto, categoria);

                produto.setAtivo(true);

                produtos.add(produto);
            }
        }

        List<Produto> produtosSalvos = produtoRepository.saveAll(produtos);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(produtosSalvos);
    }

    // ATUALIZAR
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Integer id,
            @RequestBody ProdutoDTO dto) {

        Produto existente = service.buscarPorId(id);

        if (existente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Produto não encontrado!");
        }

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElse(null);

        if (categoria == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Categoria não encontrada!");
        }

        copiarDtoParaEntidade(dto, existente, categoria);

        Produto atualizado = produtoRepository.save(existente);

        return ResponseEntity.ok(atualizado);
    }

    // EXCLUIR
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {

        Produto produto = service.buscarPorId(id);

        if (produto == null) {
            return ResponseEntity.notFound().build();
        }

        service.excluir(id);

        return ResponseEntity.noContent().build();
    }

    // BUSCAR POR CATEGORIA
    @GetMapping("/categoria/{idCategoria}")
    public ResponseEntity<List<Produto>> getProdutosByCategoria(
            @PathVariable Integer idCategoria) {

        List<Produto> produtos = service.getProdutosPorCategoria(idCategoria);

        return ResponseEntity.ok(produtos);
    }

    // MÉTODO AUXILIAR
    private void copiarDtoParaEntidade(
            ProdutoDTO dto,
            Produto entidade,
            Categoria categoria) {

        entidade.setNome(dto.getNome());
        entidade.setDescricao(dto.getDescricao());
        entidade.setPreco(dto.getPreco());
        entidade.setPrecoDesconto(dto.getPrecoDesconto());
        entidade.setImagem(dto.getImagem());
        entidade.setQtdEstoque(dto.getQtdEstoque());
        entidade.setAtivo(true);
        entidade.setCategoria(categoria);
    }
}