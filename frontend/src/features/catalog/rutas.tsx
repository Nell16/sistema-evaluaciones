import { Navigate, type RouteObject } from 'react-router';

// GEN-50-FIX: mientras el catálogo real (GEN-33-FE) no esté en main, la ruta inicial lleva al
// flujo que sí consume la API (inicio de evaluación) en vez de una página pendiente sin salida.
export const rutasCatalogo: RouteObject[] = [
  { index: true, element: <Navigate to="/evaluaciones/inicio" replace /> },
];
