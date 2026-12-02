export type Role =
  | "SUPER_ADMIN"
  | "PROCUREMENT_MANAGER"
  | "DEPARTMENT_MANAGER"
  | "FINANCE_OFFICER"
  | "EMPLOYEE"
  | "VENDOR";

export interface Session {
  token: string;
  email: string;
  fullName: string;
  role: Role;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  number: number;
  size: number;
}

export interface RequisitionItem {
  id: number;
  itemName: string;
  specification: string | null;
  quantity: number;
  estimatedUnitCost: number;
  estimatedTotalCost: number;
}

export interface Requisition {
  id: number;
  requisitionNumber: string;
  title: string;
  description: string | null;
  department: string;
  requestedBy: string;
  status: string;
  totalEstimatedCost: number;
  items: RequisitionItem[];
}

export interface Approval {
  id: number;
  requisitionId: number;
  approverEmail: string;
  approverRole: string;
  level: number;
  status: string;
  comment: string | null;
  decidedAt: string | null;
}

export interface Vendor {
  id: number;
  companyName: string;
  contactPerson: string;
  email: string;
  phone: string | null;
  address: string | null;
  taxId: string | null;
  bankDetails: string | null;
  category: string | null;
  rating: number | null;
  status: string;
}

export interface PurchaseOrderItem {
  id: number;
  itemName: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
}

export interface PurchaseOrder {
  id: number;
  poNumber: string;
  requisitionId: number;
  vendorId: number;
  status: string;
  expectedDeliveryDate: string | null;
  subtotal: number;
  taxAmount: number;
  totalAmount: number;
  items: PurchaseOrderItem[];
}

export interface Invoice {
  id: number;
  invoiceNumber: string;
  purchaseOrderId: number;
  vendorId: number;
  amount: number;
  invoiceDate: string;
  dueDate: string | null;
  status: string;
}

export interface Contract {
  id: number;
  contractNumber: string;
  vendorId: number;
  title: string;
  terms: string | null;
  startDate: string;
  endDate: string;
  contractValue: number;
  status: string;
  documentPath: string | null;
}

export interface AnalyticsSummary {
  requisitions: number;
  purchaseOrders: number;
  invoices: number;
  vendors: number;
  totalSpend: number;
}
