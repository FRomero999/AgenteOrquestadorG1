package cesur.dam.g1.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Alumno que puede tener varias notas asociadas.
 */
@Entity
@Table(name = "alumno")
@Getter
@Setter
@NoArgsConstructor
public class Alumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String clase;

    private String email;

    @OneToMany(mappedBy = "alumno", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Nota> notas = new ArrayList<>();

    /**
     * Crea un alumno con sus datos principales.
     *
     * @param nombre nombre completo del alumno
     * @param clase clase o grupo al que pertenece
     * @param email correo electrónico del alumno
     */
    public Alumno(String nombre, String clase, String email) {
        this.nombre = nombre;
        this.clase = clase;
        this.email = email;
    }

    /**
     * Añade una nota al alumno y mantiene la relación en ambos objetos.
     *
     * @param nota nota que se añade al alumno
     */
    public void addNota(Nota nota) {
        notas.add(nota);
        nota.setAlumno(this);
    }
}
