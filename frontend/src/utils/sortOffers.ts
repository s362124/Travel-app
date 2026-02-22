import type { FlightOffer, OfferSortKey } from "../types/flight";
import { parseDurationToMinutes } from "./duration";

export function sortOffers(offers: FlightOffer[], sortBy: OfferSortKey): FlightOffer[] {
  return [...offers].sort((a, b) => {
    if (sortBy === "price") {
      return a.price - b.price;
    }
    return parseDurationToMinutes(a.duration) - parseDurationToMinutes(b.duration);
  });
}
