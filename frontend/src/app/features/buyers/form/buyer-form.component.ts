import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { getFormErrorMessage } from '../../../core/helpers/form-error.helper';
import { BuyerService } from '../../../core/services/buyer.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-buyer-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatDialogModule,
    MatIconModule,
  ],
  template: `
    <div class="p-6 border-b bg-blue-50 rounded-t-lg">
      <div class="flex items-center">
        <mat-icon class="!text-blue-600 mr-4 text-3xl">person_add</mat-icon>
        <h1 mat-dialog-title class="!text-3xl !font-bold !text-blue-800 !mb-0">
          Novo Comprador
        </h1>
      </div>
    </div>

    <div mat-dialog-content class="p-8 bg-white rounded-b-lg">
      <form [formGroup]="form">
        <mat-form-field appearance="outline" class="w-full">
          <mat-label>Nome do Comprador</mat-label>
          <input
            matInput
            formControlName="name"
            required
            cdkFocusInitial
            class="rounded-md focus:outline-none transition duration-200 ease-in-out py-2 px-3 text-gray-800 border border-gray-300"
          />
          <mat-icon matSuffix class="text-gray-400">person</mat-icon>
          <mat-error class="text-red-600 text-sm mt-1">{{
            getErrorMessage(form.get('name'))
          }}</mat-error>
        </mat-form-field>
      </form>
    </div>

    <div
      mat-dialog-actions
      align="end"
      class="p-4 bg-gray-50 border-t rounded-b-lg"
    >
      <button
        mat-stroked-button
        (click)="dialogRef.close()"
        class="px-6 py-2 rounded-lg hover:bg-gray-200 transition duration-200 ease-in-out"
      >
        Cancelar
      </button>
      <button
        mat-raised-button
        color="primary"
        [disabled]="!form.valid"
        (click)="onSubmit()"
        class="ml-3 px-6 py-2 rounded-lg hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 transition duration-300"
      >
        <mat-icon class="mr-1">save</mat-icon>
        Salvar
      </button>
    </div>
  `,
})
export class BuyerFormComponent {
  private readonly fb: FormBuilder = inject(FormBuilder);
  public readonly dialogRef: MatDialogRef<BuyerFormComponent> =
    inject(MatDialogRef);
  private readonly buyerService: BuyerService = inject(BuyerService);
  private readonly toastService: ToastService = inject(ToastService);

  public form: FormGroup;
  public getErrorMessage = getFormErrorMessage;

  constructor() {
    this.form = this.fb.group({
      name: ['', Validators.required],
    });
  }

  public onSubmit(): void {
    if (this.form.valid) {
      this.buyerService.createBuyer(this.form.value).subscribe((newBuyer) => {
        this.toastService.success('Comprador criado com sucesso!');
        this.dialogRef.close(newBuyer);
      });
    }
  }
}
