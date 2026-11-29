package pl.antekwiertarka.yngclient.module.visuals;

import pl.antekwiertarka.yngclient.module.Category;
import pl.antekwiertarka.yngclient.module.Module;

public class AmbienceModule extends Module {
    public enum TimeMode {
        DAY("Dzień", 1000L),
        SUNSET("Zachód", 12500L),
        NIGHT("Noc", 18000L);

        private final String label;
        private final long timeOfDay;

        TimeMode(String label, long timeOfDay) {
            this.label = label;
            this.timeOfDay = timeOfDay;
        }

        public String getLabel() {
            return label;
        }

        public long getTimeOfDay() {
            return timeOfDay;
        }
    }

    public enum WeatherMode {
        CLEAR("Czyste niebo"),
        RAIN("Deszcz"),
        THUNDER("Burza");

        private final String label;

        WeatherMode(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private TimeMode timeMode = TimeMode.NIGHT;
    private WeatherMode weatherMode = WeatherMode.CLEAR;

    public AmbienceModule() {
        super(
            "Ambience",
            "Zmienia lokalnie porę dnia i pogodę tylko dla Ciebie.",
            Category.VISUALS
        );
    }

    public void cycleTimeMode() {
        TimeMode[] values = TimeMode.values();
        this.timeMode = values[(this.timeMode.ordinal() + 1) % values.length];
    }

    public void cycleWeatherMode() {
        WeatherMode[] values = WeatherMode.values();
        this.weatherMode = values[(this.weatherMode.ordinal() + 1) % values.length];
    }

    public TimeMode getTimeMode() {
        return timeMode;
    }

    public WeatherMode getWeatherMode() {
        return weatherMode;
    }
}
