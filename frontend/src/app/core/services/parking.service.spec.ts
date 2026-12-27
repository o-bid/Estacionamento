import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ParkingService } from './parking.service';
import { ParkingSpot, ReserveSpotResponse } from '../models/parking.model';

describe('ParkingService', () => {
  let service: ParkingService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(ParkingService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getAvailableSpots should GET /api/parking', () => {
    const spots: ParkingSpot[] = [
      { id: 1, spotNumber: 'A1', available: true, reservedAt: null },
      { id: 2, spotNumber: 'A2', available: false, reservedAt: '2026-12-27T10:00:00' },
    ];

    service.getAvailableSpots().subscribe((result) => {
      expect(result).toEqual(spots);
    });

    const req = httpMock.expectOne('/api/parking');
    expect(req.request.method).toBe('GET');
    req.flush(spots);
  });

  it('reserveSpot should POST /api/parking/reserve with the request body', () => {
    const request = { spotNumber: 'A1' };
    const response: ReserveSpotResponse = { message: 'Vaga A1 reservada com sucesso!' };

    service.reserveSpot(request).subscribe((result) => {
      expect(result).toEqual(response);
    });

    const req = httpMock.expectOne('/api/parking/reserve');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush(response);
  });
});
