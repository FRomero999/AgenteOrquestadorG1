package cesur.dam.g1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Nota de una asignatura asociada a un alumno.
 */
@Entity
@Table(name = "nota")
@Getter
@Setter
@NoArgsConstructor
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String asignatura;

    private Double valor;

    @ManyToOne
    @JoinColumn(name = "alumno_id")
    private Alumno alumno;

    /**
     * Crea una nota con su asignatura y su valor.
     *
     * @param asignatura nombre de la asignatura
     * @param valor calificación obtenida
     */
    public Nota(String asignatura, Double valor) {
        this.asignatura = asignatura;
        this.valor = valor;
    }
}
