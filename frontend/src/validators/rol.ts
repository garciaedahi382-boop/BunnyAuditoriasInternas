import { z } from "zod";

export const rolSchema = z.object({
  nombre: z
    .string()
    .min(1, "El nombre es obligatorio")
    .max(100, "El nombre debe tener como máximo 100 caracteres"),
  tipoPermiso: z
    .string()
    .min(1, "El tipo de permiso es obligatorio")
    .max(1000, "El tipo de permiso debe tener como máximo 1000 caracteres"),
});

export type RolInput = z.infer<typeof rolSchema>;