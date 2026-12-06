package ru.netology.delivery.test;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Allure;          // ← добавлен импорт
import io.qameta.allure.Step;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.*;
import org.openqa.selenium.Keys;
import ru.netology.delivery.data.DataGenerator;

import java.time.Duration;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;

class DeliveryTest {

    @BeforeAll
    static void setUpAll() {
        SelenideLogger.addListener("allure", new AllureSelenide());
    }

    @AfterAll
    static void tearDownAll(){
        SelenideLogger.removeListener("allure");
    }

    @BeforeEach
    void setup() {
        open("http://localhost:9999");
    }

    @Test
    @DisplayName("Should successful plan and replan meeting")
    void shouldSuccessfulPlanAndReplanMeeting() {
        var validUser = DataGenerator.Registration.generateUser("ru");
        var firstMeetingDate = DataGenerator.generateDate(4);
        var secondMeetingDate = DataGenerator.generateDate(7);

        Allure.step("Генерация тестовых данных", () -> {
            Allure.attachment("Пользователь", validUser.toString());
            Allure.attachment("Первая дата встречи", firstMeetingDate);
            Allure.attachment("Вторая дата встречи", secondMeetingDate);
        });

        fillForm(validUser, firstMeetingDate);

        String expectedFirstText = "Встреча успешно запланирована на " + firstMeetingDate;
        Allure.step("Проверка уведомления об успешном планировании первой встречи", () -> {
            SelenideElement firstNotification = $("[data-test-id='success-notification'] .notification__content");
            firstNotification.shouldBe(visible, Duration.ofSeconds(15));
            firstNotification.shouldHave(text(expectedFirstText));
        });

        Allure.step("Ожидание исчезновения уведомления", () -> {
            $("[data-test-id='success-notification']").shouldNotBe(visible, Duration.ofSeconds(15));
        });

        setDateField(secondMeetingDate);

        Allure.step("Проверка установки второй даты в поле", () -> {
            $("[data-test-id='date'] input")
                    .shouldHave(Condition.value(secondMeetingDate), Duration.ofSeconds(5));
        });

        Allure.step("Повторное нажатие кнопки «Запланировать»", () -> {
            $$(Selectors.byText("Запланировать")).findBy(visible).click();
        });

        Allure.step("Проверка всплывающего окна о перепланировании", () -> {
            $("[data-test-id='replan-notification']")
                    .shouldBe(visible, Duration.ofSeconds(15))
                    .shouldHave(text("У вас уже запланирована встреча на другую дату. Перепланировать?"));
        });

        Allure.step("Подтверждение перепланирования", () -> {
            $("[data-test-id='replan-notification']").$(Selectors.byText("Перепланировать")).click();
        });

        String expectedSecondText = "Встреча успешно запланирована на " + secondMeetingDate;
        Allure.step("Проверка уведомления об успешном перепланировании", () -> {
            $("[data-test-id='success-notification'] .notification__content")
                    .shouldBe(visible, Duration.ofSeconds(15))
                    .shouldHave(text(expectedSecondText));
        });
    }

    @Step("Заполнение формы планирования встречи")
    private void fillForm(DataGenerator.UserInfo user, String date) {
        Allure.step("Выбор города: " + user.getCity(), () -> {
            $("[data-test-id='city'] input").setValue(user.getCity().substring(0, 2));
            $$(".menu-item__control").findBy(exactText(user.getCity())).click();
        });

        setDateField(date);

        Allure.step("Заполнение имени и телефона", () -> {
            $("[data-test-id='name'] input").setValue(user.getName());
            $("[data-test-id='phone'] input").setValue(user.getPhone());
        });

        Allure.step("Принятие согласия и отправка формы", () -> {
            $("[data-test-id='agreement']").click();
            $$(Selectors.byText("Запланировать")).findBy(visible).click();
        });
    }

    @Step("Установка даты встречи на {0}")
    private void setDateField(String date) {
        $("[data-test-id='date'] input")
                .press(Keys.chord(Keys.SHIFT, Keys.HOME), Keys.BACK_SPACE)
                .setValue(date);
    }
}