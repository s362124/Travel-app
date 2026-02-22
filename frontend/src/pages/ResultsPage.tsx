import { useEffect, useMemo, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { searchFlights, saveTrip } from "../api/client";
import { FlightOfferCard } from "../components/FlightOfferCard";
import type { FlightOffer, OfferSortKey } from "../types/flight";
import { parseDurationToMinutes } from "../utils/duration";
import { sortOffers } from "../utils/sortOffers";

type TimeWindowFilter = "ANY" | "MORNING" | "AFTERNOON" | "EVENING";
type DurationFilter = "ANY" | "UNDER_4H" | "FOUR_TO_EIGHT" | "OVER_8H";

function toCabinLabel(value: string): string {
  return value
    .toLowerCase()
    .split("_")
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(" ");
}

function matchesWindow(value: string, windowFilter: TimeWindowFilter): boolean {
  if (windowFilter === "ANY") {
    return true;
  }

  const hour = new Date(value).getHours();
  if (windowFilter === "MORNING") {
    return hour >= 5 && hour < 12;
  }
  if (windowFilter === "AFTERNOON") {
    return hour >= 12 && hour < 18;
  }
  return hour >= 18 || hour < 5;
}

function matchesDuration(duration: string, filter: DurationFilter): boolean {
  if (filter === "ANY") {
    return true;
  }

  const minutes = parseDurationToMinutes(duration);
  if (filter === "UNDER_4H") {
    return minutes < 240;
  }
  if (filter === "FOUR_TO_EIGHT") {
    return minutes >= 240 && minutes <= 480;
  }
  return minutes > 480;
}

export function ResultsPage() {
  const [searchParams] = useSearchParams();
  const [offers, setOffers] = useState<FlightOffer[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [saveStatus, setSaveStatus] = useState<string | null>(null);
  const [savingOfferId, setSavingOfferId] = useState<string | null>(null);
  const [sortBy, setSortBy] = useState<OfferSortKey>("price");
  const [airlineFilter, setAirlineFilter] = useState("ALL");
  const [windowFilter, setWindowFilter] = useState<TimeWindowFilter>("ANY");
  const [durationFilter, setDurationFilter] = useState<DurationFilter>("ANY");

  const origin = searchParams.get("origin") ?? "";
  const destination = searchParams.get("destination") ?? "";
  const departureDate = searchParams.get("departureDate") ?? "";
  const returnDate = searchParams.get("returnDate") ?? "";
  const nonStop = searchParams.get("nonStop") === "true";
  const travelClass = searchParams.get("travelClass") ?? "";

  useEffect(() => {
    if (!origin || !destination || !departureDate) {
      return;
    }

    let cancelled = false;
    setLoading(true);
    setError(null);
    setSaveStatus(null);

    searchFlights(origin, destination, departureDate, {
      returnDate: returnDate || undefined,
      nonStop,
      travelClass: travelClass || undefined
    })
      .then((response) => {
        if (!cancelled) {
          setOffers(response.offers);
        }
      })
      .catch((err: Error) => {
        if (cancelled) {
          return;
        }
        setError(err.message ?? "Unable to load offers");
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [origin, destination, departureDate, returnDate, nonStop, travelClass]);

  async function handleSave(offer: FlightOffer) {
    try {
      setSavingOfferId(offer.id);
      setSaveStatus(null);
      await saveTrip({
        origin: offer.origin,
        destination: offer.destination,
        airline: offer.airline,
        departureTime: offer.departureTime,
        arrivalTime: offer.arrivalTime,
        duration: offer.duration,
        price: offer.price
      });
      setSaveStatus("Trip saved.");
    } catch (err) {
      const message = err instanceof Error ? err.message : "Unable to save this trip.";
      setSaveStatus(message);
    } finally {
      setSavingOfferId(null);
    }
  }

  const airlineOptions = useMemo(() => Array.from(new Set(offers.map((offer) => offer.airline))).sort(), [offers]);

  const filteredOffers = useMemo(() => {
    return offers.filter((offer) => {
      const airlineMatches = airlineFilter === "ALL" || offer.airline === airlineFilter;
      const windowMatches = matchesWindow(offer.departureTime, windowFilter);
      const durationMatches = matchesDuration(offer.duration, durationFilter);
      return airlineMatches && windowMatches && durationMatches;
    });
  }, [offers, airlineFilter, windowFilter, durationFilter]);

  const sortedOffers = useMemo(() => sortOffers(filteredOffers, sortBy), [filteredOffers, sortBy]);

  if (!origin || !destination || !departureDate) {
    return (
      <section className="page-section">
        <p>Missing search parameters.</p>
        <Link to="/">Back to search</Link>
      </section>
    );
  }

  return (
    <section className="page-section results-page">
      <div className="header-row">
        <h1>
          Results: {origin} to {destination}
        </h1>
        <Link to="/">New search</Link>
      </div>
      <div className="trip-summary">
        <p className="subtitle">Departure: {departureDate}</p>
        {returnDate ? <p className="subtitle">Return: {returnDate}</p> : <p className="subtitle">One-way search</p>}
        {nonStop ? <p className="subtitle">Non-stop only</p> : null}
        {travelClass ? <p className="subtitle">{toCabinLabel(travelClass)}</p> : null}
      </div>

      <div className="results-layout">
        <aside className="results-sidebar">
          <div className="filter-panel">
            <h3>Filter results</h3>
            <label>
              Airline
              <select value={airlineFilter} onChange={(event) => setAirlineFilter(event.target.value)}>
                <option value="ALL">All airlines</option>
                {airlineOptions.map((airline) => (
                  <option key={airline} value={airline}>
                    {airline}
                  </option>
                ))}
              </select>
            </label>
            <label>
              Departure time
              <select value={windowFilter} onChange={(event) => setWindowFilter(event.target.value as TimeWindowFilter)}>
                <option value="ANY">Any time</option>
                <option value="MORNING">Morning</option>
                <option value="AFTERNOON">Afternoon</option>
                <option value="EVENING">Evening / night</option>
              </select>
            </label>
            <label>
              Duration
              <select value={durationFilter} onChange={(event) => setDurationFilter(event.target.value as DurationFilter)}>
                <option value="ANY">Any duration</option>
                <option value="UNDER_4H">Under 4 hours</option>
                <option value="FOUR_TO_EIGHT">4 to 8 hours</option>
                <option value="OVER_8H">Over 8 hours</option>
              </select>
            </label>
            <button
              type="button"
              className="button-secondary"
              onClick={() => {
                setAirlineFilter("ALL");
                setWindowFilter("ANY");
                setDurationFilter("ANY");
              }}
            >
              Reset filters
            </button>
          </div>

          <div className="filter-panel compact">
            <h4>Summary</h4>
            <p>{sortedOffers.length} offers after filters.</p>
            <p>{offers.length} offers returned from current source.</p>
          </div>
        </aside>

        <div className="results-main">
          <div className="results-toolbar">
            <label>
              Sort by
              <select value={sortBy} onChange={(event) => setSortBy(event.target.value as OfferSortKey)}>
                <option value="price">Price</option>
                <option value="duration">Duration</option>
              </select>
            </label>
            <p className="results-count">
              {sortedOffers.length} offer{sortedOffers.length === 1 ? "" : "s"}
            </p>
          </div>

          {saveStatus ? <p className="status-text">{saveStatus}</p> : null}
          {loading ? <p>Loading flight offers...</p> : null}
          {error ? <p className="error-text">{error}</p> : null}
          {!loading && !error && sortedOffers.length === 0 ? <p>No flights found for this search.</p> : null}

          <div className="card-list results-card-list">
            {sortedOffers.map((offer) => (
              <FlightOfferCard
                key={offer.id}
                offer={offer}
                onSave={handleSave}
                saving={savingOfferId === offer.id}
              />
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}
