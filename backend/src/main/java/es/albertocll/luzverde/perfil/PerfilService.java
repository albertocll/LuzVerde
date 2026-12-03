package es.albertocll.luzverde.perfil;

import es.albertocll.luzverde.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PerfilService {

    private final PerfilRepository perfiles;
    private final UsuarioRepository usuarios;

    public PerfilService(PerfilRepository perfiles, UsuarioRepository usuarios) {
        this.perfiles = perfiles;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public PerfilDto obtener(Long usuarioId) {
        return perfiles.findByUsuarioId(usuarioId)
                .map(PerfilDto::de)
                .orElseGet(PerfilDto::vacio);
    }

    @Transactional
    public PerfilDto guardar(Long usuarioId, PerfilDto datos) {
        Perfil perfil = perfiles.findByUsuarioId(usuarioId)
                .orElseGet(() -> perfiles.save(new Perfil(usuarios.getReferenceById(usuarioId))));

        perfil.setTitular(limpio(datos.titular()));
        perfil.setTelefono(limpio(datos.telefono()));
        perfil.setLinkedin(limpio(datos.linkedin()));
        perfil.setWeb(limpio(datos.web()));
        perfil.setSalarioMinimo(datos.salarioMinimo());
        perfil.setModalidad(datos.modalidad());
        perfil.setUbicacion(limpio(datos.ubicacion()));
        perfil.setDisponibilidad(limpio(datos.disponibilidad()));
        perfil.setCarnetConducir(limpio(datos.carnetConducir()));
        perfil.setVehiculoPropio(datos.vehiculoPropio());
        reemplazar(perfil.getHabilidades(), datos.habilidades());
        reemplazar(perfil.getExperiencias(), datos.experiencias());
        reemplazar(perfil.getFormaciones(), datos.formaciones());
        reemplazar(perfil.getProyectos(), datos.proyectos());
        reemplazar(perfil.getIdiomas(), datos.idiomas());

        perfiles.flush();
        return PerfilDto.de(perfil);
    }

    private static String limpio(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private static <T> void reemplazar(List<T> actual, List<T> nueva) {
        actual.clear();
        if (nueva != null) {
            actual.addAll(nueva);
        }
    }
}
