import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MyCompetencies } from './my-competencies';

describe('MyCompetencies', () => {
  let component: MyCompetencies;
  let fixture: ComponentFixture<MyCompetencies>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MyCompetencies],
    }).compileComponents();

    fixture = TestBed.createComponent(MyCompetencies);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
