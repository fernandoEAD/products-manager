import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import {
  FormArray,
  FormBuilder,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialog,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltip } from '@angular/material/tooltip';
import { getFormErrorMessage } from 'app/core/helpers/form-error.helper';
import { Buyer } from 'app/core/models/buyer.model';
import { Order, OrderItem } from 'app/core/models/order.model';
import { Page } from 'app/core/models/page.model';
import { Product } from 'app/core/models/product.model';
import { Supplier } from 'app/core/models/supplier.model';
import { BuyerService } from 'app/core/services/buyer.service';
import { OrderService } from 'app/core/services/order.service';
import { ProductService } from 'app/core/services/product.service';
import { SupplierService } from 'app/core/services/supplier.service';
import { ToastService } from 'app/core/services/toast.service';
import { BuyerFormComponent } from 'app/features/buyers/form/buyer-form.component';
import { ProductFormComponent } from 'app/features/products/form/product-form.component';
import { SupplierFormComponent } from 'app/features/suppliers/form/supplier-form.component';
import { NgxCurrencyDirective } from 'ngx-currency';
import { BehaviorSubject } from 'rxjs';
import { distinctUntilChanged, finalize, startWith } from 'rxjs/operators';

type OrderItemFormGroup = FormGroup<{
  id: FormControl<number | null>;
  product: FormControl<Product | null>;
  quantity: FormControl<number>;
  price: FormControl<number | null>;
}>;

@Component({
  selector: 'app-order-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatSelectModule,
    MatExpansionModule,
    NgxCurrencyDirective,
    MatTooltip,
    MatProgressSpinnerModule,
  ],
  templateUrl: './order-form.component.html',
})
export class OrderFormComponent implements OnInit {
  private readonly fb: FormBuilder = inject(FormBuilder);
  private readonly dialogRef: MatDialogRef<OrderFormComponent> =
    inject(MatDialogRef);
  private readonly data: { order?: Order } = inject(MAT_DIALOG_DATA);
  private readonly toastService: ToastService = inject(ToastService);
  private readonly orderService: OrderService = inject(OrderService);
  private readonly buyerService: BuyerService = inject(BuyerService);
  private readonly supplierService: SupplierService = inject(SupplierService);
  private readonly productService: ProductService = inject(ProductService);
  private readonly dialog: MatDialog = inject(MatDialog);

  public getErrorMessage = getFormErrorMessage;

  public orderForm: FormGroup<{
    buyer: FormControl<Buyer | null>;
    supplier: FormControl<Supplier | null>;
    products: FormArray<OrderItemFormGroup>;
    totalValue: FormControl<number | null>;
    active: FormControl<boolean>;
  }>;
  public isEditMode: boolean = false;
  private order?: Order;

  public buyers$ = new BehaviorSubject<Buyer[]>([]);
  public buyerLoading: boolean = false;
  public hasMoreBuyers: boolean = true;
  private buyerPage: number = 0;
  private readonly pageSize: number = 10;

  public suppliers$ = new BehaviorSubject<Supplier[]>([]);
  public supplierLoading: boolean = false;
  public hasMoreSuppliers: boolean = true;
  private supplierPage: number = 0;

  public products$ = new BehaviorSubject<Product[]>([]);
  public productLoading: boolean = false;
  public hasMoreProducts: boolean = true;
  private productPage: number = 0;

  constructor() {
    this.orderForm = this.fb.group({
      buyer: new FormControl<Buyer | null>(null, Validators.required),
      supplier: new FormControl<Supplier | null>(null, Validators.required),
      products: this.fb.array<OrderItemFormGroup>([], Validators.required),
      totalValue: new FormControl<number | null>({ value: 0, disabled: true }),
      active: new FormControl(true, { nonNullable: true }),
    });
  }

  public ngOnInit(): void {
    this.order = this.data.order;
    this.isEditMode = !!this.order;

    if (this.isEditMode && this.order) {
      if (this.order.buyer) {
        this.buyers$.next([this.order.buyer]);
      }
      if (this.order.supplier) {
        this.suppliers$.next([this.order.supplier]);
      }

      const orderProducts = this.order.items.map((item) => item.product);
      if (orderProducts.length > 0) {
        this.products$.next(orderProducts);
      }

      this.orderForm.patchValue({
        buyer: this.order.buyer,
        supplier: this.order.supplier,
        active: !!this.order.active,
        totalValue: this.order.totalValue,
      });

      this.order.items.forEach((item: OrderItem): void => {
        this.addProduct(item);
      });
    }

    this.loadBuyers();
    this.loadSuppliers();
    this.loadProducts();
  }

