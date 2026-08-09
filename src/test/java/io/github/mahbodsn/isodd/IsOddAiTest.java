package io.github.mahbodsn.isodd;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IsOddAiTest {

    @ParameterizedTest
    @CsvSource({
            "true, true",
            "'True.', true",
            "ODD, true",
            "'The number is odd, so true.', true",
            "false, false",
            "'false.', false",
            "even, false",
            "'It is even.', false",
    })
    void parsesVerdictFromVariousPhrasings(String aiResponse, boolean expected) throws Exception {
        assertEquals(expected, invokeParseVerdict(aiResponse));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "maybe", "true and false"})
    void throwsWhenResponseIsUnparseable(String aiResponse) {
        assertThrows(Exception.class, () -> invokeParseVerdict(aiResponse));
    }

    @Test
    void throwsOnNullResponse() {
        assertThrows(Exception.class, () -> invokeParseVerdict(null));
    }

    private boolean invokeParseVerdict(String content) throws Exception {
        Method method = IsOddAi.class.getDeclaredMethod("parseVerdict", String.class);
        method.setAccessible(true);
        try {
            return (boolean) method.invoke(null, content);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw (Exception) e.getCause();
        }
    }
}
