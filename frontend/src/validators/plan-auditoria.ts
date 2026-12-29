import { z } from "zod";

export const planAuditoriaSchema = z.object({
  programaId: z
    .number()
    .int("El ID del programa debe ser un número entero")
    .positive("El ID del programa es obligatorio"),
  titulo: z
    .string()
    .min(1, "El título es obligatorio")
    .max(100, "El título no debe exceder los 100 caracteres"),
  fechaInicio: z
    .string()
    .refine((val) => !isNaN(new Date(val).getTime()), "La fecha de inicio es obligatoria y debe ser una fecha válida")
    .transform((val) => new Date(val)),
  fechaFin: z
    .string()
    .refine((val) => !isNaN(new Date(val).getTime()), "La fecha de fin es obligatoria y debe ser una fecha válida")
    .transform((val) => new Date(val))
    .refine(
      (val, ctx) => {
        const inicio = ctx.parent.fechaInicio;
        return val >= inicio;
      },
      "La fecha de fin debe ser posterior o igual a la fecha de inicio"
    ),
  alcance: z
    .string()
    .max(2000, "El alcance no debe exceder los 2000 caracteres")
    .optional()
    .default(""),
  criterios: z
    .string()
    .max(2000, "Los criterios no deben exceder los 2000 caracteres")
    .optional()
    .default(""),
  auditadoId: z
    .number()
    .int("El ID del auditado debe ser un número entero")
    .positive("El ID del auditado es obligatorio"),
  estado: z
    .string()
    .refine(
      (val) => ["PLANIFICADO", "EN_CURSO", "COMPLETADO", "CANCELADO"].includes(val),
      "El estado debe ser uno de: PLANIFICADO, EN_CURSO, COMPLETADO, CANCELADO"
    ),
  auditoresIds: z
    .array(z.number().int())
    .optional()
    .default([]),
});

export type PlanAuditoriaInput = z.infer<typeof planAuditoriaSchema>;

export const planAuditoriaPartialSchema = planAuditoriaSchema.partial();

export type PlanAuditoriaPartialInput = z.infer<typeof planAuditoriaPartialSchema>;