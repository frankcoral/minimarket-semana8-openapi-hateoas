package com.minimarket.config;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarDatosIniciales(
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            Categoria categoria = categoriaRepository.findAll()
                    .stream()
                    .findFirst()
                    .orElseGet(() -> {
                        Categoria nuevaCategoria = new Categoria();
                        nuevaCategoria.setNombre("Abarrotes");
                        return categoriaRepository.save(nuevaCategoria);
                    });

            if (productoRepository.count() == 0) {
                Producto producto = new Producto();
                producto.setNombre("Producto Demo");
                producto.setPrecio(1000.0);
                producto.setStock(10);
                producto.setCategoria(categoria);
                productoRepository.save(producto);
            }

            if (usuarioRepository.findByUsername("admin").isEmpty()) {
                Usuario usuario = new Usuario();
                usuario.setUsername("admin");
                usuario.setPassword(passwordEncoder.encode("123456"));
                usuario.setRoles(new HashSet<>());
                usuarioRepository.save(usuario);
            }
        };
    }
}