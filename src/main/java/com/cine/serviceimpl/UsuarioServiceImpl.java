package com.cine.serviceimpl;

import com.cine.domain.Rol;
import com.cine.domain.Usuario;
import com.cine.dto.RegistroForm;
import com.cine.dto.UsuarioForm;
import com.cine.repository.RolRepository;
import com.cine.repository.UsuarioRepository;
import com.cine.service.ReglaNegocioException;
import com.cine.service.UsuarioService;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("El usuario solicitado no existe."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAll(Sort.by("nombre"));
    }

    @Override
    @Transactional
    public Usuario registrar(RegistroForm form) {
        String email = normalizarEmail(form.getEmail());
        if (usuarioRepository.existsByEmail(email)) {
            throw new ReglaNegocioException("Ya existe una cuenta registrada con ese correo.");
        }
        Rol rolUsuario = rolRepository.findByNombre(Rol.USUARIO)
                .orElseThrow(() -> new ReglaNegocioException("No existe el rol USUARIO en la base de datos."));

        Usuario usuario = new Usuario();
        usuario.setNombre(form.getNombre().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(form.getPassword()));
        usuario.setActivo(true);
        usuario.setRol(rolUsuario);
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public Usuario guardar(UsuarioForm form, String emailSesion) {
        String email = normalizarEmail(form.getEmail());
        boolean esNuevo = form.getId() == null;
        Usuario usuario;

        if (esNuevo) {
            if (usuarioRepository.existsByEmail(email)) {
                throw new ReglaNegocioException("Ya existe una cuenta registrada con ese correo.");
            }
            if (!StringUtils.hasText(form.getPassword())) {
                throw new ReglaNegocioException("La contraseña es obligatoria para una cuenta nueva.");
            }
            usuario = new Usuario();
        } else {
            usuario = buscarPorId(form.getId());
            if (usuarioRepository.existsByEmailAndIdNot(email, form.getId())) {
                throw new ReglaNegocioException("Ya existe otra cuenta con ese correo.");
            }
            boolean desactivandose = !Boolean.TRUE.equals(form.getActivo());
            if (desactivandose && usuario.getEmail().equalsIgnoreCase(emailSesion)) {
                throw new ReglaNegocioException("No puede desactivar su propia cuenta.");
            }
        }

        if (StringUtils.hasText(form.getPassword())) {
            if (form.getPassword().length() < 8) {
                throw new ReglaNegocioException("La contraseña debe tener al menos 8 caracteres.");
            }
            usuario.setPassword(passwordEncoder.encode(form.getPassword()));
        }

        Rol rol = rolRepository.findById(form.getRolId())
                .orElseThrow(() -> new ReglaNegocioException("El rol seleccionado no existe."));

        usuario.setNombre(form.getNombre().trim());
        usuario.setEmail(email);
        usuario.setRol(rol);
        usuario.setActivo(Boolean.TRUE.equals(form.getActivo()));
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioForm convertirAFormulario(Long id) {
        Usuario usuario = buscarPorId(id);
        UsuarioForm form = new UsuarioForm();
        form.setId(usuario.getId());
        form.setNombre(usuario.getNombre());
        form.setEmail(usuario.getEmail());
        form.setRolId(usuario.getRol().getId());
        form.setActivo(usuario.getActivo());
        return form;
    }

    @Override
    @Transactional
    public void desactivar(Long id, String emailSesion) {
        Usuario usuario = buscarPorId(id);
        if (usuario.getEmail().equalsIgnoreCase(emailSesion)) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta.");
        }
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public long contar() {
        return usuarioRepository.count();
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
