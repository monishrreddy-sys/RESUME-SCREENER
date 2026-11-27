package service;

import model.Resume;
import model.CandidateScore;

import java.util.List;

public interface ScoringStrategy {

    CandidateScore evaluate(
            Resume resume,
            List<String> mandatorySkills,
            List<String> optionalSkills
    );
}