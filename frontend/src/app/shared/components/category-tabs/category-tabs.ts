import {Component, input, output} from '@angular/core';
import {CategoryResponse} from '../../models/category.model';

@Component({
  imports: [],
  selector: 'app-category-tabs',
  styleUrl: './category-tabs.css',
  templateUrl: './category-tabs.html',
})
export class CategoryTabs {
  categories = input.required<CategoryResponse[]>();
  selectedCategoryId = input<number | null>(null);

  categorySelected = output<number | null>();
}
