import {Component, input, output} from '@angular/core';
import {MatButton} from '@angular/material/button';

@Component({
  imports: [
    MatButton
  ],
  selector: 'app-confirm-dialog',
  styleUrl: './confirm-dialog.css',
  templateUrl: './confirm-dialog.html',
})
export class ConfirmDialog {
  title = input<string>('Confirm Action');
  message = input<string>('Are you sure?');
  confirmText = input<string>('Delete');

  confirmed = output<void>();
  cancelled = output<void>();

  public onConfirm() {
    this.confirmed.emit();
  }

  public onCancel() {
    this.cancelled.emit();
  }
}
