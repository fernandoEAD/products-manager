import { AbstractControl } from '@angular/forms';

export function getFormErrorMessage(control: AbstractControl | null): string {
  if (!control || !control.errors || !control.touched) {
    return '';
  }

  if (control.hasError('required')) {
    return 'Este campo é obrigatório.';
  }

  if (control.hasError('email')) {
    return 'Por favor, insira um email válido.';
  }

  if (control.hasError('minlength')) {
    const requiredLength = control.errors['minlength'].requiredLength;
    return `A senha deve ter no mínimo ${requiredLength} caracteres.`;
  }

  if (control.hasError('pattern')) {
    const pattern = control.errors['pattern'].requiredPattern;
    return `O valor deve seguir o padrão ${pattern}.`;
  }

  if (control.hasError('min')) {
    const min = control.errors['min'].min;
    return `O valor deve ser maior ou igual a ${min}.`;
  }

  if (control.hasError('max')) {
    const max = control.errors['max'].max;
    return `O valor deve ser menor ou igual a ${max}.`;
  }

  return 'Valor inválido.';
}
