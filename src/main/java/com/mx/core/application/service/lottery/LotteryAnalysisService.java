package com.mx.core.application.service.lottery;

import com.mx.core.application.port.in.lottery.AnalyzeLotteryNumbersUseCase;
import com.mx.core.application.port.out.lottery.LotteryDrawRepositoryPort;
import com.mx.core.domain.model.lottery.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio de análisis estadístico de sorteos de lotería.
 * Implementa análisis de frecuencias, números calientes/fríos, pares, tríos,
 * distribuciones y gaps.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LotteryAnalysisService implements AnalyzeLotteryNumbersUseCase {

    private final LotteryDrawRepositoryPort repositoryPort;

    @Override
    @Cacheable(value = "lottery-frequency", key = "#gameType + '-' + #window")
    public List<NumberAnalysis> getNumberFrequency(GameType gameType, Integer window) {
        log.debug("Calculating number frequency for {} with window: {}", gameType, window);

        List<LotteryDraw> draws = getDrawsForWindow(gameType, window);
        if (draws.isEmpty()) {
            return List.of();
        }

        Map<Integer, Long> frequency = calculateFrequency(draws);
        double totalDraws = draws.size();

        return frequency.entrySet().stream()
                .map(entry -> {
                    int number = entry.getKey();
                    long count = entry.getValue();
                    double percentage = (count / totalDraws) * 100;

                    return NumberAnalysis.builder()
                            .gameType(gameType)
                            .number(number)
                            .frequency(count)
                            .percentage(percentage)
                            .classification(classifyNumber(count, totalDraws))
                            .drawsSinceLastAppearance(calculateGap(number, draws))
                            .build();
                })
                .sorted(Comparator.comparing(NumberAnalysis::getFrequency).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<NumberAnalysis> getHotNumbers(GameType gameType, Integer window, Integer limit) {
        return getNumberFrequency(gameType, window).stream()
                .filter(na -> na.getClassification() == NumberClassification.HOT)
                .limit(limit != null ? limit : 10)
                .collect(Collectors.toList());
    }

    @Override
    public List<NumberAnalysis> getColdNumbers(GameType gameType, Integer window, Integer limit) {
        return getNumberFrequency(gameType, window).stream()
                .sorted(Comparator.comparing(NumberAnalysis::getFrequency))
                .filter(na -> na.getClassification() == NumberClassification.COLD)
                .limit(limit != null ? limit : 10)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "lottery-pairs", key = "#gameType + '-' + #window + '-' + #limit")
    public List<NumberPair> getMostFrequentPairs(GameType gameType, Integer window, Integer limit) {
        List<LotteryDraw> draws = getDrawsForWindow(gameType, window);
        Map<String, Long> pairFrequency = new HashMap<>();

        for (LotteryDraw draw : draws) {
            List<Integer> numbers = draw.getNumbers();
            for (int i = 0; i < numbers.size(); i++) {
                for (int j = i + 1; j < numbers.size(); j++) {
                    int n1 = Math.min(numbers.get(i), numbers.get(j));
                    int n2 = Math.max(numbers.get(i), numbers.get(j));
                    String key = n1 + "-" + n2;
                    pairFrequency.merge(key, 1L, Long::sum);
                }
            }
        }

        return pairFrequency.entrySet().stream()
                .map(e -> {
                    String[] parts = e.getKey().split("-");
                    return new NumberPair(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            e.getValue()
                    );
                })
                .sorted(Comparator.comparing(NumberPair::frequency).reversed())
                .limit(limit != null ? limit : 20)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "lottery-trios", key = "#gameType + '-' + #window + '-' + #limit")
    public List<NumberTrio> getMostFrequentTrios(GameType gameType, Integer window, Integer limit) {
        List<LotteryDraw> draws = getDrawsForWindow(gameType, window);
        Map<String, Long> trioFrequency = new HashMap<>();

        for (LotteryDraw draw : draws) {
            List<Integer> numbers = new ArrayList<>(draw.getNumbers());
            Collections.sort(numbers);

            for (int i = 0; i < numbers.size(); i++) {
                for (int j = i + 1; j < numbers.size(); j++) {
                    for (int k = j + 1; k < numbers.size(); k++) {
                        String key = numbers.get(i) + "-" + numbers.get(j) + "-" + numbers.get(k);
                        trioFrequency.merge(key, 1L, Long::sum);
                    }
                }
            }
        }

        return trioFrequency.entrySet().stream()
                .map(e -> {
                    String[] parts = e.getKey().split("-");
                    return new NumberTrio(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2]),
                            e.getValue()
                    );
                })
                .sorted(Comparator.comparing(NumberTrio::frequency).reversed())
                .limit(limit != null ? limit : 20)
                .collect(Collectors.toList());
    }

    @Override
    public Map<Integer, Integer> getNumberGaps(GameType gameType) {
        List<LotteryDraw> draws = repositoryPort.findByGameType(gameType);
        Map<Integer, Integer> gaps = new HashMap<>();

        for (int num = 1; num <= gameType.getMaxNumber(); num++) {
            gaps.put(num, calculateGap(num, draws));
        }

        return gaps;
    }

    @Override
    @Cacheable(value = "lottery-decades", key = "#gameType + '-' + #window")
    public Map<String, Long> getDecadeDistribution(GameType gameType, Integer window) {
        List<LotteryDraw> draws = getDrawsForWindow(gameType, window);
        Map<String, Long> distribution = new LinkedHashMap<>();

        distribution.put("1-10", 0L);
        distribution.put("11-20", 0L);
        distribution.put("21-30", 0L);
        distribution.put("31-40", 0L);
        distribution.put("41-50", 0L);
        distribution.put("51-56", 0L);

        for (LotteryDraw draw : draws) {
            for (Integer number : draw.getNumbers()) {
                String decade = getDecade(number);
                distribution.merge(decade, 1L, Long::sum);
            }
        }

        return distribution;
    }

    @Override
    @Cacheable(value = "lottery-sums", key = "#gameType + '-' + #window")
    public Map<Integer, Long> getSumDistribution(GameType gameType, Integer window) {
        List<LotteryDraw> draws = getDrawsForWindow(gameType, window);

        return draws.stream()
                .collect(Collectors.groupingBy(
                        LotteryDraw::getSum,
                        Collectors.counting()
                ));
    }

    @Override
    @Cacheable(value = "lottery-evenodd", key = "#gameType + '-' + #window")
    public EvenOddDistribution getEvenOddDistribution(GameType gameType, Integer window) {
        List<LotteryDraw> draws = getDrawsForWindow(gameType, window);

        long evenCount = draws.stream()
                .mapToLong(LotteryDraw::countEvenNumbers)
                .sum();

        long oddCount = draws.stream()
                .mapToLong(LotteryDraw::countOddNumbers)
                .sum();

        long total = evenCount + oddCount;
        double evenPercentage = total > 0 ? (evenCount * 100.0 / total) : 0;
        double oddPercentage = total > 0 ? (oddCount * 100.0 / total) : 0;

        return new EvenOddDistribution(evenCount, oddCount, evenPercentage, oddPercentage);
    }

    private List<LotteryDraw> getDrawsForWindow(GameType gameType, Integer window) {
        if (window == null || window <= 0) {
            return repositoryPort.findByGameType(gameType);
        }
        return repositoryPort.findTopNByGameType(gameType, window);
    }

    private Map<Integer, Long> calculateFrequency(List<LotteryDraw> draws) {
        Map<Integer, Long> frequency = new HashMap<>();

        for (LotteryDraw draw : draws) {
            for (Integer number : draw.getNumbers()) {
                frequency.merge(number, 1L, Long::sum);
            }
        }

        return frequency;
    }

    private NumberClassification classifyNumber(long count, double totalDraws) {
        double avgFrequency = 6.0;
        double threshold = totalDraws > 0 ? count / totalDraws : 0;

        if (threshold > avgFrequency * 1.15) {
            return NumberClassification.HOT;
        } else if (threshold < avgFrequency * 0.85) {
            return NumberClassification.COLD;
        }
        return NumberClassification.NORMAL;
    }

    private Integer calculateGap(Integer number, List<LotteryDraw> draws) {
        for (int i = 0; i < draws.size(); i++) {
            if (draws.get(i).getNumbers().contains(number)) {
                return i;
            }
        }
        return draws.size();
    }

    private String getDecade(Integer number) {
        if (number <= 10) return "1-10";
        if (number <= 20) return "11-20";
        if (number <= 30) return "21-30";
        if (number <= 40) return "31-40";
        if (number <= 50) return "41-50";
        return "51-56";
    }
}

