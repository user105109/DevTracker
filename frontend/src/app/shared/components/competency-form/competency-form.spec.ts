import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CompetencyForm } from './competency-form';

describe('CompetencyForm', () => {
  let component: CompetencyForm;
  let fixture: ComponentFixture<CompetencyForm>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CompetencyForm],
    }).compileComponents();

    fixture = TestBed.createComponent(CompetencyForm);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
