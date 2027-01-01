package mh;

public enum Mod {
    KillAura("Combat",4.0,3,6,.1), Triggerbot("Combat"), AimAssist("Combat",4,1,15,1), AutoClicker("Combat",10,1,20,1),
    Criticals("Combat"), WTap("Combat"), NoKnockback("Combat"), Hitbox("Combat",1,.1,3,.1), Reach("Combat",4.5,3,6,.1),
    Fly("Move",.05,.02,.5,.01), NoFall("Move"),
    AutoEat("Player",14,1,19,1), FastBreak("Player"),
    PlayerESP("Render"), FullBright("Render"),
    ArrayList("HUD"), TargetHUD("HUD"), FPS("HUD"), CPS("HUD"), Keystrokes("HUD"), ArmorHUD("HUD"), PotionHUD("HUD"), Notifications("HUD"),
    SpinAura("Combat",4.5,3,6,.1), AutoTotem("Combat"),
    Speed("Move",.4,.2,1,.05), Sprint("Move"), Step("Move",1.5,1,3,.5), Spider("Move"), HighJump("Move",.7,.5,1.5,.1), AirJump("Move"), Jesus("Move"), Glide("Move"),
    Scaffold("Player"), FastPlace("Player"), AutoRespawn("Player"),
    Freecam("Render",.5,.1,2,.1), Xray("Render"), Tracers("Render"), HitboxView("Render");

    public final String cat;
    public final double min, max, step;
    public double value;
    public boolean on;
    public int key = -1;

    Mod(String cat) { this(cat,0,0,0,0); }
    Mod(String cat, double v, double min, double max, double step) {
        this.cat = cat; value = v; this.min = min; this.max = max; this.step = step;
    }
    public void change(int dir) {
        value = Math.round(Math.max(min, Math.min(max, value + dir * step)) * 100) / 100.0;
    }
}
