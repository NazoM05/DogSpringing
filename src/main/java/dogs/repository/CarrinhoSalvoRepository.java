package dogs.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dogs.model.CarrinhoSalvo;

public interface CarrinhoSalvoRepository extends JpaRepository<CarrinhoSalvo, Long> {
}
