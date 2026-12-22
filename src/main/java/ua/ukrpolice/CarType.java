package ua.ukrpolice;

/** Усі моделі авто: тип кузова, колір і чи це поліція. */
public enum CarType {
    POLICE_SEDAN("police_sedan", Body.SEDAN, 0xF2F2F2, true),
    POLICE_SUV("police_suv", Body.SUV, 0xF2F2F2, true),
    POLICE_VAN("police_van", Body.VAN, 0xF2F2F2, true),
    CIVIL_SEDAN("civil_sedan", Body.SEDAN, 0xA81E22, false),
    CIVIL_SUV("civil_suv", Body.SUV, 0x2B2D33, false),
    CIVIL_VAN("civil_van", Body.VAN, 0xE0A81C, false);

    public enum Body { SEDAN, SUV, VAN }

    public final String id;
    public final Body body;
    public final int color;
    public final boolean police;

    CarType(String id, Body body, int color, boolean police) {
        this.id = id;
        this.body = body;
        this.color = color;
        this.police = police;
    }

    public static CarType byIndex(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
