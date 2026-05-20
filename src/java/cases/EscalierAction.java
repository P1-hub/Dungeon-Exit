package cases;

public enum EscalierAction {
    MONTER("Monter"),
    DESCENDRE("Descendre");

    public final String action;

    EscalierAction(String action) {
        this.action = action;
    }
}
