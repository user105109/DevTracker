import {Component, inject, OnInit, signal} from '@angular/core';
import {LearningService} from '../../core/services/competencies.service';
import {LearningCompetency, LearningRequest, LearningResponse} from '../../shared/models/learning-competency.model';
import {FormBuilder} from '@angular/forms';
import {CategoryService} from '../../core/services/category.service';
import {CategoryResponse} from '../../shared/models/category.model';
import {firstValueFrom} from 'rxjs';
import {WantedRequest} from '../../shared/models/wanted-competency.model';
import {MatButton} from '@angular/material/button';
import {CategoryTabs} from '../../shared/components/category-tabs/category-tabs';
import {CompetencyCard} from '../../shared/components/competency-card/competency-card';
import {CompetencyForm} from '../../shared/components/competency-form/competency-form';
import {ConfirmDialog} from '../../shared/components/confirm-dialog/confirm-dialog';

@Component({
  imports: [
    MatButton,
    CategoryTabs,
    CompetencyCard,
    CompetencyForm,
    ConfirmDialog
  ],
  selector: 'app-my-competencies',
  styleUrl: './my-competencies.css',
  templateUrl: './my-competencies.html',
})
export class MyCompetencies implements OnInit{
  competencyService = inject(LearningService);
  categoryService = inject(CategoryService);

  competencies= signal<LearningResponse[]>([]);
  categories= signal<CategoryResponse[]>([]);

  isModalOpen: boolean = false;
  editingCompetency: null | LearningResponse = null;
  errMessage = signal<string>('');
  competencyToDelete: LearningResponse | null = null;

  selectedCategoryId: number | null = null;

  get filteredCompetencies(): LearningResponse[] {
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

  openEditModal(competency: LearningResponse) {
    this.editingCompetency = competency;
    this.isModalOpen = true;
    this.errMessage.set('');
  }

  closeModal() {
    this.editingCompetency = null;
    this.isModalOpen = false;
    this.errMessage.set('');
  }

  openDeleteModal(competency: LearningResponse) {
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
    const request = payload as LearningRequest;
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
}
