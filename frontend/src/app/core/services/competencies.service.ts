import {inject, Service} from '@angular/core';
import {ApiService} from './api.service';
import {LearningRequest, LearningResponse} from '../../shared/models/learning-competency.model';
import {Observable} from 'rxjs';

@Service()
export class LearningService {
  apiService = inject(ApiService);

  public createCompetency(request: LearningRequest): Observable<LearningResponse> {
    return this.apiService.post('/my-competencies', request);
  }

  public getAllCompetencies(): Observable<LearningResponse[]> {
    return this.apiService.get('/my-competencies');
  }

  public getCompetency(id: number): Observable<LearningResponse> {
    return this.apiService.get(`/my-competencies/${id}`);
  }

  public updateCompetency(id: number, request: LearningRequest): Observable<LearningResponse> {
    return this.apiService.put(`/my-competencies/${id}`, request);
  }

  public deleteCompetency(id: number): Observable<LearningResponse> {
    return this.apiService.delete(`/my-competencies/${id}`);
  }
}
