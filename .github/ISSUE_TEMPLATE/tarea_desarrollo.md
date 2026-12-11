---
name: Tarea de Desarrollo (Grupo 2)
about: Plantilla trazable con la SRS (T02.01) y la SDD (T02.02)
title: "[ISS-XX] Descripción breve del módulo o requerimiento"
labels: enhancement
assignees: ''
---

## 1. Trazabilidad
- **Requerimientos SRS (`T02.01`):** `RF-XX` / `RNF-XX`
- **Vistas y Decisiones SDD (`T02.02`):** Vista Lógica / Vista de Datos / `DA-XX`
- **Rama Git asignada:** `feature/...`

## 2. Descripción Técnica
Describir los componentes a implementar respetando la arquitectura por capas (`model`, `model.repository`, `service`, `controller`, `response`).

## 3. Criterios de Aceptación
- [ ] Respeta separación estricta Controlador -> Servicio -> Repositorio.
- [ ] Expone respuestas estandarizadas con `ResponseRest<T>` y `ErrorRest`.
- [ ] Documentado y probado en Swagger UI (`/swagger-ui.html`).
- [ ] Pasa compilación y pruebas `./mvnw test`.
