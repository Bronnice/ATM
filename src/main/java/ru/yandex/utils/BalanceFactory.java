package ru.yandex.utils;

import ru.yandex.service.Balance;
import ru.yandex.model.Currency;
import ru.yandex.service.EurBalance;
import ru.yandex.service.RubBalance;

public class BalanceFactory {
    public static Balance getBalance(Currency currency) {
        switch (currency) {
            case EUR -> {
                return new EurBalance();
            }
            case RUB -> {
                return new RubBalance();
            }
            default -> throw new RuntimeException("Unexpected currency");
        }
    }
}
