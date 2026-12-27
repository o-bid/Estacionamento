import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { ReserveSpotComponent } from './reserve-spot.component';
import { ParkingService } from '../core/services/parking.service';
import { ParkingSpot } from '../core/models/parking.model';

describe('ReserveSpotComponent', () => {
  const spots: ParkingSpot[] = [
    { id: 1, spotNumber: 'A1', available: true, reservedAt: null },
    { id: 2, spotNumber: 'A2', available: true, reservedAt: null },
  ];

  let parkingServiceMock: {
    getAvailableSpots: ReturnType<typeof vi.fn>;
    reserveSpot: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    parkingServiceMock = {
      getAvailableSpots: vi.fn().mockReturnValue(of(spots)),
      reserveSpot: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [ReserveSpotComponent],
      providers: [
        provideHttpClient(),
        { provide: ParkingService, useValue: parkingServiceMock },
      ],
    }).compileComponents();
  });

  it('should create the component', () => {
    const fixture = TestBed.createComponent(ReserveSpotComponent);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should load available spots on init', () => {
    const fixture = TestBed.createComponent(ReserveSpotComponent);
    fixture.detectChanges();

    expect(parkingServiceMock.getAvailableSpots).toHaveBeenCalledTimes(1);
    expect(fixture.componentInstance.spots()).toEqual(spots);
  });

  it('should reserve a spot successfully and show a success message', () => {
    const response = { message: 'Vaga A1 reservada com sucesso!' };
    parkingServiceMock.reserveSpot.mockReturnValue(of(response));

    const fixture = TestBed.createComponent(ReserveSpotComponent);
    fixture.detectChanges();

    fixture.componentInstance.spotNumber = 'A1';
    fixture.componentInstance.onReserve();
    fixture.detectChanges();

    expect(parkingServiceMock.reserveSpot).toHaveBeenCalledWith({ spotNumber: 'A1' });
    expect(fixture.componentInstance.message()).toBe('Vaga A1 reservada com sucesso!');
    expect(fixture.componentInstance.messageType()).toBe('success');
    // Após sucesso, a lista de vagas é recarregada
    expect(parkingServiceMock.getAvailableSpots).toHaveBeenCalledTimes(2);
    // A lista renderizada mostra as vagas disponíveis
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('A1');
  });

  it('should show an error message when the reservation fails with 409', () => {
    const apiError = new HttpErrorResponse({
      status: 409,
      error: { status: 409, message: 'Essa vaga já está reservada!' },
    });
    parkingServiceMock.reserveSpot.mockReturnValue(throwError(() => apiError));

    const fixture = TestBed.createComponent(ReserveSpotComponent);
    fixture.detectChanges();

    fixture.componentInstance.spotNumber = 'A1';
    fixture.componentInstance.onReserve();
    fixture.detectChanges();

    expect(fixture.componentInstance.message()).toBe('Essa vaga já está reservada!');
    expect(fixture.componentInstance.messageType()).toBe('error');
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.alert-danger')?.textContent).toContain(
      'Essa vaga já está reservada!',
    );
  });
});
