package ch.kapselkreis.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Leitet die Routen des React-Frontends auf index.html. */
@Controller
public class SpaController {
    @GetMapping({"/bestellen", "/abo", "/admin"})
    String forward() { return "forward:/index.html"; }
}
