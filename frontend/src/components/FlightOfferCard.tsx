import type { FlightOffer } from "../types/flight";

type Props = {
  offer: FlightOffer;
  onSave: (offer: FlightOffer) => void;
  saving: boolean;
};

function formatDateTime(value: string): string {
  return new Date(value).toLocaleString();
}

function formatTime(value: string): string {
  return new Date(value).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
}

function formatDuration(value: string): string {
  const match = value.match(/^PT(?:(\d+)H)?(?:(\d+)M)?$/);
  if (!match) {
    return value;
  }

  const hours = Number(match[1] ?? 0);
  const minutes = Number(match[2] ?? 0);
  if (hours > 0 && minutes > 0) {
    return `${hours}h ${minutes}m`;
  }
  if (hours > 0) {
    return `${hours}h`;
  }
  return `${minutes}m`;
}

export function FlightOfferCard({ offer, onSave, saving }: Props) {
  return (
    <article className="card flight-card">
      <div className="card-header flight-card-header">
        <h3>
          {offer.origin} to {offer.destination}
        </h3>
        <span className="pill">{offer.airline}</span>
      </div>
      <div className="flight-timeline">
        <div className="timeline-side">
          <p className="timeline-time">{formatTime(offer.departureTime)}</p>
          <p className="timeline-code">{offer.origin}</p>
        </div>
        <div className="timeline-mid">
          <span className="timeline-line" />
          <span className="timeline-duration">{formatDuration(offer.duration)}</span>
        </div>
        <div className="timeline-side">
          <p className="timeline-time">{formatTime(offer.arrivalTime)}</p>
          <p className="timeline-code">{offer.destination}</p>
        </div>
      </div>

      <div className="flight-meta">
        <p>
          <strong>Departure:</strong> {formatDateTime(offer.departureTime)}
        </p>
        <p>
          <strong>Arrival:</strong> {formatDateTime(offer.arrivalTime)}
        </p>
      </div>
      <div className="flight-card-footer">
        <p className="flight-price">
          {offer.currency} {offer.price.toFixed(2)}
        </p>
        <button className="button-primary" onClick={() => onSave(offer)} disabled={saving}>
          {saving ? "Saving..." : "Save trip"}
        </button>
      </div>
    </article>
  );
}
