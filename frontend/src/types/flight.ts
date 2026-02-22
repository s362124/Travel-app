export type FlightOffer = {
  id: string;
  origin: string;
  destination: string;
  airline: string;
  departureTime: string;
  arrivalTime: string;
  duration: string;
  price: number;
  currency: string;
};

export type FlightSearchResponse = {
  offers: FlightOffer[];
};

export type OfferSortKey = "price" | "duration";
