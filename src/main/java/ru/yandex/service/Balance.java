package ru.yandex.service;

import ru.yandex.model.Banknote;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class Balance {
    protected Map<Banknote, Integer> banknotes;

    public Map<Banknote, Integer> withdraw(int value) {
        if (value > getAvailableSum()) {
            throw new RuntimeException("Not enough money in ATM");
        }

        Map<Banknote, Integer> banknotesToReturn = new HashMap<>();
        int remainingValue = value;

        for (Banknote banknote : banknotes.keySet()) {
            if (remainingValue == 0) break;

            int banknoteValue = banknote.value();
            int availableCount = banknotes.get(banknote);

            int neededCount = remainingValue / banknoteValue;

            int countToTake = Math.min(neededCount, availableCount);

            if (countToTake > 0) {
                banknotesToReturn.put(banknote, countToTake);
                remainingValue -= countToTake * banknoteValue;
            }
        }

        if (remainingValue > 0) {
            throw new RuntimeException("Not possible to issue the amount with available banknotes");
        }

        deleteBanknotes(banknotesToReturn);

        return banknotesToReturn;
    }

    public void init(Map<Banknote, Integer> banknotes) {
        if (banknotes == null || banknotes.isEmpty()) {
            return;
        }

        Map<Banknote, Integer> sortedBanknotes = banknotes.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey(
                        Comparator.comparingInt(Banknote::value).reversed()
                ))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, _) -> e1,
                        LinkedHashMap::new
                ));

        if (this.banknotes == null || this.banknotes.isEmpty()) {
            this.banknotes = sortedBanknotes;
        } else {
            throw new RuntimeException("Already initialised"); // Ошибка при повторной инициализации(??)
        }
    }

    protected int getAvailableSum() {
        return banknotes.entrySet().stream()
                .mapToInt(entry -> entry.getKey().value() * entry.getValue())
                .sum();
    }

    protected void deleteBanknotes(Map<Banknote, Integer> banknotesToDelete) {
        for (Map.Entry<Banknote, Integer> entry : banknotesToDelete.entrySet()) {
            Banknote banknote = entry.getKey();
            int count = entry.getValue();
            banknotes.put(banknote, banknotes.get(banknote) - count);
        }
    }
}
