import { Buyer } from './buyer.model';
import { Product } from './product.model';
import { Supplier } from './supplier.model';
import { User } from './user.model';

export interface Order {
  id: number;
  buyer: Buyer;
  supplier: Supplier;
  items: OrderItem[];
  user: User;
  totalValue: number;
  totalProducts: number;
  active: boolean;
  createdAt: Date;
}

export interface OrderItem {
  id: number;
  product: Product;
  quantity: number;
}
