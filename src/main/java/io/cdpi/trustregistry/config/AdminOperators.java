package io.cdpi.trustregistry.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Loads one administrator per line from a file of "username:bcrypt-hash" entries (the format written by
 * {@code htpasswd -nbB}). Each operator signs in with their own login, so admin actions can be traced to a person
 * and one operator can be removed without rotating a shared password. Messages name the line, never the hash.
 */
public final class AdminOperators {
    private AdminOperators() { }

    private static final Pattern BCRYPT_HASH = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./0-9A-Za-z]{53}$");

    public static List<UserDetails> load(Path file, String role) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("ADMIN_OPERATORS_FILE (registry.admin.operators-file) cannot be read");
        }
        return parse(lines, role);
    }

    static List<UserDetails> parse(List<String> lines, String role) {
        List<UserDetails> operators = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int colon = line.indexOf(':');
            if (colon <= 0) {
                throw new IllegalStateException("Operators file line " + (i + 1) + " must be 'username:bcrypt-hash'");
            }
            String username = line.substring(0, colon);
            String hash = line.substring(colon + 1);
            // username rules are the same as for the single admin; a valid dummy password stands in for the hash
            AdminCredentials.validate(username, "x".repeat(AdminCredentials.MIN_PASSWORD_CHARS));
            if (!BCRYPT_HASH.matcher(hash).matches()) {
                throw new IllegalStateException("Operators file line " + (i + 1) + " must hold a BCrypt hash ($2a$, $2b$ or $2y$)");
            }
            if (!seen.add(username)) {
                throw new IllegalStateException("Operators file line " + (i + 1) + " repeats the operator '" + username + "'");
            }
            operators.add(User.withUsername(username).password(hash).roles(role).build());
        }
        if (operators.isEmpty()) {
            throw new IllegalStateException("Operators file lists no operators");
        }
        return operators;
    }
}
