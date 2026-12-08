import {Proficiency} from '../enums/proficiency.enum';
import {Demand} from '../enums/demand.enum';
import {CategoryResponse} from './category.model';
import {UserResponse} from '../../core/auth/auth.models';
import {Difficulty} from '../enums/difficulty.enum';
import {TimeUnit} from '../enums/time-unit.enum';

export interface WantedCompetency {
  id: number;
  name: string;
  description: string;
  difficulty: Difficulty
  demand: Demand;
  estimatedTime: number;
  timeUnit: TimeUnit;
  category: CategoryResponse;
  user: UserResponse;
}

export interface WantedResponse {
  id: number;
  name: string;
  description: string;
  difficulty: Difficulty
  demand: Demand;
  estimatedTime: number;
  timeUnit: TimeUnit;
  category: CategoryResponse;
}

export interface WantedRequest {
  id: number;
  name: string;
  description: string;
  difficulty: Difficulty
  demand: Demand;
  estimatedTime: number;
  timeUnit: TimeUnit;
  categoryId: number;
}
