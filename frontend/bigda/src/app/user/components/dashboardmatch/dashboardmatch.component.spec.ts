import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DashboardmatchComponent } from './dashboardmatch.component';

describe('DashboardmatchComponent', () => {
  let component: DashboardmatchComponent;
  let fixture: ComponentFixture<DashboardmatchComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ DashboardmatchComponent ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DashboardmatchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
