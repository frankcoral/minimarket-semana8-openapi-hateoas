package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.repository.InventarioRepository;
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
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Microservicio para registrar y consultar movimientos de inventario")
public class InventarioController {

    private final InventarioRepository inventarioRepository;

    public InventarioController(InventarioRepository inventarioRepository) {
        this.inventarioRepository = inventarioRepository;
    }

    @GetMapping
    @Operation(
            summary = "Listar movimientos de inventario",
            description = "Obtiene todos los movimientos de inventario e incluye enlaces HATEOAS hacia productos y operaciones del inventario.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Movimientos de inventario obtenidos correctamente",
                            content = @Content(schema = @Schema(implementation = CollectionModel.class)))
            }
    )
    public CollectionModel<EntityModel<Inventario>> listarInventario() {
        List<EntityModel<Inventario>> inventario = inventarioRepository.findAll()
                .stream()
                .map(this::toModel)
                .toList();

        return CollectionModel.of(
                inventario,
                linkTo(methodOn(InventarioController.class).listarInventario()).withSelfRel(),
                linkTo(methodOn(InventarioController.class).registrarMovimiento(null)).withRel("registrarMovimiento"),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos")
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener movimiento de inventario por ID",
            description = "Obtiene un movimiento de inventario específico y entrega enlaces de navegación hacia inventario y productos.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Movimiento encontrado",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "404", description = "Movimiento no encontrado", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Inventario>> obtenerInventarioPorId(
            @Parameter(description = "ID del movimiento de inventario", example = "1")
            @PathVariable Long id) {

        return inventarioRepository.findById(id)
                .map(inventario -> ResponseEntity.ok(toModel(inventario)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(
            summary = "Registrar movimiento de inventario",
            description = "Registra un nuevo movimiento de inventario y retorna el recurso creado con enlaces HATEOAS.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos del movimiento de inventario",
                    content = @Content(
                            schema = @Schema(implementation = Inventario.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "producto": {
                                        "id": 2
                                      },
                                      "tipoMovimiento": "ENTRADA",
                                      "cantidad": 10,
                                      "fechaMovimiento": "2026-07-12T23:45:00"
                                    }
                                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Movimiento registrado correctamente",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Inventario>> registrarMovimiento(
            @org.springframework.web.bind.annotation.RequestBody Inventario inventario) {

        Inventario inventarioGuardado = inventarioRepository.save(inventario);
        EntityModel<Inventario> modelo = toModel(inventarioGuardado);

        return ResponseEntity
                .created(URI.create(modelo.getRequiredLink("self").getHref()))
                .body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar movimiento de inventario",
            description = "Actualiza un movimiento de inventario existente y retorna enlaces HATEOAS actualizados.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Movimiento actualizado correctamente",
                            content = @Content(schema = @Schema(implementation = EntityModel.class))),
                    @ApiResponse(responseCode = "404", description = "Movimiento no encontrado", content = @Content)
            }
    )
    public ResponseEntity<EntityModel<Inventario>> actualizarInventario(
            @Parameter(description = "ID del movimiento de inventario", example = "1")
            @PathVariable Long id,
            @org.springframework.web.bind.annotation.RequestBody Inventario inventario) {

        if (!inventarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        inventario.setId(id);
        Inventario inventarioActualizado = inventarioRepository.save(inventario);

        return ResponseEntity.ok(toModel(inventarioActualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar movimiento de inventario",
            description = "Elimina un movimiento de inventario existente.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Movimiento eliminado correctamente"),
                    @ApiResponse(responseCode = "404", description = "Movimiento no encontrado", content = @Content)
            }
    )
    public ResponseEntity<Void> eliminarInventario(
            @Parameter(description = "ID del movimiento de inventario", example = "1")
            @PathVariable Long id) {

        if (!inventarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        inventarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Inventario> toModel(Inventario inventario) {
        return EntityModel.of(
                inventario,
                linkTo(methodOn(InventarioController.class).obtenerInventarioPorId(inventario.getId())).withSelfRel(),
                linkTo(methodOn(InventarioController.class).listarInventario()).withRel("listarInventario"),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos")
        );
    }
}
