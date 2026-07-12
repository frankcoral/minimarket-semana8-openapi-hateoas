package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.repository.CarritoRepository;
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
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Microservicio para gestionar los productos agregados al carrito de compra")
public class CarritoController {

    private final CarritoRepository carritoRepository;

    public CarritoController(CarritoRepository carritoRepository) {
        this.carritoRepository = carritoRepository;
    }

    @GetMapping
    @Operation(
            summary = "Listar carrito",
            description = "Obtiene los registros del carrito e incluye enlaces HATEOAS hacia productos y operaciones relacionadas.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Listado del carrito obtenido correctamente",
                            content = @Content(schema = @Schema(implementation = CollectionModel.class)))
            }
    )
    public CollectionModel<EntityModel<Carrito>> listarCarrito() {
        List<EntityModel<Carrito>> carrito = carritoRepository.findAll()
                .stream()
                .map(this::toModel)
                .toList();

        return CollectionModel.of(
                carrito,
                linkTo(methodOn(CarritoController.class).listarCarrito()).withSelfRel(),
                linkTo(methodOn(CarritoController.class).agregarProductoAlCarrito(null)).withRel("agregarProducto"),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos")
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener registro del carrito por ID",
            description = "Obtiene un registro específico del carrito e incluye enlaces para navegar al listado del carrito y a productos.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Registro del carrito encontrado",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "404", description = "Registro del carrito no encontrado", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Carrito>> obtenerCarritoPorId(
            @Parameter(description = "ID del registro del carrito", example = "1")
            @PathVariable Long id) {

        return carritoRepository.findById(id)
                .map(carrito -> ResponseEntity.ok(toModel(carrito)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(
            summary = "Agregar producto al carrito",
            description = "Registra un producto dentro del carrito y retorna el recurso creado con enlaces HATEOAS.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos para agregar un producto al carrito",
                    content = @Content(
                            schema = @Schema(implementation = Carrito.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "usuario": {
                                        "id": 1
                                      },
                                      "producto": {
                                        "id": 2
                                      },
                                      "cantidad": 3
                                    }
                                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Producto agregado al carrito correctamente",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Carrito>> agregarProductoAlCarrito(
            @org.springframework.web.bind.annotation.RequestBody Carrito carrito) {

        Carrito carritoGuardado = carritoRepository.save(carrito);
        EntityModel<Carrito> modelo = toModel(carritoGuardado);

        return ResponseEntity
                .created(URI.create(modelo.getRequiredLink("self").getHref()))
                .body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar producto del carrito",
            description = "Actualiza un registro del carrito y retorna el recurso actualizado con enlaces HATEOAS.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos actualizados del registro del carrito",
                    content = @Content(
                            schema = @Schema(implementation = Carrito.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "usuario": {
                                        "id": 1
                                      },
                                      "producto": {
                                        "id": 2
                                      },
                                      "cantidad": 5
                                    }
                                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Registro del carrito actualizado correctamente",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "404", description = "Registro del carrito no encontrado", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Carrito>> actualizarCarrito(
            @Parameter(description = "ID del registro del carrito", example = "1")
            @PathVariable Long id,
            @org.springframework.web.bind.annotation.RequestBody Carrito carrito) {

        if (!carritoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        carrito.setId(id);
        Carrito carritoActualizado = carritoRepository.save(carrito);

        return ResponseEntity.ok(toModel(carritoActualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar producto del carrito",
            description = "Elimina un registro del carrito de compra.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Registro eliminado correctamente"),
                    @ApiResponse(responseCode = "404", description = "Registro del carrito no encontrado", content = @Content)
            }
    )
    public ResponseEntity<Void> eliminarProductoDelCarrito(
            @Parameter(description = "ID del registro del carrito", example = "1")
            @PathVariable Long id) {

        if (!carritoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        carritoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Carrito> toModel(Carrito carrito) {
        return EntityModel.of(
                carrito,
                linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(carrito.getId())).withSelfRel(),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("listarCarrito"),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"),
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("usuarios")
        );
    }
}
