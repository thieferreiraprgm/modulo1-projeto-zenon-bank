package br.com.zenon;

import br.com.zenon.enums.TransactionType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {
        TransactionCustomer nameOrig1 = new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36"));
        TransactionCustomer nameDest1 = new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0"));
        TransactionCustomer nameOrig2 = new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0"));
        TransactionCustomer nameDest2 = new TransactionCustomer("C873221189", new BigDecimal(6510099.11), new BigDecimal(7360101.63));
        Transaction transacao1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal(9839.64), nameOrig1, nameDest1, false, false);
        Transaction transacao2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal(850002.52), nameOrig2, nameDest2, true, false);


        IO.println("Transação 1\n" + transacao1);
        IO.println("Transação 2\n" + transacao2);
        IO.println("_________________________________________________");

        var transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
        transactions.stream().limit(10).forEach(IO::println);

        IO.println("_________________________________________________");

        List<Transaction> transactionBadData = transactionIngestor.read("data/paysim_with_bad_data.csv");
        transactionBadData.forEach(IO::println);

        IO.println("_________________________________________________");

        var fraudAnalyzer = new FraudAnalyzer(transactions);

        long fraudCount = fraudAnalyzer.countFrauds();

        IO.println("O Total de frauds e: " + fraudCount);

        IO.println("_________________________________________________");

        List<BigDecimal> highestFraudAmounts = fraudAnalyzer.findHighestValueFraudsAmounts(3);

        IO.println("Top 3 das Fraudes de maior valor: ");

        highestFraudAmounts.forEach(amount -> IO.println("- %.2f".formatted(amount)));

        List<String> suspciousClients = fraudAnalyzer.findTopSuspciousClient(5);
        IO.println("Top 5 dos clientes suspeitos");
        suspciousClients.forEach(IO::println);

        BigDecimal totalFraudLoss = fraudAnalyzer.calculateTotalFraudLoss();

        IO.println("Prejuizo Total: " + totalFraudLoss);

        Map<TransactionType, Long> fraudCountByType = fraudAnalyzer.countFraudsByType();

        IO.println("Fraudes por Tipo: ");
        fraudCountByType.forEach((TransactionType type, Long count) -> IO.println("- %s: %d".formatted(type, count)));

        IO.println("Transação por nome: ");
        TransactionRepository transactionRepository;
        transactionRepository = new TransactionListRepository(transactions);
        String nomeBusca = "C1231006815";
        String nomeIncorreto = "C12345";

        long startTimeList = System.nanoTime();

        transactionRepository.findByOriginName(nomeBusca)
                .ifPresentOrElse(
                        transacao -> IO.println("Transação encontrada:\n" + transacao),
                        () -> IO.println("Nenhuma transação encontrada para o cliente: " + nomeBusca)
                );
        long endTimeList = System.nanoTime();
        IO.println("Tempo de processamento: " + ((endTimeList - startTimeList) / 1_000_000.0));

        long startTimeListError = System.nanoTime();


        transactionRepository.findByOriginName(nomeIncorreto)
                .ifPresentOrElse(
                        transacao -> IO.println("Transação encontrada:\n" + transacao),
                        () -> IO.println("Nenhuma transação encontrada para o cliente: " + nomeIncorreto)
                );
        long endTimeListError = System.nanoTime();

        IO.println("Tempo de processamento: "+ ((endTimeListError - startTimeListError) / 1_000_000.0));

        transactionRepository = new TransactionMapRepository(transactions);

        startTimeList = System.nanoTime();

        transactionRepository.findByOriginName(nomeBusca)
                .ifPresentOrElse(
                        transacao -> IO.println("Transação encontrada:\n" + transacao),
                        () -> IO.println("Nenhuma transação encontrada para o cliente: " + nomeBusca)
                );
        endTimeList = System.nanoTime();
        IO.println("Tempo de processamento MAP: " + ((endTimeList - startTimeList) / 1_000_000.0));


    }

}
