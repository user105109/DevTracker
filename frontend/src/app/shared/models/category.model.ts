import {UserResponse} from '../../core/auth/auth.models';

export interface Category {
  id: number,
  name: string,
  user: UserResponse
}

export interface CategoryResponse {
  id: number;
  name: string;
}

export interface CategoryRequest {
  name: string;
}
