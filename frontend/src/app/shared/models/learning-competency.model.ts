import {Proficiency} from '../enums/proficiency.enum';
import {Demand} from '../enums/demand.enum';
import {Category, CategoryResponse} from './category.model';
import {UserResponse} from '../../core/auth/auth.models';

export interface LearningCompetency {
  id: number;
  name: string;
  description: string;
  proficiency: Proficiency;
  demand: Demand;
  certifications: number;
  projects: number;
  courses: number;
  category: CategoryResponse;
  user: UserResponse;
}

export interface LearningResponse {
  id: number;
  name: string;
  description: string;
  proficiency: Proficiency;
  demand: Demand;
  certifications: number;
  projects: number;
  courses: number;
  category: CategoryResponse;
}

export interface LearningRequest {
  id: number;
  name: string;
  description: string;
  proficiency: Proficiency;
  demand: Demand;
  certifications: number;
  projects: number;
  courses: number;
  categoryId: number;
}
