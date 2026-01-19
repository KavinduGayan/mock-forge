export interface MockResponse {
  statusCode: number;
  headers: { [key: string]: string };
  body: string;
}

export interface MockEndpoint {
  id?: number;
  name: string;
  path: string;
  method: string;
  queryParams?: string;
  requestBody?: string;
  requestBodyHash?: string;
  requestHeaders?: string;
  response: MockResponse;
  priority?: number;
  isActive?: boolean;
  delayMs?: number;
  createdAt?: Date;
  updatedAt?: Date;
}

export interface CreateMockEndpointRequest {
  name: string;
  path: string;
  method: string;
  queryParams?: string;
  requestBody?: string;
  requestHeaders?: string;
  response: MockResponse;
  priority?: number;
  isActive?: boolean;
  delayMs?: number;
}

export interface UpdateMockEndpointRequest extends CreateMockEndpointRequest {
  id: number;
}