  public get productsFormArray(): FormArray<OrderItemFormGroup> {
    return this.orderForm.get('products') as FormArray<OrderItemFormGroup>;
  }

  public addProduct(item?: Partial<OrderItem>): void {
    const productGroup: OrderItemFormGroup = this.fb.group({
      id: new FormControl<number | null>(item?.id ?? null),
      product: new FormControl<Product | null>(
        item?.product ?? null,
        Validators.required
      ),
      quantity: new FormControl(item?.quantity ?? 1, {
        nonNullable: true,
        validators: [Validators.required, Validators.min(1)],
      }),
      price: new FormControl<number | null>({ value: 0, disabled: true }),
    });

    productGroup
      .get('product')
      ?.valueChanges.pipe(
        startWith(item?.product ?? null),
        distinctUntilChanged()
      )
      .subscribe((): void => {
        this.updateProductPrice(productGroup);
        this.calculateTotalValue();
      });

    productGroup.get('quantity')?.valueChanges.subscribe((): void => {
      this.updateProductPrice(productGroup);
      this.calculateTotalValue();
    });

    this.productsFormArray.push(productGroup);
  }

  public removeProduct(index: number): void {
    this.productsFormArray.removeAt(index);
    this.calculateTotalValue();
  }

  public calculateTotalValue(): void {
    const total = this.productsFormArray.controls.reduce(
      (sum: number, productGroup: OrderItemFormGroup) =>
        sum + (productGroup.get('price')?.value || 0),
      0
    );
    this.orderForm.get('totalValue')?.setValue(total);
  }

  public onSave(): void {
    if (this.orderForm.invalid) {
      this.orderForm.markAllAsTouched();
      this.toastService.error('Por favor, corrija os erros no formulário.');
      return;
    }

    const formValue = this.orderForm.getRawValue();

    const orderData = {
      buyer: formValue.buyer,
      supplier: formValue.supplier,
      items: formValue.products.map(
        (p: {
          id: number | null;
          product: Product | null;
          quantity: number;
        }) => ({
          id: p.id,
          product: p.product,
          quantity: p.quantity,
        })
      ),
      active: formValue.active,
      totalValue: formValue.totalValue,
    };

    const action = this.isEditMode
      ? this.orderService.update(this.order!.id!, orderData as Order)
      : this.orderService.create(orderData as Order);

    const message = this.isEditMode
      ? 'Pedido atualizado com sucesso!'
      : 'Pedido criado com sucesso!';

    action.subscribe((): void => {
      this.toastService.success(message);
      this.dialogRef.close(true);
    });
  }

  public onCancel(): void {
    this.dialogRef.close();
  }
  public createNewProduct(): void {
    const dialogRef = this.dialog.open(ProductFormComponent, {
      width: '450px',
    });

    dialogRef.afterClosed().subscribe((wasCreated: boolean): void => {
      if (wasCreated) {
        this.toastService.success('Produto criado com sucesso!');
        this.productPage = 0;
        this.products$.next([]);
        this.loadProducts();
      }
    });
  }

  public createNewBuyer(): void {
    const dialogRef: MatDialogRef<BuyerFormComponent, Buyer> = this.dialog.open(
      BuyerFormComponent,
      { width: '450px' }
    );

    dialogRef.afterClosed().subscribe((newBuyer?: Buyer): void => {
      if (newBuyer) {
        this.loadBuyers();
        this.orderForm.get('buyer')?.setValue(newBuyer);
        this.toastService.success(
          'Comprador criado e selecionado com sucesso!'
        );
      }
    });
  }

  public createNewSupplier(): void {
    const dialogRef: MatDialogRef<SupplierFormComponent, Supplier> =
      this.dialog.open(SupplierFormComponent, { width: '450px' });

    dialogRef.afterClosed().subscribe((newSupplier?: Supplier): void => {
      if (newSupplier) {
        this.loadSuppliers();
        this.orderForm.get('supplier')?.setValue(newSupplier);
        this.toastService.success(
          'Fornecedor criado e selecionado com sucesso!'
        );
      }
    });
  }

  public onSelectClose(): void {
    setTimeout((): void => {
      const buyerValue = this.orderForm.get('buyer')?.value;
      const supplierValue = this.orderForm.get('supplier')?.value;

      if (!buyerValue) {
        this.loadBuyers();
      }

      if (!supplierValue) {
        this.loadSuppliers();
      }
    }, 200);
  }

  public loadProductsOnClose(): void {
    this.productPage = 0;
    this.products$.next([]);
    this.loadProducts();
  }

  public compareFn<T extends { id: number }>(a: T, b: T): boolean {
    return a && b ? a.id === b.id : a === b;
  }

