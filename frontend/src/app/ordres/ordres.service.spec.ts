import { TestBed } from '@angular/core/testing';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { OrdresService } from './ordres.service';
import { OrdreBourse } from './ordre.model';

describe('OrdresService', () => {
  let service: OrdresService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(OrdresService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('lister() fait un GET /api/ordres avec le param client', () => {
    const attendu: OrdreBourse[] = [
      {
        id: 1,
        codeClient: 'C1',
        quantite: 10,
        coursLimite: 42.5,
        statut: 'RECU',
        fraisPercus: 0,
        agiosPercus: 0,
        dateCreation: '2026-01-01T10:00:00',
        dateExecution: null,
      },
    ];

    let recu: OrdreBourse[] | undefined;
    service.lister('C1').subscribe((o) => (recu = o));

    const req = httpMock.expectOne(
      (r) => r.url === '/api/ordres' && r.params.get('client') === 'C1',
    );
    expect(req.request.method).toBe('GET');
    req.flush(attendu);

    expect(recu).toEqual(attendu);
  });

  it('executer(id) fait un POST /api/ordres/{id}/executer', () => {
    service.executer(1).subscribe();

    const req = httpMock.expectOne('/api/ordres/1/executer');
    expect(req.request.method).toBe('POST');
    req.flush({});
  });
});
