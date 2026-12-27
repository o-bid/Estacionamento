import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { ParkingLotComponent } from './parking-lot.component';
import { ParkingService } from '../../core/services/parking.service';
import { ParkingSpot, ParkingStats } from '../../core/models/parking.model';

describe('ParkingLotComponent', () => {
  const spots: ParkingSpot[] = [
    { id: 1, spotNumber: 'A1', type: 'CARRO', available: true },
    {
      id: 2,
      spotNumber: 'A2',
      type: 'CARRO',
      available: false,
      plate: 'ABC1D23',
      reservedAt: '2026-12-20T08:15:00',
    },
    { id: 3, spotNumber: 'M1', type: 'MOTO', available: true },
  ];

  const stats: ParkingStats = {
    total: 3,
    available: 2,
    reserved: 1,
    occupancyRate: 33.3,
    byType: {
      CARRO: { total: 2, available: 1 },
      MOTO: { total: 1, available: 1 },
    },
  };

  let serviceMock: {
    getSpots: ReturnType<typeof vi.fn>;
    getStats: ReturnType<typeof vi.fn>;
    createSpot: ReturnType<typeof vi.fn>;
    updateSpot: ReturnType<typeof vi.fn>;
    deleteSpot: ReturnType<typeof vi.fn>;
    reserveSpot: ReturnType<typeof vi.fn>;
    releaseSpot: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    serviceMock = {
      getSpots: vi.fn().mockReturnValue(of(spots)),
      getStats: vi.fn().mockReturnValue(of(stats)),
      createSpot: vi.fn().mockReturnValue(of(spots[0])),
      updateSpot: vi.fn().mockReturnValue(of(spots[0])),
      deleteSpot: vi.fn().mockReturnValue(of(undefined)),
      reserveSpot: vi.fn(),
      releaseSpot: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [ParkingLotComponent],
      providers: [
        provideHttpClient(),
        { provide: ParkingService, useValue: serviceMock },
      ],
    }).compileComponents();
  });

  it('should create the component', () => {
    const fixture = TestBed.createComponent(ParkingLotComponent);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should load spots and stats on init', () => {
    const fixture = TestBed.createComponent(ParkingLotComponent);
    fixture.detectChanges();

    expect(serviceMock.getSpots).toHaveBeenCalledTimes(1);
    expect(serviceMock.getStats).toHaveBeenCalledTimes(1);
    expect(fixture.componentInstance.spots()).toEqual(spots);
    expect(fixture.componentInstance.stats()).toEqual(stats);

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('A1');
    expect(compiled.textContent).toContain('Taxa de ocupação');
    // Taxa formatada com vírgula decimal (pt-BR)
    expect(compiled.textContent).toContain('33,3%');
    expect(compiled.querySelector('.spot-card.spot-occupied')).toBeTruthy();
    expect(compiled.textContent).toContain('ABC1D23');
  });

  it('should filter spots by status and show the empty state when nothing matches', () => {
    const fixture = TestBed.createComponent(ParkingLotComponent);
    fixture.detectChanges();

    fixture.componentInstance.setFilter('status', 'reserved');
    fixture.detectChanges();

    expect(fixture.componentInstance.filteredSpots().map((spot) => spot.spotNumber)).toEqual([
      'A2',
    ]);
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelectorAll('.spot-card').length).toBe(1);
    expect(compiled.textContent).toContain('Ocupada');
    // Botão de limpar filtros visível com filtro ativo
    expect(compiled.textContent).toContain('Limpar filtros');

    // Busca sem correspondência exibe o estado vazio
    fixture.componentInstance.setFilter('search', 'ZZ');
    fixture.detectChanges();
    expect(fixture.componentInstance.filteredSpots().length).toBe(0);
    expect(compiled.textContent).toContain('Nenhuma vaga encontrada');

    fixture.componentInstance.clearFilters();
    fixture.detectChanges();
    expect(fixture.componentInstance.filteredSpots().length).toBe(3);
    expect(fixture.componentInstance.hasActiveFilter()).toBe(false);
  });

  it('should open the reserve modal and call the service on submit', () => {
    const reserved: ParkingSpot = {
      ...spots[0],
      available: false,
      plate: 'ABC1D23',
      reservedAt: '2026-12-27T10:00:00',
    };
    serviceMock.reserveSpot.mockReturnValue(of(reserved));

    const fixture = TestBed.createComponent(ParkingLotComponent);
    fixture.detectChanges();

    fixture.componentInstance.openReserve(spots[0]);
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('app-spot-modal')).toBeTruthy();

    fixture.componentInstance.onSpotModalSubmit({
      mode: 'reserve',
      spotNumber: 'A1',
      type: 'CARRO',
      plate: 'ABC1D23',
    });
    fixture.detectChanges();

    expect(serviceMock.reserveSpot).toHaveBeenCalledWith({
      spotNumber: 'A1',
      plate: 'ABC1D23',
    });
    // Após sucesso, spots e stats são recarregados e o modal é fechado
    expect(serviceMock.getSpots).toHaveBeenCalledTimes(2);
    expect(serviceMock.getStats).toHaveBeenCalledTimes(2);
    expect(fixture.componentInstance.activeModal()).toBeNull();

    const successToast = fixture.componentInstance.toasts().find((t) => t.type === 'success');
    expect(successToast?.message).toBe('Vaga A1 reservada com sucesso!');
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.custom-toast')?.textContent).toContain(
      'Vaga A1 reservada com sucesso!',
    );
  });

  it('should create a spot and show a success toast', () => {
    const created: ParkingSpot = { id: 9, spotNumber: 'E1', type: 'MOTO', available: true };
    serviceMock.createSpot.mockReturnValue(of(created));

    const fixture = TestBed.createComponent(ParkingLotComponent);
    fixture.detectChanges();

    fixture.componentInstance.openCreate();
    fixture.componentInstance.onSpotModalSubmit({
      mode: 'create',
      spotNumber: 'E1',
      type: 'MOTO',
      plate: null,
    });
    fixture.detectChanges();

    expect(serviceMock.createSpot).toHaveBeenCalledWith({ spotNumber: 'E1', type: 'MOTO' });
    expect(fixture.componentInstance.activeModal()).toBeNull();
    expect(
      fixture.componentInstance.toasts().some((t) => t.message === 'Vaga criada!'),
    ).toBe(true);
  });

  it('should release a spot through the service', () => {
    serviceMock.releaseSpot.mockReturnValue(of(spots[0]));

    const fixture = TestBed.createComponent(ParkingLotComponent);
    fixture.detectChanges();

    fixture.componentInstance.releaseSpot(spots[1]);
    fixture.detectChanges();

    expect(serviceMock.releaseSpot).toHaveBeenCalledWith('A2');
    expect(
      fixture.componentInstance.toasts().some((t) => t.message === 'Vaga liberada!'),
    ).toBe(true);
    expect(fixture.componentInstance.saving()).toBe(false);
  });

  it('should show the API error message when a mutation fails', () => {
    serviceMock.reserveSpot.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 409,
            error: { status: 409, message: 'Essa vaga já está reservada!' },
          }),
      ),
    );

    const fixture = TestBed.createComponent(ParkingLotComponent);
    fixture.detectChanges();

    fixture.componentInstance.openReserve(spots[0]);
    fixture.componentInstance.onSpotModalSubmit({
      mode: 'reserve',
      spotNumber: 'A1',
      type: 'CARRO',
      plate: null,
    });
    fixture.detectChanges();

    const errorToast = fixture.componentInstance.toasts().find((t) => t.type === 'error');
    expect(errorToast?.message).toBe('Essa vaga já está reservada!');
    expect(fixture.componentInstance.saving()).toBe(false);
    // O modal permanece aberto para o usuário tentar novamente
    expect(fixture.componentInstance.activeModal()).not.toBeNull();
  });
});
