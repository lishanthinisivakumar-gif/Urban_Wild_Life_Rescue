package wildliferescue.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;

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
        return incident.getRequiredSkills().stream().allMatch(team::hasSkill);
    }

    public List<RescueTeam> rankTeams(List<RescueTeam> candidates) {
        List<RescueTeam> ranked = new ArrayList<>(candidates);
        ranked.sort(Comparator.comparingInt(RescueTeam::getCurrentWorkload)
                .thenComparing(RescueTeam::getTeamId));
        return ranked;
    }
}
