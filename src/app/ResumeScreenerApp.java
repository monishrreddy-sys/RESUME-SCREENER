package app;

import model.Resume;
import model.CandidateScore;

import service.KeywordScorer;
import service.GeminiExplanationService;

import database.DatabaseManager;

import util.ResumeValidator;
import util.CsvReportWriter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class ResumeScreenerApp {

    private final ResumeValidator validator =
            new ResumeValidator();

    private final KeywordScorer scorer =
            new KeywordScorer();

    private final GeminiExplanationService explanationService =
            new GeminiExplanationService();

    private final DatabaseManager database =
            new DatabaseManager();

    private final CsvReportWriter csvWriter =
            new CsvReportWriter();

    public void start() {

        System.out.println("\n======================================");
        System.out.println("         HR RESUME SCREENER");
        System.out.println("======================================");

        try {

            // Step 1: Read job description
            List<String> lines = Files.readAllLines(
                    Path.of("input/job_description.txt"),
                    StandardCharsets.UTF_8
            );

            List<String> mandatorySkills = new ArrayList<>();
            List<String> optionalSkills = new ArrayList<>();

            // Step 2: Extract mandatory and optional skills
            for (String line : lines) {

                if (line.startsWith("MANDATORY:")) {

                    String skills = line.substring(
                            "MANDATORY:".length()
                    );

                    for (String skill : skills.split(",")) {
                        if (!skill.trim().isEmpty()) {
                            mandatorySkills.add(skill.trim());
                        }
                    }
                }

                else if (line.startsWith("OPTIONAL:")) {

                    String skills = line.substring(
                            "OPTIONAL:".length()
                    );

                    for (String skill : skills.split(",")) {
                        if (!skill.trim().isEmpty()) {
                            optionalSkills.add(skill.trim());
                        }
                    }
                }
            }

            if (mandatorySkills.isEmpty()) {
                System.out.println(
                        "Error: No mandatory skills found in job description."
                );
                return;
            }

            System.out.println("\nMandatory Skills: " + mandatorySkills);
            System.out.println("Optional Skills: " + optionalSkills);

            // Step 3: Initialize SQLite database
            boolean databaseAvailable = false;

            try {
                database.initializeDatabase();
                databaseAvailable = true;

                System.out.println("\nSQLite database connected.");

            } catch (Exception e) {

                System.out.println(
                        "\nDatabase unavailable. "
                        + "Results will still be processed."
                );
            }

            // Step 4: Read resumes from folder
            Path resumeFolder = Path.of("resumes");

            if (!Files.isDirectory(resumeFolder)) {
                System.out.println("Resume folder not found.");
                return;
            }

            List<CandidateScore> results = new ArrayList<>();

            try (Stream<Path> files = Files.list(resumeFolder)) {

                List<Path> resumeFiles = files
                        .filter(Files::isRegularFile)
                        .filter(file -> file.toString()
                                .toLowerCase()
                                .endsWith(".txt"))
                        .sorted()
                        .toList();

                if (resumeFiles.isEmpty()) {
                    System.out.println("No resume files found.");
                    return;
                }

                // Step 5: Process each resume
                for (Path file : resumeFiles) {

                    try {

                        Resume resume = validator.validate(file);

                        CandidateScore result = scorer.evaluate(
                                resume,
                                mandatorySkills,
                                optionalSkills
                        );

                        // Step 6: Generate explanation
                        String explanation =
                                explanationService.generateExplanation(result);

                        result.setJustification(explanation);

                        results.add(result);

                        // Step 7: Store result in SQLite
                        if (databaseAvailable) {

                            try {
                                database.saveResult(result);

                            } catch (Exception e) {

                                System.out.println(
                                        "Could not save "
                                        + resume.getFileName()
                                        + " to database."
                                );
                            }
                        }

                    } catch (IOException e) {

                        System.out.println(
                                "\nSkipped "
                                + file.getFileName()
                                + ": " + e.getMessage()
                        );
                    }
                }
            }

            if (results.isEmpty()) {
                System.out.println("\nNo valid resumes to evaluate.");
                return;
            }

            // Step 8: Rank candidates
            Collections.sort(results);

            // Step 9: Display results
            System.out.println("\n======================================");
            System.out.println("         SCREENING RESULTS");
            System.out.println("======================================");

            int rank = 1;

            for (CandidateScore result : results) {

                System.out.println("\nRank: " + rank++);
                System.out.println("Resume: " + result.getFileName());

                System.out.printf(
                        "Score: %.2f / 10%n",
                        result.getFinalScore()
                );

                System.out.printf(
                        "Mandatory Score: %.2f%n",
                        result.getMandatoryScore()
                );

                System.out.printf(
                        "Optional Bonus: +%.2f%n",
                        result.getOptionalBonus()
                );

                System.out.println(
                        "Matched Mandatory: "
                        + result.getMatchedMandatory()
                );

                System.out.println(
                        "Missing Mandatory: "
                        + result.getMissingMandatory()
                );

                System.out.println(
                        "Matched Optional: "
                        + result.getMatchedOptional()
                );

                System.out.println(
                        "Evaluation: "
                        + result.getJustification()
                );

                System.out.println("--------------------------------------");
            }

            // Step 10: Export CSV
            csvWriter.exportResults(results);

            System.out.println("\nScreening completed successfully.");

        } catch (IOException e) {

            System.out.println(
                    "\nError reading job description: "
                    + e.getMessage()
            );
        }
    }
}