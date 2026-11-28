package br.uern.megafilmes.persistencia.modelo;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Filme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O titulo e obrigatorio")
    @Size(max = 150)
    private String titulo;

    @NotBlank(message = "O genero e obrigatorio")
    @Size(max = 60)
    private String genero;

    @NotNull(message = "O ano de lancamento e obrigatorio")
    @Min(value = 1888, message = "Ano de lancamento invalido")
    private Integer anoLancamento;

    @NotNull(message = "O valor da diaria e obrigatorio")
    @DecimalMin(value = "0.01", message = "O valor da diaria deve ser maior que zero")
    private BigDecimal valorDiaria;

    @NotNull(message = "O total de copias e obrigatorio")
    @Min(value = 0, message = "O total de copias nao pode ser negativo")
    private Integer copiasTotal;

    private Integer copiasDisponiveis;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public Integer getAnoLancamento() { return anoLancamento; }
    public void setAnoLancamento(Integer anoLancamento) { this.anoLancamento = anoLancamento; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public void setValorDiaria(BigDecimal valorDiaria) { this.valorDiaria = valorDiaria; }
    public Integer getCopiasTotal() { return copiasTotal; }
    public void setCopiasTotal(Integer copiasTotal) { this.copiasTotal = copiasTotal; }
    public Integer getCopiasDisponiveis() { return copiasDisponiveis; }
    public void setCopiasDisponiveis(Integer copiasDisponiveis) { this.copiasDisponiveis = copiasDisponiveis; }
}
