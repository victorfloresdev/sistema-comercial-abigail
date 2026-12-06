package com.comercialabigail.servicio;

import com.comercialabigail.interfaces.UsuarioDAO;
import com.comercialabigail.modelo.Usuario;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de Autenticación y Gestión de Usuarios por rol (CU01, RF01, RNF05).
 */
@Service
public class AuthService implements UserDetailsService {

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioDAO usuarioDAO, PasswordEncoder passwordEncoder) {
        this.usuarioDAO = usuarioDAO;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarioDAO.buscarPorUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas, intente nuevamente"));
        if (!Boolean.TRUE.equals(u.getEstado())) {
            throw new UsernameNotFoundException("Usuario inactivo, contacte al Administrador");
        }
        return new User(
                u.getUsername(),
                u.getPassword(),
                true, true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRol().toUpperCase()))
        );
    }

    public Usuario obtenerPorUsername(String username) {
        return usuarioDAO.buscarPorUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + username));
    }

    public List<Usuario> listarUsuarios() {
        return usuarioDAO.findAll();
    }

    public void registrarUsuario(String nombreCompleto, String rol, String username, String passwordPlano) {
        if (nombreCompleto == null || nombreCompleto.isBlank() || username == null || username.isBlank() || passwordPlano == null || passwordPlano.isBlank()) {
            throw new IllegalArgumentException("Todos los campos del usuario son obligatorios.");
        }
        if (usuarioDAO.buscarPorUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("El nombre de usuario ya existe en el sistema.");
        }
        Usuario u = new Usuario(nombreCompleto.trim(), rol.toUpperCase(), username.trim(), passwordEncoder.encode(passwordPlano), true);
        usuarioDAO.create(u);
    }

    public void alternarEstado(Integer idUsuario) {
        Usuario u = usuarioDAO.read(idUsuario);
        if (u != null) {
            u.setEstado(!Boolean.TRUE.equals(u.getEstado()));
            usuarioDAO.update(u);
        }
    }
}
