package util;

public final class AppConfig {

    private static final AppConfig INSTANCE = new AppConfig();

    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    private AppConfig() {
        dbUrl = readConfig(
                "carRental.db.url",
                "CAR_RENTAL_DB_URL",
                "jdbc:mysql://localhost:3306/carrentalsystem?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
        dbUser = readConfig("carRental.db.user", "CAR_RENTAL_DB_USER", "root");
        dbPassword = readConfig("carRental.db.password", "CAR_RENTAL_DB_PASSWORD", "");
    }

    public static AppConfig getInstance() {
        return INSTANCE;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    private String readConfig(String propertyKey, String envKey, String defaultValue) {
        String propertyValue = System.getProperty(propertyKey);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }

        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }

        return defaultValue;
    }
}
