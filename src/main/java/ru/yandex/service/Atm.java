package ru.yandex.service;

import ru.yandex.model.Banknote;
import ru.yandex.model.Currency;
import ru.yandex.utils.BalanceFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Банкомат.
 * Инициализируется набором купюр и умеет выдавать купюры для заданной суммы, либо отвечать отказом.
 * При выдаче купюры списываются с баланса банкомата.
 * Допустимые номиналы:
 * -  50₽, 100₽, 500₽, 1000₽, 5000₽.
 * -  20 EUR, 100 EUR, 500 EUR
 * <p>
 * Каждая валюта обрабатывается отдельно, обмен валют банкоматом не поддерживается.
 * <p>
 * Банкомат может использоваться многопоточно (например, резервирование выдачи денег из приложения).
 * Поддержку многопоточности можно вынести в отдельную итерацию.
 */
public class Atm {
    private final Map<Currency, Balance> balances;

    public Atm(Map<Banknote, Integer> banknotes) {
        this.balances = new HashMap<>();

        if (banknotes == null || banknotes.isEmpty()) {
            throw new RuntimeException("Incorrect initialization");
        }

        Map<Currency, Map<Banknote, Integer>> banknotesByCurrency = getBanknotesByCurrency(banknotes);

        for (Map.Entry<Currency, Map<Banknote, Integer>> entry : banknotesByCurrency.entrySet()) {
            Currency currency = entry.getKey();
            Map<Banknote, Integer> currencyBanknotes = entry.getValue();

            Balance balance = BalanceFactory.getBalance(currency);

            balance.init(currencyBanknotes);

            balances.put(currency, balance);
        }
    }

    private static Map<Currency, Map<Banknote, Integer>> getBanknotesByCurrency(Map<Banknote, Integer> banknotes) {
        Map<Currency, Map<Banknote, Integer>> banknotesByCurrency = new HashMap<>();

        for (Map.Entry<Banknote, Integer> entry : banknotes.entrySet()) {
            Banknote banknote = entry.getKey();
            Integer count = entry.getValue();
            Currency currency = banknote.currency();

            Map<Banknote, Integer> currencyBanknotes = banknotesByCurrency.computeIfAbsent(
                    currency, _ -> new HashMap<>()
            );

            currencyBanknotes.put(banknote, count);
        }
        return banknotesByCurrency;
    }

    public Map<Banknote, Integer> withdraw(Currency currency, int value) {
        if (value <= 0) {
            throw new RuntimeException("Incorrect value");
        }

        return balances.get(currency).withdraw(value);
    }
}
