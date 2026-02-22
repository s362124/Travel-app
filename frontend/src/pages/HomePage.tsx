import { FormEvent, useState } from "react";
import { useNavigate } from "react-router-dom";
import { AIRPORT_OPTIONS, airportLabel } from "../data/airports";

type TripType = "round-trip" | "one-way";
type TravelClass = "ECONOMY" | "PREMIUM_ECONOMY" | "BUSINESS" | "FIRST";

function getDefaultDepartureDate(): string {
  const now = new Date();
  const tomorrow = new Date(now.getTime() + 24 * 60 * 60 * 1000);
  return tomorrow.toISOString().split("T")[0];
}

function getDefaultReturnDate(): string {
  const now = new Date();
  const nextWeek = new Date(now.getTime() + 8 * 24 * 60 * 60 * 1000);
  return nextWeek.toISOString().split("T")[0];
}

export function HomePage() {
  const navigate = useNavigate();
  const [tripType, setTripType] = useState<TripType>("round-trip");
  const [originInput, setOriginInput] = useState("Oslo, Norway - OSL");
  const [destinationInput, setDestinationInput] = useState("Los Angeles, United States - LAX");
  const [departureDate, setDepartureDate] = useState(getDefaultDepartureDate());
  const [returnDate, setReturnDate] = useState(getDefaultReturnDate());
  const [travelClass, setTravelClass] = useState<TravelClass>("ECONOMY");
  const [nonStopOnly, setNonStopOnly] = useState(false);
  const [validationMessage, setValidationMessage] = useState<string | null>(null);

  function resolveAirportCode(input: string): string | null {
    const value = input.trim();
    if (!value) {
      return null;
    }

    const exactCode = AIRPORT_OPTIONS.find((airport) => airport.code === value.toUpperCase());
    if (exactCode) {
      return exactCode.code;
    }

    const suffixMatch = value.match(/([A-Za-z]{3})$/);
    if (suffixMatch) {
      const suffixCode = suffixMatch[1].toUpperCase();
      const knownSuffix = AIRPORT_OPTIONS.find((airport) => airport.code === suffixCode);
      if (knownSuffix) {
        return knownSuffix.code;
      }
    }

    const normalized = value.toLowerCase();
    const bestMatch = AIRPORT_OPTIONS.find((airport) =>
      `${airport.city} ${airport.airport} ${airport.country} ${airport.code}`.toLowerCase().includes(normalized)
    );
    return bestMatch?.code ?? null;
  }

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const originCode = resolveAirportCode(originInput);
    const destinationCode = resolveAirportCode(destinationInput);

    if (!originCode || !destinationCode) {
      setValidationMessage("Pick both departure and destination from the airport suggestions.");
      return;
    }

    setValidationMessage(null);
    const params = new URLSearchParams();
    params.set("origin", originCode);
    params.set("destination", destinationCode);
    params.set("departureDate", departureDate);
    if (tripType === "round-trip" && returnDate) {
      params.set("returnDate", returnDate);
    }
    if (nonStopOnly) {
      params.set("nonStop", "true");
    }
    params.set("travelClass", travelClass);
    navigate(`/results?${params.toString()}`);
  }

  return (
    <div className="home-page">
      <section className="home-hero">
        <div className="home-hero-inner">
          <p className="eyebrow">Flight deals and saved favorites</p>
          <h1>Find standout routes in a style that feels premium and practical.</h1>
          <p className="subtitle">Search with smart defaults, apply filters instantly, and save what matters.</p>

          <form className="search-form home-search-form" onSubmit={onSubmit}>
            <div className="trip-type-toggle" role="group" aria-label="Trip type">
              <button
                type="button"
                className={tripType === "round-trip" ? "toggle-option active" : "toggle-option"}
                onClick={() => setTripType("round-trip")}
              >
                Round trip
              </button>
              <button
                type="button"
                className={tripType === "one-way" ? "toggle-option active" : "toggle-option"}
                onClick={() => setTripType("one-way")}
              >
                One way
              </button>
            </div>

            <div className={`flight-input-grid ${tripType === "one-way" ? "one-way" : ""}`}>
              <label>
                From
                <input
                  list="airport-options"
                  value={originInput}
                  onChange={(event) => setOriginInput(event.target.value)}
                  placeholder="City, airport, or code"
                  required
                />
              </label>
              <label>
                To
                <input
                  list="airport-options"
                  value={destinationInput}
                  onChange={(event) => setDestinationInput(event.target.value)}
                  placeholder="City, airport, or code"
                  required
                />
              </label>
              <label>
                Departure
                <input
                  type="date"
                  value={departureDate}
                  onChange={(event) => setDepartureDate(event.target.value)}
                  required
                />
              </label>
              {tripType === "round-trip" ? (
                <label>
                  Return
                  <input
                    type="date"
                    value={returnDate}
                    min={departureDate}
                    onChange={(event) => setReturnDate(event.target.value)}
                    required
                  />
                </label>
              ) : null}

              <div className="search-filter-row">
                <label>
                  Cabin class
                  <select
                    value={travelClass}
                    onChange={(event) => setTravelClass(event.target.value as TravelClass)}
                  >
                    <option value="ECONOMY">Economy</option>
                    <option value="PREMIUM_ECONOMY">Premium Economy</option>
                    <option value="BUSINESS">Business</option>
                    <option value="FIRST">First</option>
                  </select>
                </label>
                <label className="checkbox-label">
                  <input
                    type="checkbox"
                    checked={nonStopOnly}
                    onChange={(event) => setNonStopOnly(event.target.checked)}
                  />
                  Non-stop only
                </label>
              </div>
              <button className="button-primary search-cta" type="submit">
                Search flights
              </button>
            </div>

            {validationMessage ? <p className="error-text validation-text">{validationMessage}</p> : null}
          </form>
          <datalist id="airport-options">
            {AIRPORT_OPTIONS.map((airport) => (
              <option key={airport.code} value={airportLabel(airport)} />
            ))}
          </datalist>
        </div>
      </section>

      <section className="home-feature-strip">
        <div className="home-feature-inner">
          <article className="highlight-card">
            <h3>Fast search flow</h3>
            <p>Search by route and dates, then get normalized offers from one clean backend endpoint.</p>
          </article>
          <article className="highlight-card">
            <h3>Useful sorting</h3>
            <p>Sort by price or duration without reloading the page.</p>
          </article>
          <article className="highlight-card">
            <h3>Save your picks</h3>
            <p>Store favorite offers in PostgreSQL and remove them anytime.</p>
          </article>
        </div>
      </section>
    </div>
  );
}
