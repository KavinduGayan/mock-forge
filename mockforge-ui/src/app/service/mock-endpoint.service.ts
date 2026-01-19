// src/app/services/mock-endpoint.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  MockEndpoint,
  CreateMockEndpointRequest,
  UpdateMockEndpointRequest
} from '../models/mock-endpoint.model';
import { API_CONFIG } from '../config/api.config';

@Injectable({ providedIn: 'root' })
export class MockEndpointService {
  private readonly adminBase = API_CONFIG.adminBase;
  private readonly mockBase = API_CONFIG.mockBase;

  constructor(private http: HttpClient) {}

  getAllEndpoints(): Observable<MockEndpoint[]> {
    return this.http.get<MockEndpoint[]>(`${this.adminBase}/endpoints`);
  }

  getEndpoint(id: number): Observable<MockEndpoint> {
    return this.http.get<MockEndpoint>(`${this.adminBase}/endpoints/${id}`);
  }

  createEndpoint(endpoint: CreateMockEndpointRequest): Observable<MockEndpoint> {
    return this.http.post<MockEndpoint>(`${this.adminBase}/endpoints`, endpoint);
  }

  updateEndpoint(id: number, endpoint: UpdateMockEndpointRequest): Observable<MockEndpoint> {
    return this.http.put<MockEndpoint>(`${this.adminBase}/endpoints/${id}`, endpoint);
  }

  deleteEndpoint(id: number): Observable<void> {
    return this.http.delete<void>(`${this.adminBase}/endpoints/${id}`);
  }

  testEndpoint(
    path: string,
    method: string,
    body?: any,
    headers?: { [key: string]: string }
  ): Observable<any> {
    const url = `${this.mockBase}${path}`;
    const httpHeaders = new HttpHeaders(headers || {});

    switch (method.toUpperCase()) {
      case 'GET':
        return this.http.get(url, { headers: httpHeaders, observe: 'response' });
      case 'POST':
        return this.http.post(url, body, { headers: httpHeaders, observe: 'response' });
      case 'PUT':
        return this.http.put(url, body, { headers: httpHeaders, observe: 'response' });
      case 'DELETE':
        return this.http.delete(url, { headers: httpHeaders, observe: 'response' });
      case 'PATCH':
        return this.http.patch(url, body, { headers: httpHeaders, observe: 'response' });
      default:
        throw new Error(`Unsupported HTTP method: ${method}`);
    }
  }
}