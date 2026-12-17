package br.com.zenon;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {


    private record ReportTransaction(BigDecimal amount, boolean isFraud) {
    }

    public record Statistics(long totalTransactions, long totalFrauds, BigDecimal totalAmounts) {
            private final static Statistics ZERO = new Statistics(0,0,BigDecimal.ZERO);

            private static Statistics addReportTransaction(Statistics acc, ReportTransaction rt){
                return new Statistics(acc.totalTransactions +1,
                        acc.totalFrauds + (rt.isFraud ? 1:0),
                        acc.totalAmounts.add(rt.amount));

            }

            private Statistics add(Statistics other){
                return new Statistics(
                        totalTransactions + other.totalTransactions,
                        totalFrauds + other.totalFrauds,
                        totalAmounts.add(other.totalAmounts));
            }

    }

    public Statistics generateReport(String fileName) {

        Path path = Path.of(fileName);
        try {
            Stream<String> lines = Files.lines(path);
            return lines
                    .skip(1)
                    .map(this::parseReportTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .reduce(Statistics.ZERO,
                            Statistics::addReportTransaction
                            , Statistics::add);



        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + fileName, e);

        }

    }

    private Optional<ReportTransaction> parseReportTransaction(String line) {

        try {
            String[] chuncks = line.split(",");

            if (chuncks[2] == null || chuncks[2].trim().isEmpty())
                throw new IllegalArgumentException("O valor de amount nao pode ser nullo ou vazio");
            BigDecimal amount = new BigDecimal(chuncks[2]);

            boolean isFraud = "1".equals(chuncks[9]);


            return Optional.of(new ReportTransaction(amount, isFraud));

        } catch (Exception e) {
            System.err.println("Erro ao fazer parse: " + line + " | " + e);
            return Optional.empty();
        }


    }
}
