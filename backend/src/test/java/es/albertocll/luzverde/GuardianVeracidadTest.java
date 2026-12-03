package es.albertocll.luzverde;

import es.albertocll.luzverde.cv.GuardianVeracidad;
import es.albertocll.luzverde.perfil.Experiencia;
import es.albertocll.luzverde.perfil.Formacion;
import es.albertocll.luzverde.perfil.NivelHabilidad;
import es.albertocll.luzverde.perfil.PerfilDto;
import es.albertocll.luzverde.perfil.Proyecto;
import es.albertocll.luzverde.perfil.HabilidadPerfil;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GuardianVeracidadTest {

    private static HabilidadPerfil tec(String nombre, NivelHabilidad nivel) {
        HabilidadPerfil t = new HabilidadPerfil();
        t.setNombre(nombre);
        t.setNivel(nivel);
        return t;
    }

    private static PerfilDto perfil() {
        Proyecto proyecto = new Proyecto();
        proyecto.setNombre("Juego 2D");
        proyecto.setDescripcion("Juego con backend en ASP.NET Core y Docker.");
        return new PerfilDto(null, null, null, null, null, null, null, null, null, null,
                List.of(tec("Java", NivelHabilidad.SOLIDO), tec("C#", NivelHabilidad.MEDIO),
                        tec("Docker", NivelHabilidad.SIN_TOCAR)),
                List.of(), List.of(), List.of(proyecto), List.of());
    }

    @Test
    void permiteLoDelPerfilYLoQueElUsuarioEscribio() {
        var guardian = new GuardianVeracidad(perfil(), List.of("Java", "C#", "ASP.NET Core", "Go", "Docker"));

        assertThat(guardian.permitida("java")).isTrue();
        assertThat(guardian.permitida("C#")).isTrue();
        assertThat(guardian.permitida("ASP.NET Core")).isTrue();
        assertThat(guardian.permitida("Go")).isFalse();
        // Marcada "sin tocar": no vale aunque aparezca en una descripción.
        assertThat(guardian.permitida("Docker")).isFalse();
        assertThat(guardian.prohibidas()).containsExactlyInAnyOrder("Go", "Docker");
    }

    @Test
    void quitaSoloLasFrasesQueNombranAlgoProhibido() {
        var guardian = new GuardianVeracidad(perfil(), List.of("Go", "Docker"));

        String limpio = guardian.limpiar("Programo en Java. Tengo experiencia con Go. Uso C# a diario.");

        assertThat(limpio).isEqualTo("Programo en Java. Uso C# a diario.");
        // "Google" contiene "Go" pero no es la palabra Go.
        assertThat(guardian.limpiar("Trabajé con Google Maps.")).isEqualTo("Trabajé con Google Maps.");
    }

    @Test
    void habilidadesDelCvSalenSoloDelPerfil() {
        var guardian = new GuardianVeracidad(perfil(), List.of("Kotlin"));

        assertThat(guardian.habilidades(List.of("Kotlin", "c#", "Docker")))
                .containsExactly("C#", "Java");
    }

    @Test
    void huecosIncluyenLoQueFaltaSinDuplicar() {
        var guardian = new GuardianVeracidad(perfil(), List.of("Go", "Java"));

        assertThat(guardian.huecos(List.of("Experiencia con Go en producción"), List.of("Go", "Java")))
                .containsExactly("Experiencia con Go en producción");
        assertThat(guardian.huecos(List.of(), List.of("Go", "Java")))
                .containsExactly("Go");
    }

    /** Perfil de hostelería: sin una sola tecnología, con carné y sin coche. */
    private static PerfilDto camarera() {
        Experiencia experiencia = new Experiencia();
        experiencia.setPuesto("Camarera de sala");
        experiencia.setEmpresa("Bar de prueba");
        experiencia.setInicio("2023-06");
        experiencia.setDescripcion("Atendí terraza de 20 mesas. Cobré con TPV y cuadré caja.");
        Formacion formacion = new Formacion();
        formacion.setTitulo("Curso de manipulador de alimentos");
        return new PerfilDto("Camarera con 3 años en sala", null, null, null, null, null, "Cádiz",
                "Fines de semana", "B", false,
                List.of(tec("Atención al cliente", NivelHabilidad.SOLIDO), tec("Coctelería", NivelHabilidad.SIN_TOCAR)),
                List.of(experiencia), List.of(formacion), List.of(), List.of());
    }

    @Test
    void funcionaConUnPerfilQueNoEsDeTecnologia() {
        var guardian = new GuardianVeracidad(camarera(), List.of("Atención al cliente", "TPV",
                "Manipulador de alimentos", "Carnet B", "Vehículo propio", "Coctelería", "Inglés"));

        assertThat(guardian.permitida("TPV")).isTrue();
        assertThat(guardian.permitida("manipulador de alimentos")).isTrue();
        assertThat(guardian.permitida("Carnet B")).isTrue();
        assertThat(guardian.permitida("permiso de conducir")).isTrue();
        assertThat(guardian.prohibidas()).containsExactlyInAnyOrder("Vehículo propio", "Coctelería", "Inglés");

        assertThat(guardian.limpiar("Tengo carnet B. Cuento con vehículo propio. Hablo inglés."))
                .isEqualTo("Tengo carnet B.");
        assertThat(guardian.huecos(List.of(), List.of("Carnet B", "Vehículo propio", "Inglés")))
                .containsExactly("Vehículo propio", "Inglés");
    }

    @Test
    void unCarneQueNoTieneEsHueco() {
        var guardian = new GuardianVeracidad(camarera(), List.of("Carnet C", "carnet de carretilla"));

        assertThat(guardian.permitida("Carnet C")).isFalse();
        assertThat(guardian.permitida("carnet de carretilla")).isFalse();
    }
}
