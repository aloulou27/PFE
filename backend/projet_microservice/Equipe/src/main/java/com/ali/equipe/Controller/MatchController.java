package com.ali.equipe.Controller;
import com.ali.equipe.Model.Match;
import com.ali.equipe.Repository.EquipeRepository;
import com.ali.equipe.Service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/matchs")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;
    private final EquipeRepository equipeRepository;

//    @PostMapping("/create/{userId}")
//    public ResponseEntity<Match> createMatch(@PathVariable String userId, @RequestBody Match match) {
//        // Tu peux ajouter des vérifications si les équipes existent
//        Match saved = matchService.createMatch(match, userId);
//        return ResponseEntity.ok(saved);
//    }

    // ✅ Créer un match avec génération automatique de date & urlStream
    @PostMapping("/create/{userId}")
    public ResponseEntity<Match> createMatch(@PathVariable String userId, @RequestBody Match match) {
        try {
            Match saved = matchService.createMatch(match, userId);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<Match>> getMatchesByUser(@PathVariable String userId) {
        return ResponseEntity.ok(matchService.getMatchesByUser(userId));
    }

    // Méthode pour récupérer un match par son ID
    // Méthode pour récupérer un match par son ID
    @GetMapping("/{userId}/{id}")
    public ResponseEntity<Match> getMatchById(@PathVariable String userId, @PathVariable Long id) {
        // Récupérer tous les matchs de l'utilisateur
        List<Match> matches = matchService.getMatchesByUser(userId);

        // Rechercher le match avec l'ID spécifié
        Optional<Match> match = matches.stream()
                .filter(m -> m.getId().equals(id))
                .findFirst();

        if (match.isPresent()) {
            return ResponseEntity.ok(match.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/topics/{userId}")
    public ResponseEntity<List<String>> getTopicsByUser(@PathVariable String userId) {
        return ResponseEntity.ok(matchService.getTopicsByUser(userId));
    }

}

