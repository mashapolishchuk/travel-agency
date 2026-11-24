package com.epam.finaltask.i18n;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class MessageKeysParityTest {

    private static final Path MAIN = Path.of("src/main");
    private static final Pattern CYRILLIC = Pattern.compile("[\\u0400-\\u04FF]");
    private static final Pattern TEMPLATE_KEY = Pattern.compile("#\\{\\s*([A-Za-z][\\w.\\-]*)");
    private static final Pattern TEMPLATE_DYNAMIC_KEY = Pattern.compile("#\\{\\s*\\|([A-Za-z][\\w.\\-]*)\\.\\$\\{");
    private static final Pattern JAVA_KEY = Pattern.compile(
            "\"((?:error\\.business|flash|enum)\\.[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)*)\"");
    private static final Pattern ANNOTATION_KEY = Pattern.compile("\\{(validation\\.[A-Za-z0-9_.]+)}");
    private static final Pattern ARG = Pattern.compile("\\{(\\d+)}");

    private static final Set<String> ENUM_GROUPS = Set.of(
            "enum.country", "enum.tourType", "enum.mealPlan", "enum.hotelRating",
            "enum.transfer", "enum.voucherStatus", "enum.role");

    private static Properties load(String name) throws IOException {
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(MAIN.resolve("resources").resolve(name));
             InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }

    private static List<Path> files(Path root, String extension) throws IOException {
        try (Stream<Path> stream = Files.walk(root)) {
            return stream.filter(p -> p.toString().endsWith(extension)).toList();
        }
    }

    @Test
    void allBundlesHaveIdenticalKeys() throws IOException {
        Set<String> base = new TreeSet<>(load("messages.properties").stringPropertyNames());
        Set<String> en = new TreeSet<>(load("messages_en.properties").stringPropertyNames());
        Set<String> uk = new TreeSet<>(load("messages_uk.properties").stringPropertyNames());

        assertThat(en).as("messages_en vs messages").isEqualTo(base);
        assertThat(uk).as("messages_uk vs messages_en").isEqualTo(en);
    }

    @Test
    void baseBundleIsEnglishFallback() throws IOException {
        Properties base = load("messages.properties");
        Properties en = load("messages_en.properties");
        assertThat(base.stringPropertyNames())
                .allSatisfy(key -> assertThat(base.getProperty(key)).isEqualTo(en.getProperty(key)));
    }

    @Test
    void valuesAreNotBlankAndArgumentsMatch() throws IOException {
        Properties en = load("messages_en.properties");
        Properties uk = load("messages_uk.properties");

        List<String> problems = new ArrayList<>();
        for (String key : en.stringPropertyNames()) {
            String enValue = en.getProperty(key);
            String ukValue = uk.getProperty(key);
            if (enValue.isBlank() || ukValue.isBlank()) {
                problems.add("blank: " + key);
            }
            if (enValue.contains("'") || ukValue.contains("'")) {
                problems.add("straight apostrophe: " + key);
            }
            if (!args(enValue).equals(args(ukValue))) {
                problems.add("argument mismatch: " + key);
            }
            if (CYRILLIC.matcher(enValue).find()) {
                problems.add("Cyrillic in English text: " + key);
            }
        }
        assertThat(problems).isEmpty();
    }

    @Test
    void everyKeyUsedInTemplatesExists() throws IOException {
        Set<String> defined = load("messages_uk.properties").stringPropertyNames();
        List<String> missing = new ArrayList<>();

        for (Path template : files(MAIN.resolve("resources/templates"), ".html")) {
            String content = Files.readString(template);
            Matcher plain = TEMPLATE_KEY.matcher(content);
            while (plain.find()) {
                if (!defined.contains(plain.group(1))) {
                    missing.add(template.getFileName() + " -> " + plain.group(1));
                }
            }
            Matcher dynamic = TEMPLATE_DYNAMIC_KEY.matcher(content);
            while (dynamic.find()) {
                if (!ENUM_GROUPS.contains(dynamic.group(1))) {
                    missing.add(template.getFileName() + " -> unknown dynamic group " + dynamic.group(1));
                }
            }
        }
        assertThat(missing).isEmpty();
    }

    @Test
    void everyKeyUsedInJavaAndAnnotationsExists() throws IOException {
        Set<String> defined = load("messages_uk.properties").stringPropertyNames();
        List<String> missing = new ArrayList<>();

        for (Path source : files(MAIN.resolve("java"), ".java")) {
            String content = Files.readString(source);
            Matcher key = JAVA_KEY.matcher(content);
            while (key.find()) {
                if (!defined.contains(key.group(1))) {
                    missing.add(source.getFileName() + " -> " + key.group(1));
                }
            }
            Matcher annotation = ANNOTATION_KEY.matcher(content);
            while (annotation.find()) {
                if (!defined.contains(annotation.group(1))) {
                    missing.add(source.getFileName() + " -> " + annotation.group(1));
                }
            }
        }
        assertThat(missing).isEmpty();
    }

    @Test
    void errorHttpKeysExist() throws IOException {
        Set<String> defined = load("messages_uk.properties").stringPropertyNames();
        assertThat(defined).contains(
                "error.http.400", "error.http.400.params", "error.http.401", "error.http.403", "error.http.404",
                "error.http.405", "error.http.415", "error.http.500", "error.http.default");
    }

    @Test
    void enumConstantsHaveTranslations() throws IOException {
        Set<String> defined = load("messages_uk.properties").stringPropertyNames();
        List<String> missing = new ArrayList<>();
        check(defined, missing, "enum.country.", com.epam.finaltask.model.enums.CountryType.class);
        check(defined, missing, "enum.tourType.", com.epam.finaltask.model.enums.TourType.class);
        check(defined, missing, "enum.mealPlan.", com.epam.finaltask.model.enums.HotelMealPlan.class);
        check(defined, missing, "enum.hotelRating.", com.epam.finaltask.model.enums.HotelRating.class);
        check(defined, missing, "enum.transfer.", com.epam.finaltask.model.enums.TransferType.class);
        check(defined, missing, "enum.voucherStatus.", com.epam.finaltask.model.enums.VoucherStatus.class);
        check(defined, missing, "enum.role.", com.epam.finaltask.model.enums.UserRole.class);
        assertThat(missing).isEmpty();
    }

    @Test
    void templatesContainNoHardcodedCyrillicText() throws IOException {
        List<String> offenders = new ArrayList<>();
        for (Path template : files(MAIN.resolve("resources/templates"), ".html")) {
            String withoutComments = Files.readString(template)
                    .replaceAll("(?s)<!--.*?-->", "")
                    .replaceAll("(?s)/\\*(?!\\[\\[).*?\\*/", "")
                    .replaceAll("(?m)^\\s*//.*$", "");
            if (CYRILLIC.matcher(withoutComments).find()) {
                offenders.add(template.getFileName().toString());
            }
        }
        assertThat(offenders).isEmpty();
    }

    @Test
    void javaSourcesContainNoHardcodedCyrillicStrings() throws IOException {
        Pattern literal = Pattern.compile("\"[^\"\\n]*[\\u0400-\\u04FF][^\"\\n]*\"");
        List<String> offenders = new ArrayList<>();
        for (Path source : files(MAIN.resolve("java"), ".java")) {
            for (String line : Files.readAllLines(source)) {
                String trimmed = line.trim();
                if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                    continue;
                }
                if (literal.matcher(trimmed).find()) {
                    offenders.add(source.getFileName() + ": " + trimmed);
                }
            }
        }
        assertThat(offenders).isEmpty();
    }

    private static <E extends Enum<E>> void check(Set<String> defined, List<String> missing, String prefix, Class<E> type) {
        for (E constant : type.getEnumConstants()) {
            if (!defined.contains(prefix + constant.name())) {
                missing.add(prefix + constant.name());
            }
        }
    }

    private static Set<String> args(String value) {
        Matcher matcher = ARG.matcher(value);
        return matcher.results().map(r -> r.group(1)).collect(Collectors.toCollection(TreeSet::new));
    }
}
