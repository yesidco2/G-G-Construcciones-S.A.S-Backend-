-- Tarifas orientativas de mercado para que la estimacion y el PDF tengan valores.
-- No son una oferta comercial definitiva: cada registro conserva fuente, fecha,
-- ubicacion, alcance y una vigencia corta para obligar a su revision periodica.
UPDATE apoyo.cotizador_servicios SET unidad = 'm2' WHERE id IN (
    'diseno-estructural', 'ejecucion-obras', 'remodelaciones-refuerzos',
    'presupuestos-cantidades'
);
UPDATE apoyo.cotizador_servicios SET unidad = 'mes' WHERE id = 'interventoria';
UPDATE apoyo.cotizador_servicios SET unidad = 'estudio' WHERE id = 'estudios-suelos';
UPDATE apoyo.cotizador_servicios SET unidad = 'proyecto' WHERE id IN (
    'implementacion-sg-sst', 'planes-emergencia'
);
UPDATE apoyo.cotizador_servicios SET unidad = 'jornada' WHERE id IN (
    'auditorias-riesgo', 'seguridad-alturas'
);
UPDATE apoyo.cotizador_servicios SET unidad = 'persona' WHERE id = 'capacitacion-tecnica';
UPDATE apoyo.cotizador_servicios SET unidad = 'caso' WHERE id = 'investigacion-accidentes';

INSERT INTO apoyo.cotizador_tarifas
    (servicio_id, unidad, tipo, precio_unitario, fuente, fecha_fuente, ubicacion,
     alcance, vigente_desde, vigente_hasta, activa)
