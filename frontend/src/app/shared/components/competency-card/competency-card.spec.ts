import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CompetencyCard } from './competency-card';

describe('CompetencyCard', () => {
  let component: CompetencyCard;
  let fixture: ComponentFixture<CompetencyCard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CompetencyCard],
    }).compileComponents();

    fixture = TestBed.createComponent(CompetencyCard);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
