package dogs.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import dogs.model.Filamento;
import dogs.model.Material;

public interface FilamentoRepository extends JpaRepository<Filamento, Long> {

	List<Filamento> findAllByOrderByMaterialAscCorAsc();

	List<Filamento> findAllByMaterialOrderByRestanteGramasDesc(Material material);
}
