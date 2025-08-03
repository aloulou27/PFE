    package com.ali.equipe.Service;

    import com.ali.equipe.Model.Match;
    import com.ali.equipe.Model.MatchLocation;
    import com.ali.equipe.Repository.EquipeRepository;
    import com.ali.equipe.Repository.MatchRepository;
    import lombok.RequiredArgsConstructor;
    import org.springframework.stereotype.Service;
    import com.ali.equipe.Model.StatutMatch;

    import java.util.Date;
    import java.util.List;
    import java.util.Optional;

    @Service
    @RequiredArgsConstructor
    public class MatchService {

        private final MatchRepository matchRepository;
        private final EquipeRepository equipeRepository;



        public Match createMatch(Match match, String userId) {
            // ⛔️ On ne remplace plus la date fournie
            match.setCreatedBy(userId);
            match.setStatut(StatutMatch.EN_COURS);

            if (match.getMatchLocation() == null) {
                match.setMatchLocation(MatchLocation.HOME);
            }

            Long equipeLocaleId = match.getEquipeLocale() != null ? match.getEquipeLocale().getId() : null;
            Long equipeVisiteurId = match.getEquipeVisiteur() != null ? match.getEquipeVisiteur().getId() : null;

            if (equipeLocaleId == null || equipeVisiteurId == null) {
                throw new IllegalArgumentException("Les IDs des équipes locale et visiteur doivent être fournis.");
            }

            var equipeLocale = equipeRepository.findById(equipeLocaleId)
                    .orElseThrow(() -> new IllegalArgumentException("Équipe locale introuvable avec l'ID: " + equipeLocaleId));
            var equipeVisiteur = equipeRepository.findById(equipeVisiteurId)
                    .orElseThrow(() -> new IllegalArgumentException("Équipe visiteur introuvable avec l'ID: " + equipeVisiteurId));

            match.setEquipeLocale(equipeLocale);
            match.setEquipeVisiteur(equipeVisiteur);

            // 🧠 Prend la date du match entrée par l'utilisateur
            String nomLocal = equipeLocale.getNom().replaceAll("\\s+", "").toUpperCase();
            String nomVisiteur = equipeVisiteur.getNom().replaceAll("\\s+", "").toUpperCase();
            String dateStr = new java.text.SimpleDateFormat("yyyyMMdd").format(match.getDateMatch());

            String topic = nomLocal + "_" + nomVisiteur + "_" + userId + "_" + dateStr;
            match.setTopic(topic);

            String streamUrl = match.getUrlStream();
            boolean playStoppage = true;
            boolean test = false;

            String baseUrl = "http://4.212.8.238:5000/start_ifap_decoder?stream_url=%s&topic=%s&play_stoppage=%s&test=%s";
            String analysisUrl = String.format(baseUrl, streamUrl, topic, playStoppage, test);
            match.setAnalysisUrl(analysisUrl);

            return matchRepository.save(match);
        }


        // Méthode pour obtenir un match par ID
        public Optional<Match> getMatchById(Long id) {
            Optional<Match> matchOpt = matchRepository.findById(id);
            matchOpt.ifPresent(m -> m.setStatut(calculerStatut(m)));
            return matchOpt;
        }

        public List<Match> getMatchesByUser(String userId) {
            List<Match> matches = matchRepository.findByCreatedBy(userId);
            for (Match m : matches) {
                m.setStatut(calculerStatut(m)); // ⚠️ ne le stocke pas, juste pour le retour JSON
            }
            return matches;
        }

        public List<String> getTopicsByUser(String userId) {
            return matchRepository.findByCreatedBy(userId).stream()
                    .map(Match::getTopic)
                    .filter(topic -> topic != null && !topic.isBlank())
                    .toList();
        }

        private StatutMatch calculerStatut(Match match) {
            Date now = new Date();
            Date matchDate = match.getDateMatch();

            // Match dans le futur
            if (matchDate.after(now)) {
                return StatutMatch.A_VENIR;
            }

            // Match terminé ? (ex: si tu veux gérer une durée de 90 min)
            long durationMinutes = 90;
            long endTime = matchDate.getTime() + durationMinutes * 60 * 1000;

            if (now.getTime() > endTime) {
                return StatutMatch.TERMINE;
            }

            // Sinon, en cours
            return StatutMatch.EN_COURS;
        }


    }