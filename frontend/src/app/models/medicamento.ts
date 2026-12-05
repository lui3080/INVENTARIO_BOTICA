export interface Medicamento {
  id: number;
  codigo: string;
  nombre: string;
  laboratorio: string;
  tipo: string;
  precio: number;
  stock: number;
  fechaVencimiento: string;
  estadoStock?: string;
  estadoVencimiento?: string;
  diasParaVencer?: number;
}
