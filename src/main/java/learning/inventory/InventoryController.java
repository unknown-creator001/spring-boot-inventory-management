package learning.inventory;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import learning.inventory.InventoryDtos.*;

/** HTTP routes: the service owns the database transaction and stock rules. */
@RestController
@RequestMapping("/api/products")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    /** Register one product, returning 201 and the URL for GET. */
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProduct request) {
        ProductResponse result = service.create(request);
        return ResponseEntity.created(URI.create("/api/products/" + result.id())).body(result);
    }

    /** Retrieve all products, optionally filtering low stock. */
    @GetMapping
    public List<ProductResponse> list(@RequestParam(required = false) Integer lowStock) {
        return service.list(lowStock);
    }

    /** Return one product or a 404 through the exception handler. */
    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable long id) { return service.get(id); }

    /**
     * POST a movement (not a raw stock PUT) so business rules and history are
     * enforced for each adjustment. No standalone movement GET; return 201 with body.
     */
    @PostMapping("/{id}/movements")
    public ResponseEntity<MovementResponse> adjust(@PathVariable long id, @Valid @RequestBody AdjustStock request) {
        return ResponseEntity.status(201).body(service.adjust(id, request));
    }

    /** Read movement history ordered newest ID first. */
    @GetMapping("/{id}/movements")
    public List<MovementResponse> history(@PathVariable long id) { return service.history(id); }
}
