import { useEffect, useState } from "react";
import { deleteSavedTrip, listSavedTrips } from "../api/client";
import { SavedTripCard } from "../components/SavedTripCard";
import type { SavedTrip } from "../types/savedTrip";

export function SavedTripsPage() {
  const [trips, setTrips] = useState<SavedTrip[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [deletingTripId, setDeletingTripId] = useState<number | null>(null);

  useEffect(() => {
    refresh();
  }, []);

  async function refresh() {
    try {
      setLoading(true);
      setError(null);
      const data = await listSavedTrips();
      setTrips(data);
    } catch (err) {
      const message = err instanceof Error ? err.message : "Unable to load saved trips.";
      setError(message);
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(id: number) {
    try {
      setDeletingTripId(id);
      await deleteSavedTrip(id);
      setTrips((current) => current.filter((trip) => trip.id !== id));
    } catch (err) {
      const message = err instanceof Error ? err.message : "Unable to delete trip.";
      setError(message);
    } finally {
      setDeletingTripId(null);
    }
  }

  return (
    <section className="page-section">
      <h1>Saved Trips</h1>
      <p className="subtitle">Trips saved from search results are stored in PostgreSQL.</p>
      {loading ? <p>Loading saved trips...</p> : null}
      {error ? <p className="error-text">{error}</p> : null}
      {!loading && !error && trips.length === 0 ? <p>No saved trips yet.</p> : null}
      <div className="card-list">
        {trips.map((trip) => (
          <SavedTripCard
            key={trip.id}
            trip={trip}
            onDelete={handleDelete}
            deleting={deletingTripId === trip.id}
          />
        ))}
      </div>
    </section>
  );
}
