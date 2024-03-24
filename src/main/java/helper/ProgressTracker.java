package helper;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Eine Hilfsklasse zur Verfolgung des Fortschritts.
 * Bietet Methoden zum Festlegen des Gesamtfortschritts und zum Aktualisieren des aktuellen Fortschritts sowie zum Abrufen des Fortschrittsstatus.
 *
 * @author Abrorkhon Azimov
 */
public class ProgressTracker {
    private int total;
    private final AtomicInteger current;

    /**
     * Konstruiert ein ProgressTracker-Objekt mit dem angegebenen Gesamtfortschritt.
     *
     * @param total der Gesamtfortschritt
     */
    public ProgressTracker(int total) {
        this.total = total;
        this.current = new AtomicInteger(0);
    }

    /**
     * Setzt den Gesamtfortschritt.
     *
     * @param total der Gesamtfortschritt
     */
    public void setTotal(int total) {
        this.total = total;
    }

    /**
     * Aktualisiert den aktuellen Fortschritt.
     *
     * @param current der aktuelle Fortschritt
     */
    public void updateProgress(int current) {
        this.current.set(current);
    }

    /**
     * Ruft den initialen Fortschrittsstatus im JSON-Format ab.
     *
     * @return der initiale Fortschrittsstatus
     */
    public String getInitialProgressStatus() {
        // JSON representation for initial progress
        return "{\"total\":" + total + ",\"current\":" + current.get() + "}";
    }

    /**
     * Ruft den aktuellen Fortschrittsstatus im JSON-Format ab.
     *
     * @return der aktuelle Fortschrittsstatus
     */
    public String getProgressStatus() {
        // JSON representation for current progress
        float progress = (current.get() / (float) total) * 100;
        return "{\"progress\":" + progress + "}";
    }
}