import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Medicamento } from '../../models/medicamento';
import { BajaVencidoRequest, MedicamentoVencido } from '../../models/vencido';
import { MedicamentoService } from '../../services/medicamento.service';
import { VencidoService } from '../../services/vencido.service';

interface BajaForm {
  medicamentoId: number | null;
  cantidad: number | null;
  motivo: string;
  responsable: string;
  observacion: string;
  simularError: boolean;
}

interface EdicionBajaForm {
  motivo: string;
  responsable: string;
  observacion: string;
}

@Component({
  selector: 'app-vencidos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './vencidos.component.html',
  styleUrl: './vencidos.component.css'
})
export class VencidosComponent implements OnInit {
  private medicamentoService = inject(MedicamentoService);
  private vencidoService = inject(VencidoService);

  tab = signal<'porFecha' | 'bajas'>('porFecha');
  vencidos = signal<Medicamento[]>([]);
  bajas = signal<MedicamentoVencido[]>([]);
  medicamentos = signal<Medicamento[]>([]);
  cargando = signal(false);
  mensajeError = signal('');
  mensajeOk = signal('');
  mostrarFormulario = signal(false);
  guardando = signal(false);
  editandoId = signal<number | null>(null);

  paginaVencidos = 0;
  tamanioVencidos = 5;
  totalPaginasVencidos = 0;
  totalElementosVencidos = 0;
  primeraVencidos = true;
  ultimaVencidos = false;
  nombreVencidos = '';

  paginaBajas = 0;
  tamanioBajas = 5;
  totalPaginasBajas = 0;
  totalElementosBajas = 0;
  primeraBajas = true;
  ultimaBajas = false;
  nombreBajas = '';

  form: BajaForm = this.formularioVacio();
  formEdicion: EdicionBajaForm = {
    motivo: '',
    responsable: '',
    observacion: ''
  };

  ngOnInit(): void {
    this.cargarMedicamentos();
    this.cargarVencidos();
    this.cargarBajas();
  }

  cambiarTab(nueva: 'porFecha' | 'bajas'): void {
    this.tab.set(nueva);
    this.mensajeError.set('');
    this.mensajeOk.set('');

    if (nueva === 'porFecha') {
      this.cargarVencidos();
    } else {
      this.cargarBajas();
    }
  }

  cargarMedicamentos(): void {
    this.medicamentoService.listarTodos().subscribe({
      next: (data) => {
        this.medicamentos.set(data);
      },
      error: () => {
        this.mensajeError.set(
          'No se pudo cargar el catálogo de medicamentos. Verifique que el backend esté encendido.'
        );
      }
    });
  }

  cargarVencidos(): void {
    this.cargando.set(true);
    this.mensajeError.set('');

    this.medicamentoService
      .listarVencidos(
        this.paginaVencidos,
        this.tamanioVencidos,
        'fechaVencimiento,asc',
        this.nombreVencidos
      )
      .subscribe({
        next: (data) => {
          this.vencidos.set(data.content);
          this.totalPaginasVencidos = data.totalPages;
          this.totalElementosVencidos = data.totalElements;
          this.primeraVencidos = data.first;
          this.ultimaVencidos = data.last;
          this.cargando.set(false);
        },
        error: () => {
          this.mensajeError.set(
            'No se pudo conectar con el servidor. Verifique que el backend esté encendido.'
          );
          this.vencidos.set([]);
          this.cargando.set(false);
        }
      });
  }

  cargarBajas(): void {
    this.cargando.set(true);
    this.mensajeError.set('');

    const peticion = this.nombreBajas.trim()
      ? this.vencidoService.buscarPorNombre(
          this.nombreBajas,
          this.paginaBajas,
          this.tamanioBajas
        )
      : this.vencidoService.listarPaginado(this.paginaBajas, this.tamanioBajas);

    peticion.subscribe({
      next: (data) => {
        this.bajas.set(data.content);
        this.totalPaginasBajas = data.totalPages;
        this.totalElementosBajas = data.totalElements;
        this.primeraBajas = data.first;
        this.ultimaBajas = data.last;
        this.cargando.set(false);
      },
      error: () => {
        this.mensajeError.set(
          'No se pudieron cargar las bajas registradas. Verifique que el backend esté encendido.'
        );
        this.bajas.set([]);
        this.cargando.set(false);
      }
    });
  }

  buscarVencidos(): void {
    this.paginaVencidos = 0;
    this.cargarVencidos();
  }

  buscarBajas(): void {
    this.paginaBajas = 0;
    this.cargarBajas();
  }

  cambiarTamanioVencidos(nuevoTamanio: number): void {
    this.tamanioVencidos = Number(nuevoTamanio);
    this.paginaVencidos = 0;
    this.cargarVencidos();
  }

  cambiarTamanioBajas(nuevoTamanio: number): void {
    this.tamanioBajas = Number(nuevoTamanio);
    this.paginaBajas = 0;
    this.cargarBajas();
  }

  anteriorVencidos(): void {
    if (!this.primeraVencidos) {
      this.paginaVencidos--;
      this.cargarVencidos();
    }
  }

  siguienteVencidos(): void {
    if (!this.ultimaVencidos) {
      this.paginaVencidos++;
      this.cargarVencidos();
    }
  }

