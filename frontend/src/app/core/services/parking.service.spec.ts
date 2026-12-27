import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ParkingService } from './parking.service';
import { ParkingSpot, ParkingStats } from '../models/parking.model';

describe('ParkingService', () => {
  let service: ParkingService;
  let httpMock: HttpTestingController;

  const spot: ParkingSpot = {
    id: 1,
    spotNumber: 'A1',
    type: 'CARRO',
    available: true,
  };

  const stats: ParkingStats = {
    total: 20,
    available: 15,
    reserved: 5,
    occupancyRate: 25.0,
    byType: { CARRO: { total: 13, available: 8 } },
  };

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

  it('getSpots should GET /api/parking', () => {
    const spots: ParkingSpot[] = [spot];

    service.getSpots().subscribe((result) => {
      expect(result).toEqual(spots);
    });

    const req = httpMock.expectOne('/api/parking');
    expect(req.request.method).toBe('GET');
    req.flush(spots);
  });

  it('getSpots should send optional filters as query params', () => {
    service.getSpots({ available: false, type: 'MOTO' }).subscribe();

    const req = httpMock.expectOne(
      (r) => r.url === '/api/parking' && r.params.get('available') === 'false' && r.params.get('type') === 'MOTO',
    );
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('getStats should GET /api/parking/stats', () => {
    service.getStats().subscribe((result) => {
      expect(result).toEqual(stats);
    });

    const req = httpMock.expectOne('/api/parking/stats');
    expect(req.request.method).toBe('GET');
    req.flush(stats);
  });

  it('createSpot should POST /api/parking with the request body', () => {
    const request = { spotNumber: 'E1', type: 'MOTO' as const };

    service.createSpot(request).subscribe((result) => {
      expect(result).toEqual(spot);
    });

    const req = httpMock.expectOne('/api/parking');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush(spot, { status: 201, statusText: 'Created' });
  });

  it('updateSpot should PUT /api/parking/{spotNumber} with the request body', () => {
    const request = { spotNumber: 'A10', type: 'ACESSIVEL' as const };
    const updated: ParkingSpot = { ...spot, spotNumber: 'A10', type: 'ACESSIVEL' };

    service.updateSpot('A1', request).subscribe((result) => {
      expect(result).toEqual(updated);
    });

    const req = httpMock.expectOne('/api/parking/A1');
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(request);
    req.flush(updated);
  });

  it('deleteSpot should DELETE /api/parking/{spotNumber}', () => {
    let completed = false;

    service.deleteSpot('A1').subscribe(() => {
      completed = true;
    });

    const req = httpMock.expectOne('/api/parking/A1');
    expect(req.request.method).toBe('DELETE');
    req.flush(null, { status: 204, statusText: 'No Content' });
    expect(completed).toBe(true);
  });

  it('reserveSpot should POST /api/parking/reserve with the request body', () => {
    const request = { spotNumber: 'A1', plate: 'ABC1D23' };
    const reserved: ParkingSpot = {
      ...spot,
      available: false,
      plate: 'ABC1D23',
      reservedAt: '2026-12-20T08:15:00',
    };

    service.reserveSpot(request).subscribe((result) => {
      expect(result).toEqual(reserved);
    });

    const req = httpMock.expectOne('/api/parking/reserve');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush(reserved);
  });

  it('releaseSpot should POST /api/parking/{spotNumber}/release', () => {
    service.releaseSpot('A1').subscribe((result) => {
      expect(result).toEqual(spot);
    });

    const req = httpMock.expectOne('/api/parking/A1/release');
    expect(req.request.method).toBe('POST');
    req.flush(spot);
  });
});
