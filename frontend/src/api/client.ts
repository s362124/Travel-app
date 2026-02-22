import type { FlightSearchResponse } from "../types/flight";
import type { SaveTripRequest, SavedTrip } from "../types/savedTrip";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {})
    }
  });

  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const body = (await response.json()) as { message?: string };
      if (body.message) {
        message = body.message;
      }
    } catch {
      // Response body might be empty.
    }
    throw new Error(message);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export function searchFlights(
  origin: string,
  destination: string,
  departureDate: string,
  options?: {
    returnDate?: string;
    nonStop?: boolean;
    travelClass?: string;
  }
): Promise<FlightSearchResponse> {
  const params = new URLSearchParams();
  params.set("origin", origin);
  params.set("destination", destination);
  params.set("departureDate", departureDate);
  if (options?.returnDate) {
    params.set("returnDate", options.returnDate);
  }
  if (options?.nonStop) {
    params.set("nonStop", "true");
  }
  if (options?.travelClass) {
    params.set("travelClass", options.travelClass);
  }
  return request<FlightSearchResponse>(`/api/flights/search?${params.toString()}`);
}

export function saveTrip(payload: SaveTripRequest): Promise<SavedTrip> {
  return request<SavedTrip>("/api/saved-trips", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function listSavedTrips(): Promise<SavedTrip[]> {
  return request<SavedTrip[]>("/api/saved-trips");
}

export function deleteSavedTrip(id: number): Promise<void> {
  return request<void>(`/api/saved-trips/${id}`, {
    method: "DELETE"
  });
}