  irPaginaVencidos(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginasVencidos && pagina !== this.paginaVencidos) {
      this.paginaVencidos = pagina;
      this.cargarVencidos();
    }
  }

  paginasVencidos(): number[] {
    return Array.from({ length: this.totalPaginasVencidos }, (_, indice) => indice);
  }

  anteriorBajas(): void {
    if (!this.primeraBajas) {
      this.paginaBajas--;
      this.cargarBajas();
    }
  }

  siguienteBajas(): void {
    if (!this.ultimaBajas) {
      this.paginaBajas++;
      this.cargarBajas();
    }
  }

  irPaginaBajas(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginasBajas && pagina !== this.paginaBajas) {
      this.paginaBajas = pagina;
      this.cargarBajas();
    }
  }

  paginasBajas(): number[] {
    return Array.from({ length: this.totalPaginasBajas }, (_, indice) => indice);
  }

  abrirFormulario(medicamento?: Medicamento): void {
    this.form = {
      medicamentoId: medicamento ? medicamento.id : null,
      cantidad: 1,
      motivo: 'Producto vencido en estante',
      responsable: '',
      observacion: '',
      simularError: false
    };
    this.mostrarFormulario.set(true);
    this.editandoId.set(null);
    this.mensajeError.set('');
    this.mensajeOk.set('');
  }

  cancelarFormulario(): void {
    this.mostrarFormulario.set(false);
    this.form = this.formularioVacio();
  }

  registrar(): void {
    const medicamentoId = this.form.medicamentoId;
    const cantidad = this.form.cantidad;
    const motivo = this.form.motivo.trim();
    const responsable = this.form.responsable.trim();

    if (
      medicamentoId === null ||
      cantidad === null ||
      cantidad <= 0 ||
      motivo.length < 3 ||
      responsable.length < 3
    ) {
      this.mensajeError.set(
        'Seleccione un medicamento e ingrese una cantidad mayor que 0, un motivo y un responsable de al menos 3 caracteres.'
      );
      return;
    }

    const request: BajaVencidoRequest = {
      medicamentoId,
      cantidad,
      motivo,
      responsable,
      observacion: this.form.observacion.trim(),
      simularError: this.form.simularError
    };

    this.guardando.set(true);
    this.mensajeError.set('');

    this.vencidoService.registrarBaja(request).subscribe({
      next: (vencido) => {
        this.guardando.set(false);
        this.mostrarFormulario.set(false);
        this.form = this.formularioVacio();
        this.mensajeOk.set(
          `Baja registrada: ${vencido.cantidad} unidades de "${vencido.medicamento.nombre}".`
        );
        this.cargarVencidos();
        this.cargarBajas();
        this.cargarMedicamentos();
      },
      error: (error) => {
        this.guardando.set(false);
        this.mensajeError.set(this.extraerMensaje(error));
      }
    });
  }

  editar(vencido: MedicamentoVencido): void {
    this.editandoId.set(vencido.id);
    this.formEdicion = {
      motivo: vencido.motivo,
      responsable: vencido.responsable,
      observacion: vencido.observacion ?? ''
    };
    this.mostrarFormulario.set(false);
    this.mensajeError.set('');
    this.mensajeOk.set('');
  }

  cancelarEdicion(): void {
    this.editandoId.set(null);
    this.formEdicion = { motivo: '', responsable: '', observacion: '' };
  }

  guardarEdicion(): void {
    const motivo = this.formEdicion.motivo.trim();
    const responsable = this.formEdicion.responsable.trim();

    if (motivo.length < 3 || responsable.length < 3) {
      this.mensajeError.set('El motivo y el responsable deben tener al menos 3 caracteres.');
      return;
    }

    const id = this.editandoId();
    if (id === null) {
      return;
    }

    this.guardando.set(true);
    this.mensajeError.set('');

    this.vencidoService
      .actualizar(id, {
        motivo,
        responsable,
        observacion: this.formEdicion.observacion.trim()
      })
      .subscribe({
        next: () => {
          this.guardando.set(false);
          this.editandoId.set(null);
          this.mensajeOk.set('Baja actualizada correctamente.');
          this.cargarBajas();
        },
        error: (error) => {
          this.guardando.set(false);
          this.mensajeError.set(this.extraerMensaje(error));
        }
      });
  }

  anular(vencido: MedicamentoVencido): void {
    if (
      !confirm(
        `¿Anular la baja de "${vencido.medicamento.nombre}"? Las ${vencido.cantidad} unidades volverán al stock.`
      )
    ) {
      return;
    }

    this.vencidoService.anular(vencido.id).subscribe({
      next: () => {
        if (this.bajas().length === 1 && this.paginaBajas > 0) {
          this.paginaBajas--;
        }
        this.mensajeOk.set('Baja anulada correctamente. El stock fue restaurado.');
        this.cargarBajas();
        this.cargarVencidos();
        this.cargarMedicamentos();
      },
      error: (error) => {
        this.mensajeError.set(this.extraerMensaje(error));
      }
    });
  }

  private formularioVacio(): BajaForm {
    return {
      medicamentoId: null,
      cantidad: 1,
      motivo: 'Producto vencido en estante',
      responsable: '',
      observacion: '',
      simularError: false
    };
  }

  private extraerMensaje(error: any): string {
    const errores = error?.error?.errores;

    if (errores) {
      return Object.keys(errores)
        .map((campo) => `${campo}: ${errores[campo]}`)
        .join(' | ');
    }

    return (
      error?.error?.mensaje ??
      'No se pudo completar la operación. Verifique la conexión con el backend.'
    );
  }
}
