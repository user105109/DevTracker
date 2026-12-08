import {Component, inject, input, OnInit, output} from '@angular/core';
import {LearningRequest, LearningResponse} from '../../models/learning-competency.model';
import {WantedRequest, WantedResponse} from '../../models/wanted-competency.model';
import {CategoryResponse} from '../../models/category.model';
import {Demand} from '../../enums/demand.enum';
import {Proficiency} from '../../enums/proficiency.enum';
import {Difficulty} from '../../enums/difficulty.enum';
import {TimeUnit} from '../../enums/time-unit.enum';
import {FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatError, MatFormField, MatInput, MatLabel} from '@angular/material/input';
import {MatOption, MatSelect} from '@angular/material/select';
import {TitleCasePipe} from '@angular/common';
import {MatButton} from '@angular/material/button';

@Component({
  imports: [
    ReactiveFormsModule,
    MatFormField,
    MatLabel,
    MatError,
    MatSelect,
    MatOption,
    TitleCasePipe,
    MatButton,
    MatInput
  ],
  selector: 'app-competency-form',
  styleUrl: './competency-form.css',
  templateUrl: './competency-form.html',
})
export class CompetencyForm implements OnInit{
  fb = inject(FormBuilder);
  type = input.required<'learning' | 'wanted'>();
  initialData = input<LearningResponse | WantedResponse | null>(null);
  categories = input<CategoryResponse[]>();
  errMessage = input<string>('');

  save = output<LearningRequest | WantedRequest>();
  cancel = output<void>();

  demands = Object.values(Demand);
  proficiencies = Object.values(Proficiency);
  difficulties = Object.values(Difficulty);
  timeUnits = Object.values(TimeUnit);

  competencyForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
    description: ['', [Validators.maxLength(255)]],
    demand: [Demand.ESSENTIAL, [Validators.required]], // replace Demand.ESSENTIAL with your default enum value
    categoryId: [null as number | null, [Validators.required]],

    proficiency: [Proficiency.BEGINNER, [Validators.required]], // replace with your default enum value
    certifications: [0, [Validators.min(0)]],
    projects: [0, [Validators.min(0)]],
    courses: [0, [Validators.min(0)]],

    difficulty: [Difficulty.MODERATE, [Validators.required]],
    estimatedTime: [1, [Validators.min(1)]],
    timeUnit: [TimeUnit.DAYS], // replace with your default enum value
  });

  ngOnInit(): void {
    const data = this.initialData();
    if (!data) {
      return;
    }

    // Patch shared fields + map category.id -> categoryId
    this.competencyForm.patchValue({
      name: data.name,
      description: data.description ?? '',
      demand: data.demand,
      categoryId: data.category.id,
    });

    // Patch mode-specific fields
    if (this.type() === 'learning') {
      const learning = data as LearningResponse;
      this.competencyForm.patchValue({
        proficiency: learning.proficiency,
        certifications: learning.certifications,
        projects: learning.projects,
        courses: learning.courses,
      });

    } else {
      const wanted = data as WantedResponse;
      this.competencyForm.patchValue({
        difficulty: wanted.difficulty,
        estimatedTime: wanted.estimatedTime,
        timeUnit: wanted.timeUnit,
      });
    }
  }

  onSubmit() {
    if (this.competencyForm.invalid) {
      return;
    }

    const raw = this.competencyForm.getRawValue();
    const trimmedName = raw.name.trim();
    if (trimmedName.length < 2) {
      return;
    }

    const basePayload = {
      name: trimmedName,
      description: raw.description,
      demand: raw.demand,
      categoryId: raw.categoryId!,
    };

    if (this.type() === 'learning') {
      this.save.emit({
        ...basePayload,
        proficiency: raw.proficiency,
        certifications: raw.certifications,
        projects: raw.projects,
        courses: raw.courses,
      } as LearningRequest);
    } else {
      this.save.emit({
        ...basePayload,
        difficulty: raw.difficulty,
        estimatedTime: raw.estimatedTime,
        timeUnit: raw.timeUnit,
      } as WantedRequest);
    }
  }

}
