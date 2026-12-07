import {inject, Service} from '@angular/core';
import {ApiService} from './api.service';
import {CategoryRequest, CategoryResponse} from '../../shared/models/category.model';
import {Observable} from 'rxjs';

@Service()
export class CategoryService {
  apiService = inject(ApiService);

  public createCategory(request: CategoryRequest): Observable<CategoryResponse> {
    return this.apiService.post('/categories', request);
  }

  public getAllCategories(): Observable<CategoryResponse[]> {
    return this.apiService.get('/categories');
  }

  public updateCategory(id: number, request: CategoryRequest): Observable<CategoryResponse> {
    return this.apiService.put(`/categories/${id}`, request);
  }

  public deleteCategory(id: number): Observable<CategoryResponse> {
    return this.apiService.delete(`/categories/${id}`);
  }
}
