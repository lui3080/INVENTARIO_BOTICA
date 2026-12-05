import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Medicamento } from '../../models/medicamento';
import { FiltrosMedicamento, MedicamentoService } from '../../services/medicamento.service';

interface MedicamentoForm {
  codigo: string;
  nombre: string;
  laboratorio: string;
  tipo: string;
  precio: number | null;
  stock: number | null;
  fechaVencimiento: string;
}

@Component({
  selector: 'app-medicamentos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './medicamentos.component.html',
  styleUrl: './medicamentos.component.css'
})
export class MedicamentosComponent implements OnInit {
  private medicamentoService = inject(MedicamentoService);

  medicamentos = signal<Medicamento[]>([]);
  cargando = signal(false);
  mensajeError = signal('');
  mensajeOk = signal('');
  modoFormulario = signal(false);
  editandoId = signal<number | null>(null);
  guardando = signal(false);
  busquedaAvanzada = signal(false);

  pagina = 0;
  tamanio = 5;
  totalPaginas = 0;
  totalElementos = 0;
  primera = true;
  ultima = false;
  orden = 'id,asc';

  filtros: FiltrosMedicamento = {
    nombre: '',
    precioMin: 0,
    precioMax: 999999,
    stockMin: 0
  };

  form: MedicamentoForm = this.formularioVacio();

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.mensajeError.set('');

    const peticion = this.busquedaAvanzada()
      ? this.medicamentoService.buscarAvanzado(this.filtros, this.pagina, this.tamanio, this.orden)
      : this.medicamentoService.listarPaginado(this.pagina, this.tamanio, this.orden);

    peticion.subscribe({
      next: (data) => {
        this.medicamentos.set(data.content);
        this.totalPaginas = data.totalPages;
        this.totalElementos = data.totalElements;
        this.primera = data.first;
        this.ultima = data.last;
        this.cargando.set(false);
      },
      error: () => {
        this.mensajeError.set(
          'No se pudo conectar con el servidor. Verifique que el backend esté encendido.'
        );
        this.medicamentos.set([]);
        this.cargando.set(false);
      }
    });
  }

  buscar(): void {
    if (this.filtros.precioMin > this.filtros.precioMax) {
      this.mensajeError.set('El precio mínimo no puede ser mayor que el precio máximo.');
      return;
    }

    this.busquedaAvanzada.set(true);
    this.pagina = 0;
    this.cargar();
  }

  limpiarFiltros(): void {
    this.filtros = {
      nombre: '',
      precioMin: 0,
      precioMax: 999999,
      stockMin: 0
    };
    this.busquedaAvanzada.set(false);
    this.pagina = 0;
    this.cargar();
  }

  cambiarTamanio(nuevoTamanio: number): void {
    this.tamanio = Number(nuevoTamanio);
    this.pagina = 0;
    this.cargar();
  }

  cambiarOrden(nuevoOrden: string): void {
    this.orden = nuevoOrden;
    this.pagina = 0;
    this.cargar();
  }

  anterior(): void {
    if (!this.primera) {
      this.pagina--;
      this.cargar();
    }
  }

  siguiente(): void {
    if (!this.ultima) {
      this.pagina++;
      this.cargar();
    }
  }

  irPagina(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginas && pagina !== this.pagina) {
      this.pagina = pagina;
      this.cargar();
    }
  }

  paginas(): number[] {
    return Array.from({ length: this.totalPaginas }, (_, indice) => indice);
  }

  abrirFormulario(): void {
    this.form = this.formularioVacio();
    this.editandoId.set(null);
    this.modoFormulario.set(true);
    this.mensajeError.set('');
    this.mensajeOk.set('');
  }

  editar(medicamento: Medicamento): void {
    this.editandoId.set(medicamento.id);
    this.form = {
      codigo: medicamento.codigo,
      nombre: medicamento.nombre,
      laboratorio: medicamento.laboratorio,
      tipo: medicamento.tipo,
      precio: medicamento.precio,
      stock: medicamento.stock,
      fechaVencimiento: medicamento.fechaVencimiento
    };
    this.modoFormulario.set(true);
    this.mensajeError.set('');
    this.mensajeOk.set('');
  }

  cancelarFormulario(): void {
    this.modoFormulario.set(false);
    this.editandoId.set(null);
    this.form = this.formularioVacio();
  }

  guardar(): void {
    const precio = this.form.precio !== null ? Number(this.form.precio) : NaN;
    const stock = this.form.stock !== null ? Number(this.form.stock) : NaN;

    const formularioValido =
      this.form.codigo.trim().length >= 4 &&
      this.form.codigo.trim().length <= 12 &&
      this.form.nombre.trim().length >= 3 &&
      this.form.laboratorio.trim().length >= 3 &&
      this.form.tipo.trim().length >= 3 &&
      Number.isFinite(precio) &&
      precio > 0 &&
      Number.isFinite(stock) &&
      stock >= 0 &&
      this.form.fechaVencimiento !== '';

    if (!formularioValido) {
      this.mensajeError.set(
        'Complete correctamente todos los campos: código de 4 a 12 caracteres, nombre y laboratorio de al menos 3 caracteres, precio mayor que 0, stock mayor o igual a 0 y fecha de vencimiento.'
      );
      return;
    }

    const payload: Partial<Medicamento> = {
      codigo: this.form.codigo.trim().toUpperCase(),
      nombre: this.form.nombre.trim(),
      laboratorio: this.form.laboratorio.trim(),
      tipo: this.form.tipo.trim(),
      precio,
      stock,
      fechaVencimiento: this.form.fechaVencimiento
    };

    const id = this.editandoId();
    this.guardando.set(true);
    this.mensajeError.set('');

    const peticion =
      id !== null
        ? this.medicamentoService.actualizar(id, payload)
        : this.medicamentoService.crear(payload);

    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.modoFormulario.set(false);
        this.editandoId.set(null);
        this.mensajeOk.set(
          id !== null
            ? 'Medicamento actualizado correctamente.'
            : 'Medicamento registrado correctamente.'
        );
        this.cargar();
      },
      error: (error) => {
        this.guardando.set(false);
        this.mensajeError.set(this.extraerMensaje(error));
      }
    });
  }

  eliminar(medicamento: Medicamento): void {
    if (!confirm(`¿Seguro que desea eliminar el medicamento "${medicamento.nombre}"?`)) {
      return;
    }

    this.medicamentoService.eliminar(medicamento.id).subscribe({
      next: () => {
        if (this.medicamentos().length === 1 && this.pagina > 0) {
          this.pagina--;
        }
        this.mensajeOk.set('Medicamento eliminado correctamente.');
        this.cargar();
      },
      error: (error) => {
        this.mensajeError.set(this.extraerMensaje(error));
      }
    });
  }

  private formularioVacio(): MedicamentoForm {
    return {
      codigo: '',
      nombre: '',
      laboratorio: '',
      tipo: 'Tableta',
      precio: null,
      stock: null,
      fechaVencimiento: ''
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
