import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Product } from 'app/core/models/product.model';
import { ProductService } from 'app/core/services/product.service';
import { ToastService } from 'app/core/services/toast.service';
import { NgxCurrencyDirective } from 'ngx-currency';

@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    NgxCurrencyDirective,
  ],
  templateUrl: './product-form.component.html',
})
export class ProductFormComponent implements OnInit {
  public productForm: FormGroup;
  public isEditMode: boolean = false;
  private product?: Product;

  private fb: FormBuilder = inject(FormBuilder);
  private dialogRef: MatDialogRef<ProductFormComponent> = inject(MatDialogRef);
  private data: { product?: Product } = inject(MAT_DIALOG_DATA);
  private productService: ProductService = inject(ProductService);
  private toastService: ToastService = inject(ToastService);

  constructor() {
    this.productForm = this.fb.group({
      name: ['', Validators.required],
      price: ['', Validators.required],
    });
  }

  public ngOnInit(): void {
    this.product = this.data.product;
    if (this.product) {
      this.isEditMode = true;
      this.productForm.patchValue(this.product);
    }
  }

  public onSave(): void {
    if (this.productForm.invalid) {
      return;
    }

    const productData = this.productForm.getRawValue();

    const action =
      this.isEditMode && this.product
        ? this.productService.update(this.product.id!, productData)
        : this.productService.create(productData);

    const message = this.isEditMode
      ? 'Produto atualizado com sucesso!'
      : 'Produto criado com sucesso!';

    action.subscribe(() => {
      this.toastService.success(message);
      this.dialogRef.close(true);
    });
  }

  public onCancel(): void {
    this.dialogRef.close();
  }
}
