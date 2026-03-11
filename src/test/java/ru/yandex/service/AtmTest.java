package ru.yandex.service;

import org.junit.Test;
import ru.yandex.model.Banknote;
import ru.yandex.model.Currency;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class AtmTest {

    @Test
    public void testWithdraw_nullBanknotes_expectThrows() {
        assertThrows(RuntimeException.class, () -> new Atm(null));
    }

    @Test
    public void testWithdraw_emptyBanknotes_expectThrows() {
        assertThrows(RuntimeException.class, () -> new Atm(new HashMap<>()));
    }

    @Test
    public void testWithdraw_1000rub_expect10x100() {
        Map<Banknote, Integer> banknotes = createRubBanknotes(Map.of(100, 10));
        int withdrawValue = 1000;

        Atm atm = new Atm(banknotes);
        Map<Banknote, Integer> givenBanknotes = atm.withdraw(Currency.RUB, withdrawValue);

        assertEquals(1, givenBanknotes.size());
        assertEquals(10, givenBanknotes.get(new Banknote(Currency.RUB, 100)));
    }

    @Test
    public void testWithdraw_6750rub_exceptAll() {
        Map<Banknote, Integer> banknotes = createRubBanknotes(
                Map.of(5000, 1,
                        1000, 1,
                        500, 1,
                        100, 2,
                        50, 1)
        );
        int withdrawValue = 6750;

        Atm atm = new Atm(banknotes);
        Map<Banknote, Integer> givenBanknotes = atm.withdraw(Currency.RUB, withdrawValue);

        assertEquals(5, givenBanknotes.size());
    }

    @Test
    public void testWithdraw_100rub_expect1x100() {
        Map<Banknote, Integer> banknotes = createRubBanknotes(Map.of(100, 1));
        int withdrawValue = 100;

        Atm atm = new Atm(banknotes);
        Map<Banknote, Integer> givenBanknotes = atm.withdraw(Currency.RUB, withdrawValue);

        assertEquals(1, givenBanknotes.size());
    }

    @Test
    public void testWithdraw_600rub_expect3x200() {
        Map<Banknote, Integer> banknotes = createRubBanknotes(
                Map.of(500, 1,
                        200, 3)
        );
        int withdrawValue = 600;

        Atm atm = new Atm(banknotes);
        Map<Banknote, Integer> givenBanknotes = atm.withdraw(Currency.RUB, withdrawValue);

        assertEquals(3, givenBanknotes.size());
    }

    @Test
    public void testWithdraw_5000rub_withNotEnough_expectThrows() {
        Map<Banknote, Integer> banknotes = createRubBanknotes(
                Map.of(500, 1,
                        200, 3)
        );
        int withdrawValue = 5000;

        Atm atm = new Atm(banknotes);

        assertThrows(RuntimeException.class, () -> atm.withdraw(Currency.RUB, withdrawValue));
    }

    @Test
    public void testWithdraw_5000rub_withNoNeedBanknote_expectThrows() {
        Map<Banknote, Integer> banknotes = createRubBanknotes(Map.of(5000, 1));
        int withdrawValue = 100;

        Atm atm = new Atm(banknotes);

        assertThrows(RuntimeException.class, () -> atm.withdraw(Currency.RUB, withdrawValue));
    }

    @Test
    public void testWithdraw_100rub_with100eur_expectThrows() {
        Map<Banknote, Integer> banknotes = createEurBanknotes(Map.of(100, 1));
        int withdrawValue = 100;

        Atm atm = new Atm(banknotes);

        assertThrows(RuntimeException.class, () -> atm.withdraw(Currency.RUB, withdrawValue));
    }

    private Map<Banknote, Integer> createBanknotes(Currency currency, Map<Integer, Integer> valueCountMap) {
        Map<Banknote, Integer> banknotes = new HashMap<>();

        for (Integer value : valueCountMap.keySet()) {
            banknotes.put(new Banknote(currency, value), valueCountMap.get(value));
        }

        return banknotes;
    }

    private Map<Banknote, Integer> createRubBanknotes(Map<Integer, Integer> valueCountMap) {
        return createBanknotes(Currency.RUB, valueCountMap);
    }

    private Map<Banknote, Integer> createEurBanknotes(Map<Integer, Integer> valueCountMap) {
        return createBanknotes(Currency.EUR, valueCountMap);
    }
}