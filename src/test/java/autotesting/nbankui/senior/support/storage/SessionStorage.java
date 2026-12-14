package autotesting.nbankui.senior.support.storage;

import autotesting.nbankapi.iteration2.senior.models.admin.CreateUserRequestDto;
import autotesting.nbankapi.iteration2.senior.specs.RequestSpecs;
import io.restassured.specification.RequestSpecification;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class SessionStorage {
    private static final ThreadLocal<LinkedHashMap<CreateUserRequestDto, RequestSpecification>> USER_SPECS =
            ThreadLocal.withInitial(LinkedHashMap::new);

    private SessionStorage() {
    }

    public static void addUsers(List<CreateUserRequestDto> users) {
        for (CreateUserRequestDto user : users) {
            USER_SPECS.get().put(user, RequestSpecs.authAsUser(user.getUsername(), user.getPassword()));
        }
    }

    /**
     * Возвращаем объект CreateUserRequestDto по его порядковому номеру в списке созданных пользователей.
     *
     * @param number Порядковый номер, начиная с 1 (а не с 0).
     * @return Объект CreateUserRequestDto, соответствующий указанному порядковому номеру.
     */
    public static CreateUserRequestDto getUser(int number) {
        checkNumber(number);
        return new ArrayList<>(USER_SPECS.get().keySet()).get(number - 1);
    }

    public static CreateUserRequestDto getUser() {
        return getUser(1);
    }

    public static RequestSpecification getSpec(int number) {
        checkNumber(number);
        return new ArrayList<>(USER_SPECS.get().values()).get(number - 1);
    }

    public static RequestSpecification getSpec() {
        return getSpec(1);
    }

    public static void clear() {
        USER_SPECS.remove();
    }

    private static void checkNumber(int number) {
        int size = USER_SPECS.get().size();
        if (number < 1 || number > size) {
            throw new IllegalStateException(
                    "Requested user №" + number + ", there are " + size + " in the session. "
                            + "Check @UserSession in the test");
        }
    }
}
