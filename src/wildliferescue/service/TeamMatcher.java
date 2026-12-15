package wildliferescue.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;

/** Finds suitable teams for an incident (brief, section 4). */
public class TeamMatcher {

    /** @return suitable teams, best first (lowest workload first). */
    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> teams) {
        List<RescueTeam> matches = new ArrayList<>();
        for (RescueTeam team : teams) {
            if (isSuitable(incident, team)) {
                matches.add(team);
            }
        }
        return rankTeams(matches);
    }

    /** A team is suitable if it is available, handles the animal type and has the equipment. */
    public boolean isSuitable(RescueIncident incident, RescueTeam team) {
        if (incident.getAnimal() == null || !team.isAvailable()) {
            return false;
        }
        if (!team.canHandle(incident.getAnimal().getAnimalType())) {
            return false;
        }
        for (Equipment needed : incident.getRequiredEquipment()) {
            if (!team.hasEquipment(needed)) {
                return false;
            }
        }
        return true;
    }

    /** Orders teams by current workload (lowest first), then by team ID. */
    public List<RescueTeam> rankTeams(List<RescueTeam> candidates) {
        List<RescueTeam> ranked = new ArrayList<>(candidates);
        ranked.sort(Comparator.comparingInt(RescueTeam::getCurrentWorkload)
                .thenComparing(RescueTeam::getTeamId));
        return ranked;
    }
}