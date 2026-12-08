import {Component, inject, OnInit, signal} from '@angular/core';
import {CategoryService} from '../../core/services/category.service';
import {CategoryResponse} from '../../shared/models/category.model';
import {firstValueFrom} from 'rxjs';
import {WantedRequest, WantedResponse} from '../../shared/models/wanted-competency.model';
import {MatButton} from '@angular/material/button';
import {CategoryTabs} from '../../shared/components/category-tabs/category-tabs';
import {CompetencyCard} from '../../shared/components/competency-card/competency-card';
import {CompetencyForm} from '../../shared/components/competency-form/competency-form';
import {ConfirmDialog} from '../../shared/components/confirm-dialog/confirm-dialog';
import {WantToLearnService} from '../../core/services/want-to-learn-competencies.service';
import {LearningRequest} from '../../shared/models/learning-competency.model';

@Component({
  imports: [
    MatButton,
    CategoryTabs,
    CompetencyCard,
    CompetencyForm,
    ConfirmDialog
  ],
  selector: 'app-want-to-learn',
  templateUrl: './want-to-learn.html',
})
export class WantToLearn implements OnInit{
  competencyService = inject(WantToLearnService);
  categoryService = inject(CategoryService);

  competencies= signal<WantedResponse[]>([]);
  categories= signal<CategoryResponse[]>([]);

  isModalOpen: boolean = false;
  editingCompetency: null | WantedResponse = null;
  errMessage = signal<string>('');
  competencyToDelete: WantedResponse | null = null;

  selectedCategoryId: number | null = null;

  get filteredCompetencies(): WantedResponse[] {
    if (this.selectedCategoryId === null) {
      return this.competencies();
    }
    return this.competencies().filter(c => c.category.id === this.selectedCategoryId);
  }


  async ngOnInit() {
    try {
      const [cat, comp] = await Promise.all([
        firstValueFrom(this.categoryService.getAllCategories()),
        firstValueFrom(this.competencyService.getAllCompetencies())
      ]);

      this.categories.set(cat);
      this.competencies.set(comp);

    } catch (error) {
      console.error('Error fetching data:', error);
      this.errMessage.set('Error fetching data');
    }
  }

  openAddModal() {
    this.editingCompetency = null;
    this.isModalOpen = true;
    this.errMessage.set('');
  }

  openEditModal(competency: WantedResponse) {
    this.editingCompetency = competency;
    this.isModalOpen = true;
    this.errMessage.set('');
  }

  closeModal() {
    this.editingCompetency = null;
    this.isModalOpen = false;
    this.errMessage.set('');
  }

  openDeleteModal(competency: WantedResponse) {
    this.errMessage.set('');
    this.competencyToDelete = competency;
  }

  async confirmDelete() {
    if (!this.competencyToDelete) {
      return;
    }

    const target = this.competencyToDelete;
    this.competencyToDelete = null;

    try {
      this.errMessage.set('');
      await firstValueFrom(this.competencyService.deleteCompetency(target.id));
      this.competencies.update(list => list.filter(c => c.id !== target.id));
    } catch (error: any) {
      this.errMessage.set(error?.error?.message || 'Error deleting competency.');
      console.error('Error deleting competency:', error);
    }
  }

  async handleSave(payload: LearningRequest | WantedRequest) {
    const request = payload as WantedRequest;
    try {
      if (this.editingCompetency === null) {
        const created = await firstValueFrom(this.competencyService.createCompetency(request));
        this.competencies.update(list => [...list, created]);
      } else {
        const updated = await firstValueFrom(
          this.competencyService.updateCompetency(this.editingCompetency.id, request)
        );
        this.competencies.update(list =>
          list.map(c => (c.id === updated.id ? updated : c))
        );
      }
      this.closeModal();
    } catch (error: any) {
      this.errMessage.set(error?.error?.message || 'Error saving competency.');
    }
  }

  async startLearning(competency: WantedResponse) {
    try {
      this.errMessage.set('');
      await firstValueFrom(this.competencyService.startLearning(competency.id));
      this.competencies.update(list => list.filter(c => c.id !== competency.id));
    } catch (error: any) {
      this.errMessage.set(error?.error?.message || 'Error moving competency.');
    }
  }
}
