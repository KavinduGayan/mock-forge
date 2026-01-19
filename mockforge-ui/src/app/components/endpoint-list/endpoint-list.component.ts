import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MockEndpoint } from '../../models/mock-endpoint.model';
import { MockEndpointService } from '../../service/mock-endpoint.service';

@Component({
  selector: 'app-endpoint-list',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './endpoint-list.component.html',
  styleUrls: ['./endpoint-list.component.scss']
})
export class EndpointListComponent implements OnInit {
  endpoints: MockEndpoint[] = [];
  displayedColumns: string[] = ['id', 'method', 'path', 'statusCode', 'actions'];
  loading = false;
  error: string | null = null;

  constructor(
    private readonly mockEndpointService: MockEndpointService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.loadEndpoints();
  }

  loadEndpoints(): void {
    this.loading = true;
    this.error = null;

    this.mockEndpointService.getAllEndpoints().subscribe({
      next: (data) => {
        console.log('Loaded endpoints:', data);
        this.endpoints = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Failed to load endpoints:', err);
        this.error = 'Failed to load endpoints';
        this.loading = false;
      }
    });
  }

  createEndpoint(): void {
    this.router.navigate(['/endpoints/new']);
  }

  editEndpoint(endpoint: MockEndpoint): void {
    if (!endpoint.id) {
      return;
    }
    this.router.navigate(['/endpoints/edit', endpoint.id]);
  }

  deleteEndpoint(endpoint: MockEndpoint): void {
    if (!endpoint.id) {
      return;
    }

    if (!confirm('Are you sure you want to delete this endpoint?')) {
      return;
    }

    this.mockEndpointService.deleteEndpoint(endpoint.id).subscribe({
      next: () => {
        this.loadEndpoints();
      },
      error: () => {
        this.error = 'Failed to delete endpoint';
      }
    });
  }
}
