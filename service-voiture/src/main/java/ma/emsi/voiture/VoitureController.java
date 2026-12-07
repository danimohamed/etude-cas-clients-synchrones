package ma.emsi.voiture;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/voitures")
public class VoitureController {

    @GetMapping("/{id}")
    public Map<String, Object> voiture(@PathVariable Long id) {
        return Map.of("id", id, "marque", "Renault", "modele", "Clio " + id, "prix", 95000 + id * 1000);
    }
}