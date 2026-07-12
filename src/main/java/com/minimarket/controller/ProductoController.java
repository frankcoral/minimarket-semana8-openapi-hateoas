package com.minimarket.controller;

import com.minimarket.entity.Producto;
import com.minimarket.repository.ProductoRepository;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Microservicio para la gestión de productos de MiniMarket Plus")
public class ProductoController {

    private final ProductoRepository productoRepository;

    public ProductoController(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @GetMapping
    @Operation(
            summary = "Listar productos",
            description = "Obtiene todos los productos registrados y agrega enlaces HATEOAS para navegar hacia cada producto y crear nuevos recursos.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Listado de productos obtenido correctamente",
                            content = @Content(schema = @Schema(implementation = CollectionModel.class)))
            }
    )
    public CollectionModel<EntityModel<Producto>> listarProductos() {
        List<EntityModel<Producto>> productos = productoRepository.findAll()
                .stream()
                .map(this::toModel)
                .toList();

        return CollectionModel.of(
                productos,
                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel(),
                linkTo(methodOn(ProductoController.class).crearProducto(null)).withRel("crearProducto")
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener producto por ID",
            description = "Obtiene un producto específico por su ID e incluye enlaces HATEOAS hacia el mismo recurso, listado de productos e inventario.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Producto encontrado",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "ID del producto", example = "1")
            @PathVariable Long id) {

        return productoRepository.findById(id)
                .map(producto -> ResponseEntity.ok(toModel(producto)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(
            summary = "Crear producto",
            description = "Registra un nuevo producto en el sistema y retorna el recurso creado con enlaces HATEOAS.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos del producto a registrar",
                    content = @Content(
                            schema = @Schema(implementation = Producto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "nombre": "Leche",
                                      "precio": 1200.0,
                                      "stock": 15,
                                      "categoria": {
                                        "id": 1
                                      }
                                    }
                                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Producto creado correctamente",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Producto>> crearProducto(
            @org.springframework.web.bind.annotation.RequestBody Producto producto) {

        Producto productoGuardado = productoRepository.save(producto);
        EntityModel<Producto> modelo = toModel(productoGuardado);

        return ResponseEntity
                .created(URI.create(modelo.getRequiredLink("self").getHref()))
                .body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar producto",
            description = "Actualiza los datos de un producto existente y retorna el recurso actualizado con enlaces HATEOAS.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos actualizados del producto",
                    content = @Content(
                            schema = @Schema(implementation = Producto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "nombre": "Leche Descremada",
                                      "precio": 1350.0,
                                      "stock": 20,
                                      "categoria": {
                                        "id": 1
                                      }
                                    }
                                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @Parameter(description = "ID del producto", example = "1")
            @PathVariable Long id,
            @org.springframework.web.bind.annotation.RequestBody Producto producto) {

        if (!productoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        producto.setId(id);
        Producto productoActualizado = productoRepository.save(producto);

        return ResponseEntity.ok(toModel(productoActualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar producto",
            description = "Elimina un producto registrado en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente"),
                    @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
            }
    )
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "ID del producto", example = "1")
            @PathVariable Long id) {

        if (!productoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        productoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Producto> toModel(Producto producto) {
        return EntityModel.of(
                producto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("listarProductos"),
                linkTo(methodOn(InventarioController.class).listarInventario()).withRel("inventario"),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("carrito")
        );
    }
}
