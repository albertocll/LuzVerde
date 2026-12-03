import { calcularProgreso } from '@/progresoPerfil';
import type { Perfil } from '@/tipos';

const vacio: Perfil = {
  titular: null,
  telefono: null,
  linkedin: null,
  web: null,
  salarioMinimo: null,
  modalidad: null,
  ubicacion: null,
  disponibilidad: null,
  carnetConducir: null,
  vehiculoPropio: null,
  habilidades: [],
  experiencias: [],
  formaciones: [],
  proyectos: [],
  idiomas: [],
};

describe('calcularProgreso', () => {
  it('un perfil vacío está al 0 % y lo primero son las habilidades', () => {
    const p = calcularProgreso(vacio);
    expect(p.porcentaje).toBe(0);
    expect(p.pendientes[0]).toContain('habilidades');
  });

  it('sin perfil cargado también da 0 %', () => {
    expect(calcularProgreso(null).porcentaje).toBe(0);
  });

  it('un perfil completo está al 100 % sin pendientes', () => {
    const completo: Perfil = {
      ...vacio,
      titular: 'Desarrollador junior',
      salarioMinimo: 20000,
      modalidad: 'HIBRIDO',
      ubicacion: 'Sevilla',
      habilidades: [
        { nombre: 'Java', nivel: 'SOLIDO' },
        { nombre: 'React', nivel: 'MEDIO' },
        { nombre: 'SQL', nivel: 'MEDIO' },
      ],
      proyectos: [{ nombre: 'App', descripcion: null, enlace: null, herramientas: null }],
      formaciones: [{ titulo: 'DAM', centro: null, inicio: null, fin: null }],
      idiomas: [{ nombre: 'Inglés', nivel: 'B1' }],
    };
    expect(calcularProgreso(completo)).toEqual({ porcentaje: 100, pendientes: [] });
  });

  it('dos habilidades no bastan', () => {
    const p = calcularProgreso({
      ...vacio,
      habilidades: [
        { nombre: 'Java', nivel: 'SOLIDO' },
        { nombre: 'SQL', nivel: 'MEDIO' },
      ],
    });
    expect(p.porcentaje).toBe(0);
  });

  it('un perfil de hostelería sin tecnologías también llega al 100 %', () => {
    const camarera: Perfil = {
      ...vacio,
      titular: 'Camarera con 3 años en sala',
      salarioMinimo: 16000,
      modalidad: 'PRESENCIAL',
      ubicacion: 'Cádiz',
      habilidades: [
        { nombre: 'Atención al cliente', nivel: 'SOLIDO' },
        { nombre: 'TPV', nivel: 'SOLIDO' },
        { nombre: 'Coctelería', nivel: 'MEDIO' },
      ],
      experiencias: [{ puesto: 'Camarera', empresa: 'Bar', inicio: '2023-06', fin: null, descripcion: null }],
      formaciones: [{ titulo: 'Manipulador de alimentos', centro: null, inicio: null, fin: null }],
      idiomas: [{ nombre: 'Inglés', nivel: 'A2' }],
    };
    expect(calcularProgreso(camarera)).toEqual({ porcentaje: 100, pendientes: [] });
  });
});
