package syncqubits.ai.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.TimeZone;

@Configuration
public class JacksonConfig {

    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    private static final String IST_TIMEZONE = "Asia/Kolkata";
    private static final ZoneId IST_ZONE = ZoneId.of(IST_TIMEZONE);

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();

        // Module supporting Java time
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        // Custom deserializer that accepts multiple date-time formats
        javaTimeModule.addDeserializer(
                LocalDateTime.class,
                new FlexibleLocalDateTimeDeserializer()
        );

        // Serializer: consistent ISO output without timezone
        javaTimeModule.addSerializer(
                LocalDateTime.class,
                new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT))
        );

        // Register the Java Time module
        objectMapper.registerModule(javaTimeModule);

        // Configure serialization settings
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.setTimeZone(TimeZone.getTimeZone(IST_ZONE));

        return objectMapper;
    }

    /**
     * Custom deserializer that accepts multiple LocalDateTime formats:
     * - ISO 8601 format: "2025-12-15T10:00:00"
     * - Space-separated format: "2025-12-15 10:00:00"
     * - ISO with milliseconds: "2025-12-15T10:00:00.123"
     * - ISO with timezone: "2025-12-15T10:00:00Z"
     */
    private static class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

        private static final DateTimeFormatter[] FORMATTERS = {
                DateTimeFormatter.ISO_DATE_TIME,                           // "2025-12-15T10:00:00"
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),        // "2025-12-15 10:00:00"
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"),  // "2025-12-15T10:00:00.123"
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),    // "2025-12-15 10:00:00.123"
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")       // "2025-12-15T10:00:00"
        };

        @Override
        public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            String dateTimeString = p.getText();

            if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
                return null;
            }

            // Try each formatter in order
            for (DateTimeFormatter formatter : FORMATTERS) {
                try {
                    return LocalDateTime.parse(dateTimeString.trim(), formatter);
                } catch (DateTimeParseException e) {
                    // Continue to next formatter
                }
            }

            // If none of the formatters work, throw a descriptive error
            throw new IOException(
                    "Unable to parse LocalDateTime from string: '" + dateTimeString + "'. " +
                            "Accepted formats: 'yyyy-MM-dd HH:mm:ss' or 'yyyy-MM-ddTHH:mm:ss'"
            );
        }
    }

    // New: expose a Clock bean set to Asia/Kolkata for injection elsewhere
    @Bean
    public Clock kolkataClock() {
        return Clock.system(IST_ZONE);
    }

    // New: convenience utility to get current LocalDateTime in Asia/Kolkata
    public static LocalDateTime nowInKolkata() {
        return LocalDateTime.now(IST_ZONE);
    }
}