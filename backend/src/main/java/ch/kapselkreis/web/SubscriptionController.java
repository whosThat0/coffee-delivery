package ch.kapselkreis.web;

import ch.kapselkreis.service.Dtos.*;
import ch.kapselkreis.service.SubscriptionService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SubscriptionController {
    private final SubscriptionService service;

    public SubscriptionController(SubscriptionService service) { this.service = service; }

    @PostMapping("/subscriptions")
    ResponseEntity<SubscriptionView> order(@Valid @RequestBody OrderRequest request) {
        SubscriptionView view = service.order(request);
        return ResponseEntity.created(URI.create("/api/subscriptions/" + view.accessCode())).body(view);
    }

    @GetMapping("/subscriptions/{code}")
    SubscriptionView get(@PathVariable String code) { return service.get(code); }

    @PutMapping("/subscriptions/{code}")
    SubscriptionView update(@PathVariable String code, @Valid @RequestBody UpdateRequest request) {
        return service.update(code, request);
    }

    @DeleteMapping("/subscriptions/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String code) { service.delete(code); }

    @PostMapping("/subscriptions/{code}/returns")
    @ResponseStatus(HttpStatus.CREATED)
    SubscriptionView returnCapsules(@PathVariable String code, @Valid @RequestBody ReturnRequest request) {
        return service.returnCapsules(code, request.quantity());
    }

    @GetMapping("/subscriptions/{code}/returns")
    List<ReturnView> returns(@PathVariable String code) { return service.returnsOf(code); }

    @GetMapping("/stats")
    Stats stats() { return service.stats(); }

    @GetMapping("/admin/subscriptions")
    List<SubscriptionView> all() { return service.all(); }

    @PostMapping("/admin/subscriptions/{code}/deliveries")
    SubscriptionView deliver(@PathVariable String code) { return service.deliver(code); }
}
