import { Medicamento } from './medicamento';

export interface MedicamentoVencido {
  id: number;
  medicamento: Medicamento;
  cantidad: number;
  fechaBaja: string;
  motivo: string;
  responsable: string;
  observacion?: string;
  costoPerdida?: number;
}

export interface BajaVencidoRequest {
  medicamentoId: number;
  cantidad: number;
  motivo: string;
  responsable: string;
  observacion?: string;
  simularError?: boolean;
}

export interface ActualizarVencidoRequest {
  motivo: string;
  responsable: string;
  observacion?: string;
}
