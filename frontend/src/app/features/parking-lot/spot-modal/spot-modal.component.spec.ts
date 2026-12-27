import { TestBed } from '@angular/core/testing';
import { SpotModalComponent, SpotModalMode, SpotModalPayload } from './spot-modal.component';
import { ParkingSpot } from '../../../core/models/parking.model';

describe('SpotModalComponent', () => {
  const availableSpot: ParkingSpot = {
    id: 1,
    spotNumber: 'A1',
    type: 'CARRO',
    available: true,
  };

  const occupiedSpot: ParkingSpot = {
    id: 2,
    spotNumber: 'A2',
    type: 'MOTO',
    available: false,
    plate: 'ABC1D23',
    reservedAt: '2026-12-20T08:15:00',
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpotModalComponent],
    }).compileComponents();
  });

  function create(mode: SpotModalMode, spot?: ParkingSpot) {
    const fixture = TestBed.createComponent(SpotModalComponent);
    fixture.componentRef.setInput('mode', mode);
    if (spot) {
      fixture.componentRef.setInput('spot', spot);
    }
    fixture.detectChanges();
    return fixture;
  }

  it('should create the component', () => {
    const fixture = create('create');
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('create mode should emit the payload with number and type', () => {
    const fixture = create('create');
    let payload: SpotModalPayload | undefined;
    fixture.componentInstance.save.subscribe((value) => (payload = value));

    fixture.componentInstance.spotNumber.set('e1');
    fixture.componentInstance.setType('MOTO');
    fixture.componentInstance.onSave();

    expect(payload).toEqual({ mode: 'create', spotNumber: 'E1', type: 'MOTO', plate: null });
  });

  it('create mode should keep the submit button disabled while the number is empty', () => {
    const fixture = create('create');
    const button = (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>(
      '.modal-custom-footer .btn-primary',
    );

    expect(button?.disabled).toBe(true);

    fixture.componentInstance.spotNumber.set('E1');
    fixture.detectChanges();

    expect(button?.disabled).toBe(false);
  });

  it('edit mode should prefill from the spot and emit the edited values', () => {
    const fixture = create('edit', occupiedSpot);
    let payload: SpotModalPayload | undefined;
    fixture.componentInstance.save.subscribe((value) => (payload = value));

    expect(fixture.componentInstance.spotNumber()).toBe('A2');
    expect(fixture.componentInstance.type()).toBe('MOTO');

    fixture.componentInstance.spotNumber.set('A20');
    fixture.componentInstance.setType('ACESSIVEL');
    fixture.componentInstance.onSave();

    expect(payload).toEqual({ mode: 'edit', spotNumber: 'A20', type: 'ACESSIVEL', plate: null });
  });

  it('reserve mode should show the spot number as readonly and emit the uppercase plate', () => {
    const fixture = create('reserve', availableSpot);
    let payload: SpotModalPayload | undefined;
    fixture.componentInstance.save.subscribe((value) => (payload = value));

    const readonlyInput = (fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>(
      'input[readonly]',
    );
    expect(readonlyInput?.value).toBe('A1');

    fixture.componentInstance.onPlateChange('abc1d23');
    fixture.componentInstance.onSave();

    expect(payload).toEqual({
      mode: 'reserve',
      spotNumber: 'A1',
      type: 'CARRO',
      plate: 'ABC1D23',
    });
  });

  it('reserve mode should emit a null plate when none is informed', () => {
    const fixture = create('reserve', availableSpot);
    let payload: SpotModalPayload | undefined;
    fixture.componentInstance.save.subscribe((value) => (payload = value));

    fixture.componentInstance.onSave();

    expect(payload).toEqual({ mode: 'reserve', spotNumber: 'A1', type: 'CARRO', plate: null });
  });

  it('should emit close when the cancel button is clicked', () => {
    const fixture = create('create');
    let closed = false;
    fixture.componentInstance.close.subscribe(() => (closed = true));

    const cancelButton = (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>(
      '.modal-custom-footer .btn-outline-secondary',
    );
    cancelButton?.click();

    expect(closed).toBe(true);
  });
});
