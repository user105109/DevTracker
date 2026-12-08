import {Component, inject, OnInit, signal} from '@angular/core';
import {Category, CategoryResponse} from '../../shared/models/category.model';
import {FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {CategoryService} from '../../core/services/category.service';
import {firstValueFrom} from 'rxjs';
import {MatButton} from '@angular/material/button';
import {MatError, MatFormField, MatInput, MatLabel} from '@angular/material/input';
import {ConfirmDialog} from '../../shared/components/confirm-dialog/confirm-dialog';

@Component({
  imports: [
    MatButton,
    ReactiveFormsModule,
    MatFormField,
    MatLabel,
    MatInput,
    MatError,
    ConfirmDialog
  ],
  selector: 'app-categories',
  styleUrl: './categories.css',
  templateUrl: './categories.html',
})
export class Categories implements OnInit{
  categoryService = inject(CategoryService);
  categories= signal<CategoryResponse[]>([]);
  isModalOpen: boolean = false;
  editingCategory: null | CategoryResponse = null;
  fb = inject(FormBuilder);
  errMessage = signal<string>('');
  categoryToDelete: CategoryResponse | null = null;

  categoryForm = this.fb.nonNullable.group
  (
    {
      name: ['', [Validators.required, Validators.minLength(2)]]
    }
  )

  async ngOnInit() {
    try {
      const cat = await firstValueFrom(this.categoryService.getAllCategories());

      this.categories.set(cat);

    } catch (error) {
      console.error('Error fetching data:', error);
      this.errMessage.set('Error fetching data');
    }
  }

  openAddModal() {
    this.editingCategory = null;
    this.categoryForm.reset();
    this.isModalOpen = true;
    this.errMessage.set('');
  }

  openEditModal(category: CategoryResponse) {
    this.editingCategory = category;
    this.categoryForm.patchValue({name: category.name});
    this.isModalOpen = true;
    this.errMessage.set('');
  }

  closeModal() {
    this.editingCategory = null;
    this.isModalOpen = false;
    this.categoryForm.reset();
    this.errMessage.set('');
  }

  async saveCategory() {
    if (this.categoryForm.invalid) {
      return;
    }

    const name = this.categoryForm.getRawValue().name.trim();

    if (!name || name.length < 2) {
      return;
    }

    try {
      if (this.editingCategory == null) {
        const created = await firstValueFrom(this.categoryService.createCategory({name}));
        this.categories.update((categories) => [...categories, created]);
      }
      else if (this.editingCategory) {
        const updated = await firstValueFrom(this.categoryService.updateCategory(this.editingCategory.id, {name}));
        this.categories.update((categories) => categories.map((category) => category.id === updated.id ? updated : category));
      }

      this.errMessage.set('');
      this.closeModal();

    } catch (error) {
      this.errMessage.set('Error saving category.');
      console.error('Error saving category:', error);
    }
  }

  openDeleteModal(category: CategoryResponse) {
    this.errMessage.set('');
    this.categoryToDelete = category;
  }

  async confirmDelete() {
    if (!this.categoryToDelete) {
      return;
    }

    const target = this.categoryToDelete;
    this.categoryToDelete = null;

    try {
      this.errMessage.set('');
      await firstValueFrom(this.categoryService.deleteCategory(target.id));
      this.categories.update(list => list.filter(c => c.id !== target.id));
    } catch (error: any) {
      this.errMessage.set(error?.error?.message || 'Error deleting category.');
      console.error('Error deleting category:', error);
    }
  }
}
