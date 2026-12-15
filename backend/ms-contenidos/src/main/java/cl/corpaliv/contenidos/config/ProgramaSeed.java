package cl.corpaliv.contenidos.config;

import cl.corpaliv.contenidos.model.Programa;
import cl.corpaliv.contenidos.repository.ProgramaRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProgramaSeed implements CommandLineRunner {
    private final ProgramaRepository repository;
    public ProgramaSeed(ProgramaRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        List<Programa> existentes = repository.findAll();
        guardar(existentes, "Educación inclusiva", "Escuela Especial Jan Van Dijk",
            "Educación especializada para niños, niñas y jóvenes.",
            "La escuela acompaña el desarrollo de la comunicación, la autonomía y la participación de estudiantes con discapacidad múltiple o sordoceguera.",
            "Educación");
        guardar(existentes, "Formación para el trabajo", "Programa de Inclusión Laboral",
            "Apoyo para la inclusión de personas con discapacidad múltiple en el trabajo.",
            "Alba Lab promueve la inclusión laboral mediante mecanismos que facilitan la integración y el desarrollo de habilidades en entornos de trabajo.",
            "Formación");
        guardar(existentes, "Vinculación comunitaria", "Taller Sociolaboral",
            "Formación en habilidades sociales, emocionales y laborales.",
            "El taller de Alba Lab fortalece la independencia, la autonomía y las competencias de empleabilidad. También desarrolla productos mediante actividades colaborativas.",
            "Formación");
    }

    private void guardar(List<Programa> existentes, String anterior, String nombre,
                         String resumen, String descripcion, String categoria) {
        Programa actual = existentes.stream().filter(p -> nombre.equals(p.nombre)).findFirst().orElse(null);
        Programa legado = existentes.stream().filter(p -> anterior.equals(p.nombre)).findFirst().orElse(null);
        if (actual != null) {
            if (legado != null && !actual.id.equals(legado.id)) {
                legado.activo = false;
                repository.save(legado);
            }
            return;
        }
        Programa programa = legado != null ? legado : new Programa(nombre, resumen, descripcion, categoria);
        programa.nombre = nombre;
        programa.resumen = resumen;
        programa.descripcion = descripcion;
        programa.categoria = categoria;
        programa.activo = true;
        repository.save(programa);
    }
}