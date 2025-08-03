import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreerequipeComponent } from './creerequipe.component';

describe('CreerequipeComponent', () => {
  let component: CreerequipeComponent;
  let fixture: ComponentFixture<CreerequipeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ CreerequipeComponent ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CreerequipeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
