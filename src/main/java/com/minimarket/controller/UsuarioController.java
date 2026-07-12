package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Microservicio para administrar usuarios y roles dentro de MiniMarket Plus")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    @Operation(
            summary = "Listar usuarios",
            description = "Obtiene todos los usuarios registrados e incluye enlaces HATEOAS hacia cada usuario y recursos relacionados.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Listado de usuarios obtenido correctamente",
                            content = @Content(schema = @Schema(implementation = CollectionModel.class)))
            }
    )
    public CollectionModel<EntityModel<Usuario>> listarUsuarios() {
        List<EntityModel<Usuario>> usuarios = usuarioRepository.findAll()
                .stream()
                .map(this::toModel)
                .toList();

        return CollectionModel.of(
                usuarios,
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).crearUsuario(null)).withRel("crearUsuario"),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("carrito")
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener usuario por ID",
            description = "Obtiene un usuario específico e incluye enlaces HATEOAS hacia usuarios, carrito y productos.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Usuario>> obtenerUsuarioPorId(
            @Parameter(description = "ID del usuario", example = "1")
            @PathVariable Long id) {

        return usuarioRepository.findById(id)
                .map(usuario -> ResponseEntity.ok(toModel(usuario)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(
            summary = "Crear usuario",
            description = "Registra un nuevo usuario y retorna el recurso creado con enlaces HATEOAS.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos del usuario a registrar",
                    content = @Content(
                            schema = @Schema(implementation = Usuario.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "username": "cliente1",
                                      "password": "123456",
                                      "roles": [
                                        {
                                          "id": 1
                                        }
                                      ]
                                    }
                                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Usuario creado correctamente",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Usuario>> crearUsuario(
            @org.springframework.web.bind.annotation.RequestBody Usuario usuario) {

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        EntityModel<Usuario> modelo = toModel(usuarioGuardado);

        return ResponseEntity
                .created(URI.create(modelo.getRequiredLink("self").getHref()))
                .body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar usuario",
            description = "Actualiza los datos de un usuario existente y retorna enlaces HATEOAS actualizados.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(
            @Parameter(description = "ID del usuario", example = "1")
            @PathVariable Long id,
            @org.springframework.web.bind.annotation.RequestBody Usuario usuario) {

        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        usuario.setId(id);
        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        return ResponseEntity.ok(toModel(usuarioActualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar usuario",
            description = "Elimina un usuario registrado en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
            }
    )
    public ResponseEntity<Void> eliminarUsuario(
            @Parameter(description = "ID del usuario", example = "1")
            @PathVariable Long id) {

        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        usuarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Usuario> toModel(Usuario usuario) {
        return EntityModel.of(
                usuario,
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuario.getId())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("listarUsuarios"),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("carrito"),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos")
        );
    }
}
