/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Container class holding all Parcel objects known to the depot, keyed by
 * parcel ID. A LinkedHashMap is used so that iteration order matches
 * insertion order, which keeps GUI displays and reports stable and
 * predictable for the user.
 */
public class ParcelMap {

    private final Map<String, Parcel> parcels = new LinkedHashMap<>();

    /**
     * Adds a parcel, keyed by its ID. A parcel with the same ID as an
     * existing one replaces it.
     *
     * @param parcel the parcel to add
     * @throws IllegalArgumentException if parcel is null
     */
    public void addParcel(Parcel parcel) {
        if (parcel == null) {
            throw new IllegalArgumentException("Parcel cannot be null");
        }
        parcels.put(parcel.getId(), parcel);
    }

    /**
     * @param id the parcel ID to look up
     * @return the parcel with that ID, or null if there is none
     */
    public Parcel getParcel(String id) {
        return parcels.get(id);
    }

    /**
     * @param id the parcel ID to look up
     * @return true if a parcel with that ID is held
     */
    public boolean containsParcel(String id) {
        return parcels.containsKey(id);
    }
    /**
     * Removes the parcel with the given ID.
     *
     * @param id the parcel ID
     * @return the removed parcel, or null if there was none
     */
    public Parcel removeParcel(String id) {
        return parcels.remove(id);
    }

    /**
     * @return the number of parcels held
     */
    public int size() {
        return parcels.size();
    }

    public List<Parcel> getAllParcels() {
            return Collections.unmodifiableList(new ArrayList<>(parcels.values()));
    }

    public List<Parcel> getUncollectedParcels() {
        List<Parcel> waiting = new ArrayList<>();
        for (Parcel p : parcels.values()) {
            if (!p.isCollected()) {
                waiting.add(p);
            }
        }
        return waiting;
    }

    public List<Parcel> getUncollectedSortedByDaysInDepot() {
        List<Parcel> sorted = getUncollectedParcels();
        for (int i = 1; i < sorted.size(); i++) {
            Parcel current = sorted.get(i);
            int j = i - 1;
            while (j >= 0 && sorted.get(j).getDaysInDepot() < current.getDaysInDepot()) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }
            sorted.set(j + 1, current);
        }
        return sorted;
    }
}