VALUES
    ('diseno-estructural', 'm2', 'REFERENCIA', 35000,
     'Comando Construcciones, Tarifas de diseno estructural en Colombia 2026: https://www.comandoconstrucciones.com/diseno-arquitectonico-vs-estructural/',
     DATE '2026-11-01', '*',
     'Valor medio del rango publicado de 20.000 a 50.000 COP/m2. Incluye calculo y planos; no incluye estudio de suelos ni tramites.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('ejecucion-obras', 'm2', 'REFERENCIA', 2900000,
     'Cementos Argos citado por Tropicana, costos de construccion por m2 en Colombia: https://www.tropicanafm.com/2025/cuales-son-los-costos-por-m2-de-construccion-en-colombia-2025-calculos-para-casa-de-100m2-454540.html',
     DATE '2025-01-01', '*',
     'Punto medio orientativo del rango 1,8 a 4,0 millones COP/m2. El valor final depende de ciudad, estructura, acabados, licencias y condiciones del terreno.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('interventoria', 'mes', 'REFERENCIA', 4500000,
     'ACIEM, Manual de Referencia de Tarifas para Servicios Profesionales de Ingenieria en Colombia: https://community.secop.gov.co/Public/Archive/RetrieveFile/Index?DocumentId=897616467',
     DATE '2026-11-01', '*',
     'Bolsa mensual preliminar para supervision tecnica y administrativa. Debe ajustarse al costo, plazo, dedicacion y complejidad de la obra.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('estudios-suelos', 'estudio', 'REFERENCIA', 6000000,
     'DYC Ingenieros, precios 2026 de estudios de suelos en Colombia: https://dycingenieros.com/blog/cuanto-cuesta-estudio-de-suelos-colombia-2026',
     DATE '2026-09-30', '*',
     'Referencia para vivienda de uno o dos pisos, dentro del rango publicado de 4 a 8 millones COP. Sondeos, profundidad y laboratorio se confirman en visita.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('remodelaciones-refuerzos', 'm2', 'REFERENCIA', 1000000,
     'Ingenieria WV, costos de remodelacion integral por m2 en Colombia 2026: https://ingenieriawv.com/blog/cuanto-cuesta-remodelar-un-apartamento-en-bogota/',
     DATE '2026-11-01', '*',
     'Estimacion media por m2 para adecuacion integral. Refuerzos estructurales, acabados premium y redes especiales se cotizan despues del diagnostico.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('presupuestos-cantidades', 'm2', 'REFERENCIA', 12000,
     'ACIEM, Manual de Referencia de Tarifas para Servicios Profesionales de Ingenieria en Colombia: https://community.secop.gov.co/Public/Archive/RetrieveFile/Index?DocumentId=897616467',
     DATE '2026-11-01', '*',
     'Elaboracion preliminar de cantidades y presupuesto para alcance convencional. No incluye levantamientos, disenos ni actualizaciones por cambios de alcance.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('implementacion-sg-sst', 'proyecto', 'REFERENCIA', 2500000,
     'Yesica Marin SST, paquete de documentacion e implementacion: https://yesicamarinsst.com/precios',
     DATE '2026-11-01', '*',
     'Precio publicado desde 2.500.000 COP. Referencia para empresa pequena; numero de trabajadores, sedes, riesgo y estandares pueden modificar el valor.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('auditorias-riesgo', 'jornada', 'REFERENCIA', 800000,
     'Cumple, guia de precios SG-SST en Colombia 2026: https://cumple.com.co/guias/cuanto-cuesta-implementar-el-sg-sst',
     DATE '2026-11-11', '*',
     'Jornada orientativa de revision documental, inspeccion y hallazgos. Desplazamientos, mediciones especializadas y sedes adicionales no incluidos.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('seguridad-alturas', 'jornada', 'REFERENCIA', 900000,
     'SECOP, analisis economico de cursos, equipos y servicios de trabajo seguro en alturas: https://community.secop.gov.co/Public/Archive/RetrieveFile/Index?DocumentId=892399626',
     DATE '2026-11-01', '*',
     'Jornada de diagnostico del programa, inspeccion visual y recomendaciones. Certificacion de equipos, puntos de anclaje y ensayos se cotizan aparte.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('capacitacion-tecnica', 'persona', 'REFERENCIA', 121100,
     'Comfenalco Tolima, tarifas particulares 2026 para trabajador autorizado en alturas: https://www.comfenalco.com.co/cetsa/',
     DATE '2026-01-01', '*',
     'Referencia por persona para trabajador autorizado. El tema, duracion, nivel, afiliacion, evaluacion medica y desplazamiento cambian el precio.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('planes-emergencia', 'proyecto', 'REFERENCIA', 1200000,
     'Yesica Marin SST, documentacion SST con plan de emergencias: https://yesicamarinsst.com/precios',
     DATE '2026-11-01', '*',
     'Base documental para una sede. Analisis avanzado, planos, senalizacion, simulacro y sedes adicionales se definen con el cliente.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE),
    ('investigacion-accidentes', 'caso', 'REFERENCIA', 750000,
     'SSTalent, tarifas 2026 de servicios profesionales SST en Colombia: https://sstalent.co/blog/cuanto-cuesta-profesional-sst-colombia',
     DATE '2026-02-01', '*',
     'Investigacion de un evento, analisis causal e informe. Peritajes, desplazamientos extensos, pruebas tecnicas y representacion juridica no incluidos.',
     DATE '2026-12-01', DATE '2027-03-31', TRUE);

INSERT INTO apoyo.cotizador_condiciones
    (ubicacion, vigente_desde, vigente_hasta, dias_vigencia, condiciones, alcance,
     desplazamiento, descuento_porcentaje, impuesto_porcentaje, activa)
VALUES
    ('*', DATE '2026-12-01', DATE '2027-03-31', 15,
     'Estimacion informativa sujeta a visita, validacion del alcance y aprobacion comercial de G&G. Los precios de referencia no constituyen una oferta irrevocable.',
     'Incluye unicamente los servicios y cantidades relacionados. Licencias, tasas, ensayos, materiales o desplazamientos no descritos se cotizan por separado.',
     NULL, NULL, 19, TRUE);
