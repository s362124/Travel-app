import type { SavedTrip } from "../types/savedTrip";

type Props = {
  trip: SavedTrip;
  onDelete: (id: number) => void;
  deleting: boolean;
};

function formatDateTime(value: string): string {
  return new Date(value).toLocaleString();
}

export function SavedTripCard({ trip, onDelete, deleting }: Props) {
  return (
    <article className="card">
      <div className="card-header">
        <h3>
          {trip.origin} to {trip.destination}
        </h3>
        <span className="pill">{trip.airline}</span>
      </div>
      <div className="card-grid">
        <p>
          <strong>Departure:</strong> {formatDateTime(trip.departureTime)}
        </p>
        <p>
          <strong>Arrival:</strong> {formatDateTime(trip.arrivalTime)}
        </p>
        <p>
          <strong>Duration:</strong> {trip.duration}
        </p>
        <p>
          <strong>Price:</strong> USD {trip.price.toFixed(2)}
        </p>
      </div>
      <button className="button-danger" onClick={() => onDelete(trip.id)} disabled={deleting}>
        {deleting ? "Removing..." : "Remove"}
      </button>
    </article>
  );
}
