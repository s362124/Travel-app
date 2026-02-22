import { describe, expect, it } from "vitest";
import { sortOffers } from "./sortOffers";

const sampleOffers = [
  {
    id: "a",
    origin: "JFK",
    destination: "LAX",
    airline: "AA",
    departureTime: "2026-03-10T09:00:00-04:00",
    arrivalTime: "2026-03-10T12:00:00-07:00",
    duration: "PT6H",
    price: 320,
    currency: "USD"
  },
  {
    id: "b",
    origin: "JFK",
    destination: "LAX",
    airline: "DL",
    departureTime: "2026-03-10T07:00:00-04:00",
    arrivalTime: "2026-03-10T10:30:00-07:00",
    duration: "PT6H30M",
    price: 260,
    currency: "USD"
  }
];

describe("sortOffers", () => {
  it("sorts by price ascending", () => {
    const sorted = sortOffers(sampleOffers, "price");
    expect(sorted[0].id).toBe("b");
  });

  it("sorts by duration ascending", () => {
    const sorted = sortOffers(sampleOffers, "duration");
    expect(sorted[0].id).toBe("a");
  });
});
