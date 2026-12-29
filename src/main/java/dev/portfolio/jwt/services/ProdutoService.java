package dev.portfolio.jwt.services;

import dev.portfolio.jwt.dto.produtos.ProdutosRequestDTO;
import dev.portfolio.jwt.dto.produtos.ProdutosResponseDTO;
import dev.portfolio.jwt.dto.produtos.ProdutosUpdateDTO;
import dev.portfolio.jwt.exceptions.ProdutoNaoEncontradoException;
import dev.portfolio.jwt.mapper.ProdutosMapper;
import dev.portfolio.jwt.model.Produtos;
import dev.portfolio.jwt.repositories.ProdutosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutosRepository repository;

    public ProdutoService(ProdutosRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ProdutosResponseDTO criar(ProdutosRequestDTO dto) {
        Produtos produtos = new Produtos();

        produtos.setNome(dto.nome());
        produtos.setPreco(dto.preco());
        produtos.setQuantidade(dto.quantidade());

        return ProdutosMapper.toDTO(repository.save(produtos));
    }

    @Transactional(readOnly = true)
    public Produtos buscarEntidade(Long id){
        return repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException("Produto não encontrado com esse id: " + id));
    }

    @Transactional(readOnly = true)
    public ProdutosResponseDTO buscarPorId(Long id){
        return ProdutosMapper.toDTO(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<ProdutosResponseDTO> listar(){
        return repository.findAll()
                .stream()
                .map(ProdutosMapper::toDTO)
                .toList();
    }

    @Transactional
    public ProdutosResponseDTO atualizar(Long id, ProdutosUpdateDTO dto){
        Produtos produtos = buscarEntidade(id);

        produtos.setNome(dto.nome());
        produtos.setPreco(dto.preco());
        produtos.setQuantidade(dto.quantidade());
        produtos.setImagemUrl(dto.imagemUrl());

        return ProdutosMapper.toDTO(produtos);
    }

    @Transactional
    public void deletar(Long id){
        Produtos produtos = buscarEntidade(id);
        repository.delete(produtos);
    }
}
