package application;

import model.UserProfile;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * NutriPlan — Application State Manager  (v2 — save fixed)
 * DUAL-MODE DESIGN
 *  1. SINGLETON SESSION  — instance methods (name, age, gender, height, weight, bmi)
 *     Used by redesigned screens via AppState.getInstance().
 *  2. STATIC PROFILE STORE — original static methods, fully backward-compatible.
 *
 * Save flow:
 *   AppState.getInstance().saveCurrentProfile()
 *     → calls buildAndSetCurrentProfile()  (constructs UserProfile from session fields)
 *     → calls addSavedProfile()            (adds to list + writes profiles.txt)
 *
 *  ► If your UserProfile has different setter names from the standard JavaBean
 *    pattern, update the seven setter calls inside buildAndSetCurrentProfile().
 */
public class AppState {

    // ═══════════════════════════════════════════════════════════════
    // SINGLETON
    // ═══════════════════════════════════════════════════════════════

    private static AppState instance;

    public static synchronized AppState getInstance() {
        if (instance == null) instance = new AppState();
        return instance;
    }

    private AppState() {}
    // ═══════════════════════════════════════════════════════════════
    // SESSION FIELDS
    // ═══════════════════════════════════════════════════════════════

    private String name   = "";
    private int    age    = 0;
    private String gender = "Male";
    private double height = 170.0;   // cm
    private double weight = 70.0;    // kg
    private double bmi    = 0.0;

    // ── Getters ──────────────────────────────────────────────────────

    public String getName()   { return name;   }
    public int    getAge()    { return age;    }
    public String getGender() { return gender; }
    public double getHeight() { return height; }
    public double getWeight() { return weight; }
    public double getBmi()    { return bmi;    }

