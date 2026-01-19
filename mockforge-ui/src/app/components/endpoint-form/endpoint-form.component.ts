import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MockEndpointService } from '../../service/mock-endpoint.service';
import {
  MockEndpoint,
  CreateMockEndpointRequest,
  UpdateMockEndpointRequest
} from '../../models/mock-endpoint.model';

@Component({
  selector: 'app-endpoint-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatCheckboxModule
  ],
  templateUrl: './endpoint-form.component.html',
  styleUrls: ['./endpoint-form.component.scss']
})
export class EndpointFormComponent implements OnInit {
  form!: FormGroup;
  isEdit = false;
  endpointId?: number;
  saving = false;

  httpMethods = ['GET', 'POST', 'PUT', 'DELETE', 'PATCH'];

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly mockEndpointService: MockEndpointService
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      name: ['', Validators.required],
      method: ['GET', Validators.required],
      path: ['', Validators.required],
      query: [''],
      requestBody: [''],
      statusCode: [200, Validators.required],
      responseHeaders: [''],
      responseBody: ['', Validators.required],
      priority: [0],
      isActive: [true],
      delayMs: [0]
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEdit = true;
      this.endpointId = +idParam;
      this.loadEndpoint(this.endpointId);
    }
  }

 loadEndpoint(id: number): void {
  this.mockEndpointService.getEndpoint(id).subscribe(endpoint => {
    this.form.patchValue({
      name: endpoint.name,
      method: endpoint.method,
      path: endpoint.path,
      query: endpoint.queryParams ?? '',
      requestBody: endpoint.requestBody ?? '',
      statusCode: endpoint.response?.statusCode ?? 200,
      responseHeaders: endpoint.response?.headers ?? '',
      responseBody: endpoint.response?.body ?? '',
      priority: endpoint.priority ?? 0,
      isActive: endpoint.isActive ?? true,
      delayMs: endpoint.delayMs ?? 0
    });
  });
}

  submit(): void {
  if (this.form.invalid) {
    this.form.markAllAsTouched();
    return;
  }

  this.saving = true;

  const value = this.form.value;

  const createPayload: CreateMockEndpointRequest = {
    name: value.name,
    method: value.method,
    path: value.path,
    queryParams: value.query || undefined,
    requestBody: value.requestBody || undefined,
    response: {
      statusCode: value.statusCode,
      headers: value.responseHeaders || undefined,
      body: value.responseBody
    },
    priority: value.priority || 0,
    isActive: value.isActive ?? true,
    delayMs: value.delayMs || 0
  };

  let request$;

  if (this.isEdit && this.endpointId != null) {
    const updatePayload: UpdateMockEndpointRequest = {
      id: this.endpointId,
      ...createPayload
    };
    request$ = this.mockEndpointService.updateEndpoint(this.endpointId, updatePayload);
  } else {
    request$ = this.mockEndpointService.createEndpoint(createPayload);
  }

  request$.subscribe({
    next: () => {
      this.saving = false;
      this.router.navigate(['/endpoints']);
    },
    error: () => {
      this.saving = false;
      alert('Failed to save endpoint');
    }
  });
}

  cancel(): void {
    this.router.navigate(['/endpoints']);
  }
}
