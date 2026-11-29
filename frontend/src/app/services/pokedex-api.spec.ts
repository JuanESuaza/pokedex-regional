import { TestBed } from '@angular/core/testing';

import { PokedexApi } from './pokedex-api';

describe('PokedexApi', () => {
  let service: PokedexApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PokedexApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
