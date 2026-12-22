export type Role = 'USER' | 'MANAGER' | 'ADMIN';

export interface Badge {
  token: string;
  username: string;
  role: Role;
}

export interface Part {
  id: number;
  sku: string;
  name: string;
  category: string;
  shelf: string;
  priceCents: number;
  stock: number;
  minimumStock: number;
}

export interface PartLine {
  sku: string;
  name: string;
  quantity: number;
}

export type OrderStatus = 'OPEN' | 'IN_PROGRESS' | 'DONE';

export interface ServiceOrder {
  id: number;
  licensePlateId: string;
  carName: string;
  odometerKm: number;
  status: OrderStatus;
  openedAt: string;
  startedAt: string | null;
  finishedAt: string | null;
  mechanic: string | null;
  parts: PartLine[];
}

export interface Withdrawal {
  id: number;
  reason: 'ORDER' | 'MAINTENANCE' | 'COUNTER';
  reference: string | null;
  status: 'ACTIVE' | 'RETURNED';
  createdAt: string;
  items: PartLine[];
}

export interface FleetCar {
  licensePlateId: string;
  carName: string;
  odometerKm: number;
  lastMaintenanceKm: number;
  nextAtKm: number;
}