    public String getBMICategory() {
        if (bmi <= 0)   return "Unknown";
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25.0) return "Normal";
        if (bmi < 30.0) return "Overweight";
        return "Obese";
    }

    // ── Setters ──────────────────────────────────────────────────────

    public void setName(String v)   { this.name   = v != null ? v.trim() : ""; }
    public void setAge(int v)       { this.age    = Math.max(0, v); }
    public void setGender(String v) { this.gender = v != null ? v : "Male"; }
    public void setHeight(double v) { this.height = v; }
    public void setWeight(double v) { this.weight = v; }
    public void setBmi(double v)    { this.bmi    = v; }

    // ── Helpers ──────────────────────────────────────────────────────

    /** True when enough session data exists to show ResultScreen / DietScreen. */
    public boolean hasValidSession() {
        return !name.isEmpty() && height > 0 && weight > 0 && bmi > 0;
    }

    /** Resets session to defaults. Does NOT touch the saved-profiles list. */
    public void clearSession() {
        name = ""; age = 0; gender = "Male";
        height = 170.0; weight = 70.0; bmi = 0.0;
        setCurrentProfile(null);
    }

    // ═══════════════════════════════════════════════════════════════
    // SAVE FLOW  —  session → UserProfile → file
    // ═══════════════════════════════════════════════════════════════

    /**
     * Main entry point called by the Save button in ResultScreen / DietScreen.
     *
     * Steps:
     *   1. Validates session (returns null early if empty)
     *   2. Constructs a UserProfile from the session fields
     *   3. Removes any previous profile with the same name (no duplicates)
     *   4. Adds the new profile to the list and writes profiles.txt
     *   5. Returns the saved profile so the caller can show a confirmation toast
     *
     * @return the saved UserProfile, or null if the session was invalid / saving failed
     */
    public UserProfile saveCurrentProfile() {
        if (!hasValidSession()) {
            System.err.println("[AppState] saveCurrentProfile: session is not valid — nothing saved.");
            return null;
        }

        try {
            buildAndSetCurrentProfile();
        } catch (Exception e) {
            System.err.println("[AppState] buildAndSetCurrentProfile failed: " + e.getMessage());
            return null;
        }

        UserProfile profile = getCurrentProfile();
        if (profile == null) {
            System.err.println("[AppState] saveCurrentProfile: profile is null after build — nothing saved.");
            return null;
        }

        removeDuplicateByName(name);   // replace previous entry with same name
        addSavedProfile(profile);      // add + persist to disk

        System.out.println("[AppState] Profile saved: " + name + "  BMI=" + bmi);
        return profile;
    }

    /**
     * Constructs a UserProfile from the current session fields and stores it
     * as the currentProfile property.
     * ► ADAPT SETTER NAMES IF NEEDED
     *   If your UserProfile uses different method names (e.g. setFullName instead
     *   of setName), update the calls below. The try-catch per setter means one
     *   missing setter will not block the others from being set.
     */
    public void buildAndSetCurrentProfile() {
        UserProfile p = new UserProfile();

        trySet(p, "setName",   name);
        trySet(p, "setAge",    age);
        trySet(p, "setGender", gender);
        trySet(p, "setHeightCm", height);
        trySet(p, "setweightKg", weight);
        trySet(p, "setBmi",    bmi);

        setCurrentProfile(p);
    }

    /**
     * Loads a saved UserProfile into the session fields so that
     * ResultScreen / DietScreen can render it via getInstance().getXxx().
     * Also sets it as currentProfile.
     */
    public void loadFromProfile(UserProfile p) {
        if (p == null) return;
        try { name   = p.getName();   } catch (Exception ignored) {}
        try { age    = p.getAge();    } catch (Exception ignored) {}
        try { gender = p.getGender(); } catch (Exception ignored) {}
        try { height = p.getHeightCm(); } catch (Exception ignored) {}
        try { weight = p.getWeightKg(); } catch (Exception ignored) {}
        try { bmi    = p.getBmi();    } catch (Exception ignored) {}
        setCurrentProfile(p);
    }

    // ═══════════════════════════════════════════════════════════════
    // ORIGINAL STATIC PROFILE STORE  (backward compatible)
    // ═══════════════════════════════════════════════════════════════

    private static final ObjectProperty<UserProfile> currentProfile
        = new SimpleObjectProperty<>();
    private static List<UserProfile> savedProfiles = new ArrayList<>();
    private static final String PROFILES_FILE = "profiles.txt";

    // ── Current profile ───────────────────────────────────────────────

    public static UserProfile getCurrentProfile()                    { return currentProfile.get(); }
    public static void setCurrentProfile(UserProfile profile)        { currentProfile.set(profile); }
    public static ObjectProperty<UserProfile> currentProfileProperty(){ return currentProfile; }

    // ── Saved profiles CRUD ───────────────────────────────────────────

    /** Returns a defensive copy — mutating the result has no effect on the store. */
    public static List<UserProfile> getSavedProfiles() { return new ArrayList<>(savedProfiles); }

    /** Adds a profile to memory and immediately writes profiles.txt. */
    public static void addSavedProfile(UserProfile profile) {
        if (profile == null) return;
        savedProfiles.add(profile);
        saveProfilesToFile();
    }

    /** Removes by object reference and persists. */
    public static void removeSavedProfile(UserProfile profile) {
        if (savedProfiles.remove(profile)) saveProfilesToFile();
    }

    /** Removes all entries whose name matches (case-insensitive) and persists. */
    public static void removeDuplicateByName(String name) {
        if (name == null || name.isEmpty()) return;
        boolean changed = savedProfiles.removeIf(p -> {
            try { return name.equalsIgnoreCase(p.getName()); }
            catch (Exception e) { return false; }
        });
        if (changed) saveProfilesToFile();
    }

    /** Alias of removeDuplicateByName — used by SavedProfilesScreen delete handler. */
    public static void deleteProfileByName(String name) {
        removeDuplicateByName(name);
    }

    /** Wipes in-memory list and deletes profiles.txt. */
    public static void clearAllProfiles() {
        savedProfiles.clear();
        new File(PROFILES_FILE).delete();
    }

    // ── File I/O ──────────────────────────────────────────────────────
    private static void saveProfilesToFile() {
        try (ObjectOutputStream oos =
                new ObjectOutputStream(new FileOutputStream(PROFILES_FILE))) {
            oos.writeObject(savedProfiles);
        } catch (IOException e) {
            System.err.println("[AppState] saveProfilesToFile failed: " + e.getMessage());
        }
    }

    /**
     * Call once from Main.java start() before the first screen is shown:
     *   AppState.loadProfilesFromFile();
     */
    @SuppressWarnings("unchecked")
    public static void loadProfilesFromFile() {
        File file = new File(PROFILES_FILE);
        if (!file.exists()) { savedProfiles = new ArrayList<>(); return; }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            savedProfiles = (obj instanceof List) ? (List<UserProfile>) obj : new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[AppState] loadProfilesFromFile failed: " + e.getMessage());
            savedProfiles = new ArrayList<>();
        }
    }

    // ── Adapter format for SavedProfilesScreen ────────────────────────

    /**
     * Returns saved profiles as String arrays:
     *  [0] name  [1] gender  [2] age  [3] category  [4] bmi  [5] height  [6] weight
     */
    public static List<String[]> getSavedProfilesAsArrays() {
        List<String[]> result = new ArrayList<>();
        for (UserProfile p : savedProfiles) {
            try {
                double bmiVal = 0;
                try { bmiVal = p.getBmi(); } catch (Exception ignored) {}

                String pName   = "Unknown", pGender = "—", pAge = "—",
                       pHeight = "—",       pWeight = "—";

                try { pName   = nonNull(p.getName());                           } catch (Exception ignored) {}
                try { pGender = nonNull(p.getGender());                         } catch (Exception ignored) {}
                try { pAge    = String.valueOf(p.getAge());                     } catch (Exception ignored) {}
                try { pHeight = String.format("%.0f", p.getHeightCm());          } catch (Exception ignored) {}
                try { pWeight = String.format("%.0f", p.getWeightKg());          } catch (Exception ignored) {}

                result.add(new String[]{
                    pName, pGender, pAge,
                    bmiCategoryStr(bmiVal),
                    bmiVal > 0 ? String.format("%.1f", bmiVal) : "—",
                    pHeight, pWeight
                });
            } catch (Exception e) {
                System.err.println("[AppState] Skipping corrupt profile: " + e.getMessage());
            }
        }
        return result;
    }

    // ═══════════════════════════════════════════════════════════════
    // PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Reflectively calls a single-arg setter on UserProfile.
     * Supports String, int/Integer, double/Double parameter types.
     */
    private static void trySet(UserProfile p, String setter, Object value) {
        try {
            if (value instanceof String) {
                p.getClass().getMethod(setter, String.class).invoke(p, value);
            } else if (value instanceof Integer) {
                try {
                    p.getClass().getMethod(setter, int.class).invoke(p, value);
                } catch (NoSuchMethodException e) {
                    p.getClass().getMethod(setter, Integer.class).invoke(p, value);
                }
            } else if (value instanceof Double) {
                try {
                    p.getClass().getMethod(setter, double.class).invoke(p, value);
                } catch (NoSuchMethodException e) {
                    p.getClass().getMethod(setter, Double.class).invoke(p, value);
                }
            }
        } catch (Exception e) {
            System.err.println("[AppState] trySet(" + setter + ", " + value + ") failed: " + e.getMessage());
        }
    }
    private static String bmiCategoryStr(double bmi) {
        if (bmi <= 0)   return "Unknown";
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25.0) return "Normal";
        if (bmi < 30.0) return "Overweight";
        return "Obese";
    }

    private static String nonNull(String s) { return s != null ? s : "—"; }
}