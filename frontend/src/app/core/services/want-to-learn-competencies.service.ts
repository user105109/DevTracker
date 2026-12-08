import {inject, Service} from '@angular/core';
import {ApiService} from './api.service';
import {Observable} from 'rxjs';
import {WantedRequest, WantedResponse} from '../../shared/models/wanted-competency.model';
import {LearningResponse} from '../../shared/models/learning-competency.model';

@Service()
export class WantToLearnService {
  apiService = inject(ApiService);

  startLearning(id: number): Observable<LearningResponse> {
    return this.apiService.post(`/want-to-learn/${id}/start-learning`, {}); // match your controller base path
  }

  public createCompetency(request: WantedRequest): Observable<WantedResponse> {
    return this.apiService.post('/want-to-learn', request);
  }

  public getAllCompetencies(): Observable<WantedResponse[]> {
    return this.apiService.get('/want-to-learn');
  }

  public getCompetency(id: number): Observable<WantedResponse> {
    return this.apiService.get(`/want-to-learn/${id}`);
  }

  public updateCompetency(id: number, request: WantedRequest): Observable<WantedResponse> {
    return this.apiService.put(`/want-to-learn/${id}`, request);
  }

  public deleteCompetency(id: number): Observable<WantedResponse> {
    return this.apiService.delete(`/want-to-learn/${id}`);
  }
}
