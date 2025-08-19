import { CommonModule } from '@angular/common';
import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  inject,
} from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';

import { Product } from 'app/core/models/product.model';
import { ProductService } from 'app/core/services/product.service';
import { ToastService } from 'app/core/services/toast.service';
import { ConfirmationDialogComponent } from 'app/shared/components/confirmation-dialog/confirmation-dialog.component';
import { Subject, Subscription, debounceTime } from 'rxjs';
import { ProductFormComponent } from '../form/product-form.component';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatCardModule,
    MatTooltipModule,
  ],
  templateUrl: './products-list.component.html',
})
export class ProductsListComponent implements AfterViewInit, OnDestroy {
  public displayedColumns: string[] = [
    'id',
    'name',
    'price',
    'active',
    'actions',
  ];
  public dataSource: MatTableDataSource<Product> =
    new MatTableDataSource<Product>();
  public resultsLength: number = 0;
  public isLoadingResults: boolean = true;

  private filterSubject: Subject<string> = new Subject<string>();
  private filterSubscription!: Subscription;

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;
  @ViewChild('input') input!: ElementRef;

  private productService: ProductService = inject(ProductService);
  private dialog: MatDialog = inject(MatDialog);
  private toastService: ToastService = inject(ToastService);

  public ngAfterViewInit(): void {
    this.loadProducts();

    this.sort.sortChange.subscribe(() => {
      this.paginator.pageIndex = 0;
      this.loadProducts();
    });

    this.paginator.page.subscribe(() => this.loadProducts());

    this.filterSubscription = this.filterSubject
      .pipe(debounceTime(400))
      .subscribe(() => {
        this.paginator.pageIndex = 0;
        this.loadProducts();
      });
  }

  public ngOnDestroy(): void {
    this.filterSubscription.unsubscribe();
  }

  public loadProducts(): void {
    this.isLoadingResults = true;
    this.productService
      .getList({
        name: this.input.nativeElement.value,
        sort: this.sort.active,
        sortDirection: this.sort.direction,
        page: this.paginator.pageIndex,
        size: this.paginator.pageSize,
      })
      .subscribe((data) => {
        this.isLoadingResults = false;
        this.resultsLength = data.totalElements;
        this.dataSource.data = data.content;
      });
  }

  public applyFilter(event: Event): void {
    const filterValue = (event.target as HTMLInputElement).value;
    this.filterSubject.next(filterValue);
  }

  public openProductForm(product?: Product): void {
    const dialogRef = this.dialog.open(ProductFormComponent, {
      width: '500px',
      disableClose: true,
      data: { product },
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.loadProducts();
      }
    });
  }

  public toggleStatus(product: Product): void {
    const dialogRef = this.dialog.open(ConfirmationDialogComponent, {
      data: {
        title: 'Confirmar Ação',
        message: `Deseja realmente ${
          product.deletedAt ? 'ativar' : 'inativar'
        } este produto?`,
      },
    });

    dialogRef.afterClosed().subscribe((confirmed) => {
      if (confirmed) {
        this.productService.toggleStatus(product.id!).subscribe(() => {
          this.toastService.success('Status do produto alterado com sucesso!');
          this.loadProducts();
        });
      }
    });
  }
}