  public isProductAlreadyInOrder(
    currentProductGroup: OrderItemFormGroup,
    product: Product
  ): boolean {
    const selectedProductIds = this.productsFormArray.controls
      .filter((group: OrderItemFormGroup) => group !== currentProductGroup)
      .map((group: OrderItemFormGroup) => group.get('product')?.value?.id)
      .filter((id): id is number => id !== undefined);

    return selectedProductIds.includes(product.id!);
  }

  public loadMoreSuppliers(): void {
    if (this.supplierLoading || !this.hasMoreSuppliers) {
      return;
    }

    this.supplierLoading = true;
    this.supplierPage++;
    this.supplierService
      .getList({
        page: this.supplierPage,
        size: this.pageSize,
      })
      .pipe(finalize((): boolean => (this.supplierLoading = false)))
      .subscribe((pageData: Page<Supplier>): void => {
        const currentSuppliers = this.suppliers$.getValue();
        const newSuppliers = pageData.content.filter(
          (newSupplier: Supplier) =>
            !currentSuppliers.some((s: Supplier) => s.id === newSupplier.id)
        );
        this.suppliers$.next([...currentSuppliers, ...newSuppliers]);
        this.hasMoreSuppliers = !pageData.last;
      });
  }

  public loadMoreBuyers(): void {
    if (this.buyerLoading || !this.hasMoreBuyers) {
      return;
    }

    this.buyerLoading = true;
    this.buyerPage++;
    this.buyerService
      .getList({
        page: this.buyerPage,
        size: this.pageSize,
      })
      .pipe(finalize((): boolean => (this.buyerLoading = false)))
      .subscribe((pageData: Page<Buyer>): void => {
        const currentBuyers = this.buyers$.getValue();
        const newBuyers = pageData.content.filter(
          (newBuyer: Buyer) =>
            !currentBuyers.some((b: Buyer) => b.id === newBuyer.id)
        );
        this.buyers$.next([...currentBuyers, ...newBuyers]);
        this.hasMoreBuyers = !pageData.last;
      });
  }

  public loadMoreProducts(): void {
    if (this.productLoading || !this.hasMoreProducts) {
      return;
    }

    this.productLoading = true;
    this.productPage++;
    this.productService
      .getList({
        page: this.productPage,
        size: this.pageSize,
        active: true,
      })
      .pipe(finalize((): boolean => (this.productLoading = false)))
      .subscribe((pageData: Page<Product>): void => {
        const currentProducts = this.products$.getValue();
        const newProducts = pageData.content.filter(
          (newProduct: Product) =>
            !currentProducts.some((p: Product) => p.id === newProduct.id)
        );
        this.products$.next([...currentProducts, ...newProducts]);
        this.hasMoreProducts = !pageData.last;
      });
  }

  private loadProducts(): void {
    this.productLoading = true;
    this.productService
      .getList({ page: this.productPage, size: this.pageSize, active: true })
      .pipe(finalize((): boolean => (this.productLoading = false)))
      .subscribe((pageData: Page<Product>): void => {
        const currentProducts = this.products$.getValue();
        const newProducts = pageData.content.filter(
          (newProduct: Product) =>
            !currentProducts.some((p: Product) => p.id === newProduct.id)
        );
        this.products$.next([...currentProducts, ...newProducts]);
        this.hasMoreProducts = !pageData.last;
      });
  }

  private loadBuyers(): void {
    this.buyerLoading = true;
    this.buyerService
      .getList()
      .pipe(finalize((): boolean => (this.buyerLoading = false)))
      .subscribe((page: Page<Buyer>): void => {
        const currentSelected = this.orderForm.get('buyer')?.value;
        const list = page.content;

        if (
          currentSelected &&
          !list.some((b: Buyer) => b.id === currentSelected.id)
        ) {
          list.unshift(currentSelected);
        }

        this.buyers$.next(list);
        this.hasMoreBuyers = !page.last;
      });
  }

  private loadSuppliers(): void {
    this.supplierLoading = true;
    this.supplierService
      .getList()
      .pipe(finalize((): boolean => (this.supplierLoading = false)))
      .subscribe((page: Page<Supplier>): void => {
        const currentSelected = this.orderForm.get('supplier')?.value;
        const list = page.content;

        if (
          currentSelected &&
          !list.some((s: Supplier) => s.id === currentSelected.id)
        ) {
          list.unshift(currentSelected);
        }

        this.suppliers$.next(list);
        this.hasMoreSuppliers = !page.last;
      });
  }

  private updateProductPrice(productGroup: OrderItemFormGroup): void {
    const product = productGroup.get('product')?.value;
    const quantity = productGroup.get('quantity')?.value;
    if (product && quantity) {
      productGroup.get('price')?.setValue(product.price * quantity);
    }
  }
}
