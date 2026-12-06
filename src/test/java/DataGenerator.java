package ru.netology.delivery.data;

import com.github.javafaker.Faker;
import io.qameta.allure.Step;
import lombok.Value;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DataGenerator {
    private DataGenerator() {
    }

    private static final String[] VALID_CITIES = {
            "Москва", "Санкт-Петербург", "Казань", "Саратов", "Новосибирск", "Екатеринбург"
    };

    public static String generateDate(int shift) {
        return LocalDate.now().plusDays(shift).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    @Step("Генерация города из списка допустимых")
    public static String generateCity(Faker faker) {
        return faker.options().option(VALID_CITIES);
    }

    @Step("Генерация ФИО")
    public static String generateName(Faker faker) {
        return faker.name().lastName() + " " + faker.name().firstName();
    }

    @Step("Генерация телефона в формате +7XXXXXXXXXX")
    public static String generatePhone(Faker faker) {
        return "+7" + faker.number().digits(10);
    }

    public static class Registration {
        private Registration() {
        }
        @Step("Генерация пользователя для локали")
        public static UserInfo generateUser(String locale) {
            Faker faker = new Faker(new Locale(locale));
            return new UserInfo(
                    generateCity(faker),
                    generateName(faker),
                    generatePhone(faker)
            );
        }
    }

    @Value
    public static class UserInfo {
        String city;
        String name;
        String phone;
    }
}

