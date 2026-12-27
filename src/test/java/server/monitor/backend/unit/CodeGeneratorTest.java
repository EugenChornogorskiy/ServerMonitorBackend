package server.monitor.backend.unit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import server.monitor.backend.services.CodeGenerator;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

public class CodeGeneratorTest {

    private static final Pattern VALID_CODE = Pattern.compile("^[A-HJKMNP-Z2-9]{8}$");
    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    private final CodeGenerator codeGenerator = new CodeGenerator();

    @Test
    void generate_returnsCodeOfLength8() {
        assertEquals(8, codeGenerator.generate().length());
    }

    @Test
    void generate_usesOnlyAllowedCharacters() {
        for (int i = 0; i < 1_000; i++) {
            String code = codeGenerator.generate();
            assertTrue(VALID_CODE.matcher(code).matches(), "Invalid code: " + code);
        }
    }

    @Test
    void generate_neverContainsAmbiguousCharacters() {
        for (int i = 0; i < 1_000; i++) {
            String code = codeGenerator.generate();
            assertFalse(code.matches(".*[01OIL].*"), "Ambiguous char in: " + code);
        }
    }

    @Test
    void generate_producesUniqueCodes() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            codes.add(codeGenerator.generate());
        }
        assertEquals(1_000, codes.size());
    }

    @Test
    void generate_coversWholeAlphabet() {
        Set<Character> seen = new HashSet<>();
        for (int i = 0; i < 2_000; i++) {
            for (char c : codeGenerator.generate().toCharArray()) {
                seen.add(c);
            }
        }
        assertEquals(ALPHABET.length(), seen.size());
    }

    @ParameterizedTest
    @CsvSource({
            "abcd1234,    ABCD1234",
            "'  abcd  ',  ABCD",
            "AbCd,        ABCD",
            "ABCD,        ABCD"
    })
    void normalize_trimsAndUppercases(String input, String expected) {
        assertEquals(expected, CodeGenerator.normalize(input));
    }

    @Test
    void normalize_returnsNullForNull() {
        assertNull(CodeGenerator.normalize(null));
    }

    @Test
    void normalize_returnsEmptyForBlank() {
        assertEquals("", CodeGenerator.normalize("   "));
    }
}
