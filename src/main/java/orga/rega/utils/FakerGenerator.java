package orga.rega.utils;

import com.github.javafaker.Faker;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class FakerGenerator {
    private final Faker faker;

    public FakerGenerator() {
        this.faker = new Faker(new Locale("en"));
    }

    // Interpret strings like "faker:firstName" or "faker:email"
    public String generate(String input) {
        if (input == null) return null;
        if (!input.startsWith("faker:")) return input;
        String key = input.substring("faker:".length()).toLowerCase();
        switch (key) {
            case "firstname": return faker.name().firstName();
            case "lastname": return faker.name().lastName();
            case "fullname": return faker.name().fullName();
            case "email": return faker.internet().emailAddress();
            case "phone": return faker.phoneNumber().phoneNumber();
            case "address": return faker.address().fullAddress();
            case "city": return faker.address().city();
            case "company": return faker.company().name();
            case "username": return faker.name().username();
            default: return faker.lorem().word(); // fallback
        }
    }

    // Helper: expand a map of values (apply faker when needed)
    public Map<String, String> expandMap(Map<String, String> input) {
        Map<String,String> out = new HashMap<>();
        for (Map.Entry<String,String> e : input.entrySet()) {
            out.put(e.getKey(), generate(e.getValue()));
        }
        return out;
    }
}
