
package service;

import model.CandidateScore;
import model.Resume;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KeywordScorer implements ScoringStrategy {

    @Override
    public CandidateScore evaluate(
            Resume resume,
            List<String> mandatorySkills,
            List<String> optionalSkills) {

        String resumeText = resume.getContent().toLowerCase(Locale.ROOT);

        List<String> matchedMandatory = new ArrayList<>();
        List<String> missingMandatory = new ArrayList<>();
        List<String> matchedOptional = new ArrayList<>();

        // Check mandatory skills
        for (String skill : mandatorySkills) {
            if (hasSkill(resumeText, skill)) {
                matchedMandatory.add(skill);
            } else {
                missingMandatory.add(skill);
            }
        }

        // Check optional skills
        for (String skill : optionalSkills) {
            if (hasSkill(resumeText, skill)) {
                matchedOptional.add(skill);
            }
        }

        // Calculate mandatory score
        double mandatoryScore = 0.0;

        if (!mandatorySkills.isEmpty()) {
            mandatoryScore =
                    (matchedMandatory.size() * 10.0)
                    / mandatorySkills.size();
        }

        // Calculate optional bonus
        double optionalBonus =
                Math.min(1.0, matchedOptional.size() * 0.25);

        // Keep final score between 1 and 10
        double finalScore = Math.max(
                1.0,
                Math.min(10.0, mandatoryScore + optionalBonus)
        );

        // Generate initial evaluation
        String justification;

        if (missingMandatory.isEmpty()) {
            justification = "The candidate matches all mandatory skills.";
        } else {
            justification = "The candidate matches "
                    + matchedMandatory.size()
                    + " mandatory skills but is missing "
                    + String.join(", ", missingMandatory) + ".";
        }

        if (!matchedOptional.isEmpty()) {
            justification += " Additional skills include "
                    + String.join(", ", matchedOptional) + ".";
        } else {
            justification += " No additional optional skills were identified.";
        }

        return new CandidateScore(
                resume.getFileName(),
                mandatoryScore,
                optionalBonus,
                finalScore,
                matchedMandatory,
                missingMandatory,
                matchedOptional,
                justification
        );
    }

    // Checks whether a skill is present without a common negative phrase
    private boolean hasSkill(String resumeText, String skill) {

        String lowerSkill = skill.toLowerCase(Locale.ROOT);

        if (!resumeText.contains(lowerSkill)) {
            return false;
        }

        String[] negativePhrases = {
                "Role: Junior Java Developer",
                "no experience with ",
                "no practical experience with ",
                "not experienced in ",
                "limited experience with ",
                "limited knowledge of "
        };

        for (String phrase : negativePhrases) {
            if (resumeText.contains(phrase + lowerSkill)) {
                return false;
            }
        }

        return true;
    }
}
