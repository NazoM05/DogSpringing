package dogs.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import dogs.model.Categoria;
import dogs.model.Genero;
import dogs.model.Produto;


public interface ProdutoRepository extends JpaRepository<Produto, Long> {

	long countByStatusTrue();
	Optional<Produto> findByNome(String nome);

	/** Variações de cor de uma peça: produtos ativos cujo nome começa com o nome-base (ex.: "Case Commander +100 "). */
	List<Produto> findByStatusTrueAndNomeStartingWithOrderByIdAsc(String prefixo);

	List<Produto> findAllByNomeContainingIgnoreCase(String termoPesquisa);

	/**
	 * Catálogo da loja com filtros combináveis: cada parâmetro nulo significa "sem esse filtro".
	 * Só produtos ativos (status = true) aparecem na vitrine; inativos ficam só no admin.
	 * DogPrinting: colecao nulo = vitrine inteira (as coleções são recortes temáticos do mesmo catálogo).
	 * Gênero usa dois valores (g1 ou g2) para o Unissex aparecer tanto em Masculino quanto em Feminino.
	 * Paginado: a ordem vem do Sort do Pageable (sempre termina em id, para as páginas não se embaralharem).
	 */
	@Query(value = """
			select p from Produto p
			where (cast(:termo as String) is null or lower(p.nome) like lower(concat('%', cast(:termo as String), '%')))
			  and (:todasCategorias = true or p.categoria in :categorias)
			  and (:g1 is null or p.genero = :g1 or p.genero = :g2)
			  and p.status = true
			  and p.outlet = :outlet
			  and (:colecao is null or p.colecao = :colecao)
			""", countQuery = """
			select count(p) from Produto p
			where (cast(:termo as String) is null or lower(p.nome) like lower(concat('%', cast(:termo as String), '%')))
			  and (:todasCategorias = true or p.categoria in :categorias)
			  and (:g1 is null or p.genero = :g1 or p.genero = :g2)
			  and p.status = true
			  and p.outlet = :outlet
			  and (:colecao is null or p.colecao = :colecao)
			""")
	Page<Produto> filtrar(@Param("termo") String termo, @Param("categorias") java.util.Collection<Categoria> categorias,
			@Param("g1") Genero g1, @Param("g2") Genero g2, @Param("outlet") boolean outlet,
			@Param("colecao") String colecao, @Param("todasCategorias") boolean todasCategorias, Pageable pageable);

	/**
	 * Busca da vitrine principal: procura em TODOS os produtos ativos (coleções e Outlet inclusive), para quem digita
	 * "suporte" na home achar também os do Outlet. Os filtros de categoria e gênero continuam valendo.
	 */
	@Query(value = """
			select p from Produto p
			where lower(p.nome) like lower(concat('%', cast(:termo as String), '%'))
			  and (:todasCategorias = true or p.categoria in :categorias)
			  and (:g1 is null or p.genero = :g1 or p.genero = :g2)
			  and p.status = true
			""", countQuery = """
			select count(p) from Produto p
			where lower(p.nome) like lower(concat('%', cast(:termo as String), '%'))
			  and (:todasCategorias = true or p.categoria in :categorias)
			  and (:g1 is null or p.genero = :g1 or p.genero = :g2)
			  and p.status = true
			""")
	Page<Produto> buscarEmTudo(@Param("termo") String termo, @Param("categorias") java.util.Collection<Categoria> categorias,
			@Param("g1") Genero g1, @Param("g2") Genero g2, @Param("todasCategorias") boolean todasCategorias,
			Pageable pageable);

	/** Nomes dos produtos ativos (base da correção de digitação da busca). */
	/** Novidades da home: ativos fora do Outlet, do cadastro mais recente para o mais antigo (sem data vai para o fim). */
	@Query("""
			select p from Produto p
			where p.status = true and (p.outlet = false or p.outlet is null)
			order by p.criadoEm desc nulls last, p.id desc
			""")
	List<Produto> maisRecentes(org.springframework.data.domain.Pageable pagina);

	@Query("select p.nome from Produto p where p.status = true")
	List<String> nomesAtivos();

	/** Candidatos a "Complete o look": ativos, fora do Outlet, da mesma coleção (ou do catálogo normal), sem o próprio. */
	@Query("""
			select p from Produto p
			where p.status = true and p.outlet = false and p.id <> :id
			  and ((:colecao is null and p.colecao is null) or p.colecao = :colecao)
			""")
	List<Produto> candidatosSugestao(@Param("colecao") String colecao, @Param("id") Long id);

	// UPDATE direto: não dispara @PreUpdate, então "atualizadoEm" não muda a cada visita à página.
	@Modifying(clearAutomatically = true)
	@Query("update Produto p set p.visualizacoes = coalesce(p.visualizacoes, 0) + 1 where p.id = :id")
	int incrementarVisualizacoes(@Param("id") Long id);

	/**
	 * Carrega o produto travando a linha até o fim da transação. Usado na finalização da compra:
	 * duas pessoas comprando o último item ao mesmo tempo não conseguem baixar o mesmo estoque.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Produto p where p.id = :id")
	Optional<Produto> buscarParaAtualizar(@Param("id") Long id);
}
