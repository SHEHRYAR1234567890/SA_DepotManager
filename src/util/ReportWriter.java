/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package util;

import model.Parcel;
import model.ParcelMap;
import model.Worker;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Writes the end-of-day report: collected parcels (and their fees, if
 * known), uncollected parcels, and summary counts/totals.
 *
 * Since the ParcelMap only tracks whether a parcel is collected (not the
 * fee it was collected for), the report recomputes each collected
 * parcel's fee afresh using {@link Worker#calculateFee}, via a
 * short-lived Worker instance, so the report and the live processing use
 * exactly the same, single formula.
 */
public final class ReportWriter {

    private ReportWriter() {
        // utility class: no instances
    }

    /**
     * Writes the end-of-day report to the given file, using UTF-8 encoding.
     * The report contains, in this order:
     *   - a heading line "=== END OF DAY REPORT ===";
     *   - a "COLLECTED PARCELS:" section listing each collected parcel's ID and
     *     fee (recalculated with Worker.calculateFee), or "(none)";
     *   - an "UNCOLLECTED PARCELS:" section listing each uncollected parcel's
     *     ID, weight, dimensions and days in depot, or "(none)";
     *   - a "SUMMARY:" section with the lines "Total parcels: [n]",
     *     "Collected: [n]", "Uncollected: [n]" and
     *     "Total fees collected: £[total]" (total rounded to 2 decimal places).
     *
     * @param filePath  path of the report file to write
     * @param parcelMap the parcels to report on
     * @throws IOException if the file cannot be written
     */
    public static void writeReport(String filePath, ParcelMap parcelMap) throws IOException {
        Worker worker = new Worker("Report");
        List<Parcel> all = parcelMap.getAllParcels();
        List<Parcel> uncollected = parcelMap.getUncollectedParcels();
        int collectedCount = all.size() - uncollected.size();
        double totalFees = 0.0;

        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            out.println("=================================");
            out.println(".::     DEPOT MANAGER APP     ::.");
            out.println("=================================");
            out.println("===     END OF DAY REPORT     ===");
            out.println("=================================");
            out.println();
            out.println("_________________________________");
            out.println(".:      COLLECTED PARCELS      :.");
            out.println("=================================");
            out.println();
            for (Parcel p : all) {
                if (p.isCollected()) {
                    double fee = worker.calculateFee(p);
                    totalFees += fee;
                    out.println(p.getId() + "\tfee \u00a3" + String.format("%.2f", fee));
                }
            }
            if (collectedCount == 0) {
                out.println("(none)");
            }
            out.println();
            out.println("_________________________________");
            out.println(".:     UNCOLLECTED PARCELS     :.");
            out.println("=================================");
            out.println();
            for (Parcel p : uncollected) {
                out.println(".: " + p.getId());
                out.println("  weight \t\t" + p.getWeight());
                out.println("  dimensions \t" + p.getLength() + "x" + p.getWidth() + "x" + p.getHeight());
                out.println("  days in depot \t" + p.getDaysInDepot());
                out.println();
            }
            if (uncollected.isEmpty()) {
                out.println("(none)");
            }
            out.println();
            out.println("_________________________________");
            out.println(".:           SUMMARY           :.");
            out.println("=================================");
            out.println();
            out.println(".:        Total parcels: " + all.size());
            out.println(".:            Collected: " + collectedCount);
            out.println(".:          Uncollected: " + uncollected.size());
            out.println(".: Total fees collected: \u00a3" + String.format("%.2f", totalFees));
            out.println();
            out.println("* ============= * ============= *");
            if (out.checkError()) {
                throw new IOException("Could not write report to " + filePath);
            }
        }
    }
}
