package com.jc.appfinanzas.security;

import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.jc.appfinanzas.entity.Usuario;
import com.jc.appfinanzas.repository.UsuarioRepository;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {
    private final UsuarioRepository usuarios;

    public DatabaseUserDetailsService(UsuarioRepository usuarios) { this.usuarios = usuarios; }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarios.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        var authorities = usuario.getRoles().stream()
                .map(rol -> new SimpleGrantedAuthority(rol.getNombre()))
                .collect(Collectors.toSet());
        return User.withUsername(usuario.getUsername()).password(usuario.getPassword())
                .authorities(authorities).build();
    }
}
