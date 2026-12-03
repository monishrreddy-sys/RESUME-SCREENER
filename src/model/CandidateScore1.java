package model;

import java.util.List;

public class CandidateScore implements Comparable<CandidateScore> {

    private String fileName;
    private double mandatoryScore;
    private double optionalBonus;
    private double finalScore;

    private List<String> matchedMandatory;
    private List<String> missingMandatory;
    private List<String> matchedOptional;

    private String justification;

    public CandidateScore(
            String fileName,
            double mandatoryScore,
            double optionalBonus,
            double finalScore,
            List<String> matchedMandatory,
            List<String> missingMandatory,
            List<String> matchedOptional,
            String justification) {

        this.fileName = fileName;
        this.mandatoryScore = mandatoryScore;
        this.optionalBonus = optionalBonus;
        this.finalScore = finalScore;
        this.matchedMandatory = matchedMandatory;
        this.missingMandatory = missingMandatory;
        this.matchedOptional = matchedOptional;
        this.justification = justification;
    }

    public String getFileName() {
        return fileName;
    }

    public double getMandatoryScore() {
        return mandatoryScore;
    }

    public double getOptionalBonus() {
        return optionalBonus;
    }

    public double getFinalScore() {
        return finalScore;
    }

    public List<String> getMatchedMandatory() {
        return matchedMandatory;
    }

    public List<String> getMissingMandatory() {
        return missingMandatory;
    }

    public List<String> getMatchedOptional() {
        return matchedOptional;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    @Override
    public int compareTo(CandidateScore other) {
        return Double.compare(other.finalScore, this.finalScore);
    }
}
