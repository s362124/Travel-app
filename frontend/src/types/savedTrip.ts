export type SavedTrip = {
  id: number;
  origin: string;
  destination: string;
  airline: string;
  departureTime: string;
  arrivalTime: string;
  duration: string;
  price: number;
  createdAt: string;
};

export type SaveTripRequest = {
  origin: string;
  destination: string;
  airline: string;
  departureTime: string;
  arrivalTime: string;
  duration: string;
  price: number;
};
