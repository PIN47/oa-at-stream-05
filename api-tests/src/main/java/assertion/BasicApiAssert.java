package assertion;

import io.restassured.response.Response;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;


public class BasicApiAssert extends AbstractAssert<BasicApiAssert, Response> {
    public BasicApiAssert(Response actual) {
        super(actual, BasicApiAssert.class);
    }

    public static BasicApiAssert assertThat(Response actual) {
        return new BasicApiAssert(actual);
    }

    public BasicApiAssert statusCodeIsEqual(int code){
        Assertions.assertThat(actual.statusCode())
                .as("Status code must be queals to %d".formatted(code))
                .isEqualTo(code);

        return this;
    }

    public BasicApiAssert bodyFieldExsists(String path) {
        Assertions.assertThat(actual.jsonPath().getString(path))
                .isNotNull();

        return this;
    }
    public BasicApiAssert bodyFieldEquals(String path, String value) {
        Assertions.assertThat(actual.jsonPath().getString(path))
                .as("Field by path %s must be equals '%s'".formatted(path, value))
                .isEqualToIgnoringCase(value);

        return this;
    }

    public BasicApiAssert listIsEmpty(String path) {
        Assertions.assertThat(actual.jsonPath().getList(path))
                .isEmpty();

        return this;
    }

    //Проверка боди на искомую фразу
    public BasicApiAssert bodyTextExsists(String str) {
        Assertions.assertThat(actual.body().asString())
                .containsIgnoringCase(str);

        return this;

    }

    public BasicApiAssert listContains(String path, Integer expected) {
        Assertions.assertThat(actual.jsonPath().getList(path))
                .as("List at path '%s' must contain %d".formatted(path, expected))
                .contains(expected);

        return this;


    }


}
