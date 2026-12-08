import {Component, input, output} from '@angular/core';
import {LearningResponse} from '../../models/learning-competency.model';
import {WantedResponse} from '../../models/wanted-competency.model';
import {MatIconButton} from '@angular/material/button';
import {MatIcon} from '@angular/material/icon';
import {LowerCasePipe, TitleCasePipe} from '@angular/common';

@Component({
  imports: [
    MatIconButton,
    MatIcon,
    TitleCasePipe,
    LowerCasePipe
  ],
  selector: 'app-competency-card',
  styleUrl: './competency-card.css',
  templateUrl: './competency-card.html',
})
export class CompetencyCard {
  type = input.required<'learning' | 'wanted'>();
  competency = input.required<LearningResponse | WantedResponse>();

  edit = output<void>();
  move = output<void>();
  delete = output<void>();


  get asLearning() {
    return this.competency() as LearningResponse;
  }

  get asWanted() {
    return this.competency() as WantedResponse;
  }
}
