package io.cdpi.trustregistry.config;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class AdminOperatorsTest {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
    private static final String ALICE = ENCODER.encode("alice-long-password");
    private static final String BOB = ENCODER.encode("bob-long-password!");

    @Test
    void loadsOneUserPerLineIgnoringCommentsAndBlankLines() {
        List<UserDetails> ops = AdminOperators.parse(
            List.of("# operators", "", "alice:" + ALICE, "  bob:" + BOB + "  "), "REGISTRY_ADMIN");
        assertEquals(List.of("alice", "bob"), ops.stream().map(UserDetails::getUsername).toList());
        assertTrue(ENCODER.matches("alice-long-password", ops.get(0).getPassword()));
        assertTrue(ops.get(1).getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_REGISTRY_ADMIN")));
    }

    @Test
    void acceptsHtpasswdStyleY2Hash() {
        String y = ALICE.replaceFirst("^\\$2a\\$", "\\$2y\\$");
        assertEquals(1, AdminOperators.parse(List.of("alice:" + y), "REGISTRY_ADMIN").size());
    }

    @Test
    void rejectsPlaintextPasswordWithoutEchoingIt() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
            () -> AdminOperators.parse(List.of("alice:plain-secret-value"), "REGISTRY_ADMIN"));
        assertFalse(e.getMessage().contains("plain-secret-value"));
    }

    @Test
    void rejectsMalformedDuplicateAndEmptyFiles() {
        assertThrows(IllegalStateException.class, () -> AdminOperators.parse(List.of("no-colon-here"), "R"));
        assertThrows(IllegalStateException.class, () -> AdminOperators.parse(List.of(":" + ALICE), "R"));
        assertThrows(IllegalStateException.class, () -> AdminOperators.parse(List.of("alice:" + ALICE, "alice:" + BOB), "R"));
        assertThrows(IllegalStateException.class, () -> AdminOperators.parse(List.of("# only a comment", ""), "R"));
        assertThrows(IllegalStateException.class, () -> AdminOperators.parse(List.of("ad min :" + ALICE), "R"));
    }

    @Test
    void loadReadsAFileAndReportsAnUnreadableOne(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("operators");
        Files.writeString(f, "alice:" + ALICE + "\n");
        assertEquals(1, AdminOperators.load(f, "REGISTRY_ADMIN").size());
        assertThrows(IllegalStateException.class, () -> AdminOperators.load(dir.resolve("missing"), "REGISTRY_ADMIN"));
    }
}
