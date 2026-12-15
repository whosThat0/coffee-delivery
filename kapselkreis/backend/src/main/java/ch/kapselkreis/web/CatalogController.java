package ch.kapselkreis.web;

import ch.kapselkreis.domain.*;
import ch.kapselkreis.repo.*;
import ch.kapselkreis.service.ApiException;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Lesen ist öffentlich, Schreiben braucht den Admin-Schlüssel (siehe AdminKeyInterceptor). */
@RestController
@RequestMapping("/api")
public class CatalogController {
    private final PlanRepository plans;
    private final CoffeeRepository coffees;
    private final SubscriptionRepository subscriptions;

    public CatalogController(PlanRepository plans, CoffeeRepository coffees,
                             SubscriptionRepository subscriptions) {
        this.plans = plans;
        this.coffees = coffees;
        this.subscriptions = subscriptions;
    }

    @GetMapping("/plans")
    List<Plan> plans() { return plans.findAll(Sort.by("id")); }

    @GetMapping("/plans/{id}")
    Plan plan(@PathVariable Long id) {
        return plans.findById(id).orElseThrow(() -> notFound());
    }

    @PostMapping("/plans")
    @ResponseStatus(HttpStatus.CREATED)
    Plan createPlan(@Valid @RequestBody Plan plan) {
        plan.setId(null);
        return plans.save(plan);
    }

    @PutMapping("/plans/{id}")
    Plan updatePlan(@PathVariable Long id, @Valid @RequestBody Plan plan) {
        if (!plans.existsById(id)) throw notFound();
        plan.setId(id);
        return plans.save(plan);
    }

    @DeleteMapping("/plans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deletePlan(@PathVariable Long id) {
        if (!plans.existsById(id)) throw notFound();
        if (subscriptions.existsByPlanId(id)) throw inUse();
        plans.deleteById(id);
    }

    @GetMapping("/coffees")
    List<Coffee> coffees() { return coffees.findAll(Sort.by("id")); }

    @GetMapping("/coffees/{id}")
    Coffee coffee(@PathVariable Long id) {
        return coffees.findById(id).orElseThrow(() -> notFound());
    }

    @PostMapping("/coffees")
    @ResponseStatus(HttpStatus.CREATED)
    Coffee createCoffee(@Valid @RequestBody Coffee coffee) {
        coffee.setId(null);
        return coffees.save(coffee);
    }

    @PutMapping("/coffees/{id}")
    Coffee updateCoffee(@PathVariable Long id, @Valid @RequestBody Coffee coffee) {
        if (!coffees.existsById(id)) throw notFound();
        coffee.setId(id);
        return coffees.save(coffee);
    }

    @DeleteMapping("/coffees/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCoffee(@PathVariable Long id) {
        if (!coffees.existsById(id)) throw notFound();
        if (subscriptions.existsByCoffeeId(id)) throw inUse();
        coffees.deleteById(id);
    }

    private static ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "Eintrag nicht gefunden.");
    }

    private static ApiException inUse() {
        return new ApiException(HttpStatus.CONFLICT, "Wird noch von einem Abo verwendet.");
    }
}
