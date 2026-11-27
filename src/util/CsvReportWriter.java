package util;

import model.CandidateScore;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class CsvReportWriter {

    public void exportResults(List<CandidateScore> results)
            throws IOException {

        Path outputFolder = Path.of("output");

        Files.createDirectories(outputFolder);

        Path reportFile =
                outputFolder.resolve("screening_results.csv");

        try (BufferedWriter writer = Files.newBufferedWriter(
                reportFile,
                StandardCharsets.UTF_8)) {

            writer.write(
                    "Rank,Resume,Score,Optional Bonus,"
                    + "Matched Mandatory,Missing Mandatory,"
                    + "Matched Optional,Justification"
            );

            writer.newLine();

            int rank = 1;

            for (CandidateScore result : results) {

                String row = String.join(",",
                        String.valueOf(rank++),
                        escape(result.getFileName()),
                        String.format(Locale.US, "%.2f",
                                result.getFinalScore()),
                        String.format(Locale.US, "%.2f",
                                result.getOptionalBonus()),
                        escape(String.join("; ",
                                result.getMatchedMandatory())),
                        escape(String.join("; ",
                                result.getMissingMandatory())),
                        escape(String.join("; ",
                                result.getMatchedOptional())),
                        escape(result.getJustification())
                );

                writer.write(row);
                writer.newLine();
            }
        }

        System.out.println(
                "\nCSV report saved at: "
                + reportFile.toAbsolutePath()
        );
    }

    private String escape(String value) {

        if (value == null) {
            return "\"\"";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}