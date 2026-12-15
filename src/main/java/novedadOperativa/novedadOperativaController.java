package novedadOperativa;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/novedades")
public class novedadOperativaController {

    private final novedadOperativaRepository repository;

    public novedadOperativaController(novedadOperativaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<novedadOperativa> listar() {
        return repository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public novedadOperativa crear(@RequestBody novedadOperativa novedad) {
        if (novedad.getEstado() == null || novedad.getEstado().isBlank()) {
            novedad.setEstado("PENDIENTE");
        }
        return repository.save(novedad);
    }

    @PatchMapping("/{id}/estado")
    public novedadOperativa actualizarEstado(@PathVariable Long id, @RequestBody novedadOperativa entrada) {
        novedadOperativa existente = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Novedad no encontrada con id: " + id));
        if (entrada.getEstado() != null && !entrada.getEstado().isBlank()) {
            existente.setEstado(entrada.getEstado());
        }
        return repository.save(existente);
    }
}