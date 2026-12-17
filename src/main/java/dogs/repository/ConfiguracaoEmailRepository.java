package dogs.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dogs.model.ConfiguracaoEmail;

public interface ConfiguracaoEmailRepository extends JpaRepository<ConfiguracaoEmail, Long> {
}
