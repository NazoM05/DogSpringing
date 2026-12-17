package dogs.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

/** Carretel de filamento em estoque: material + cor, quanto pesava cheio e quanto ainda resta (em gramas). */
@Entity
@Getter
@Setter
public class Filamento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(length = 10, nullable = false)
	private Material material;

	// Mesmo nome de cor usado nos produtos ("Preto", "Azul"...): é por ele que a baixa acha o carretel
	@Column(length = 50, nullable = false)
	private String cor;

	@Column(length = 60)
	private String marca;

	@Column(nullable = false)
	private Integer pesoCarretelGramas = 1000;

	@Column(nullable = false)
	private Integer restanteGramas = 1000;

	// Abaixo disso o carretel aparece como "Acabando" no painel
	@Column(nullable = false)
	private Integer minimoGramas = 200;

	private LocalDateTime atualizadoEm;

	@PrePersist
	@PreUpdate
	void aoSalvar() {
		atualizadoEm = LocalDateTime.now();
	}

	@Transient
	public int getPercentual() {
		if (pesoCarretelGramas == null || pesoCarretelGramas <= 0 || restanteGramas == null) return 0;
		return (int) Math.max(0, Math.min(100, Math.round(restanteGramas * 100.0 / pesoCarretelGramas)));
	}

	@Transient
	public boolean isAcabando() {
		return restanteGramas != null && minimoGramas != null && restanteGramas <= minimoGramas;
	}

	@Transient
	public String getCorCss() {
		return Produto.corCss(cor);
	}
}
