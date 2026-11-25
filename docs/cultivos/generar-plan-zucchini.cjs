const path = require('node:path');
const assert = require('node:assert/strict');
const ExcelJS = require(path.join(process.env.TEMP, 'cultivos-excel-tools/node_modules/exceljs'));
const wb = new ExcelJS.Workbook();
wb.creator = 'Planificacion de cultivos';
wb.calcProperties.fullCalcOnLoad = true;
const output = path.join(__dirname, 'Planificacion_zucchini_Santa_Lucia.xlsx');
const epoch = Date.UTC(1899, 11, 30);
const serial = date => Math.round((date.getTime() - epoch) / 86400000);
const dateOf = value => new Date(epoch + value * 86400000);
const month = (value, offset) => {
  const date = dateOf(value);
  const last = new Date(Date.UTC(date.getUTCFullYear(), date.getUTCMonth() + offset + 1, 0));
  return serial(new Date(Date.UTC(last.getUTCFullYear(), last.getUTCMonth(), Math.min(date.getUTCDate(), last.getUTCDate()))));
};
const p = { start: serial(new Date(Date.UTC(2027, 0, 1))), plants: 20, interval: 1, first: 55, weeks: 13, low: 6, base: 7.25, high: 8.5, area: 0, spacing: 0.8, rows: 1.3, flower: 36, nutrition: 18, prep: 15, transplant: 27 };
const duration = p.weeks * 7;
const finish = month(p.start, 12);
const lots = Array.from({ length: 14 }, (_, index) => {
  const sow = month(p.start - p.first, index);
  return { sow, first: sow + p.first, last: sow + p.first + duration - 1 };
});
const days = Array.from({ length: finish - p.start }, (_, index) => {
  const date = p.start + index;
  return { date, active: lots.filter(lot => lot.sow <= date && lot.last >= date).length, producing: lots.filter(lot => lot.first <= date && lot.last >= date).length };
});
function sheet(name, headers, widths) {
  const ws = wb.addWorksheet(name, { views: [{ state: 'frozen', ySplit: 1 }], pageSetup: { paperSize: 9, orientation: 'landscape', fitToPage: true, fitToWidth: 1, fitToHeight: 0 } });
  ws.addRow(headers);
  widths.forEach((width, index) => ws.getColumn(index + 1).width = width);
  return ws;
}
function formula(ws, row, column, expression, result, format) {
  const cell = ws.getCell(row, column);
  cell.value = { formula: expression, result };
  if (format) cell.numFmt = format;
}
function input(cell) {
  cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFF2CC' } };
  cell.font = { name: 'Calibri', size: 11, color: { argb: '005E9E' } };
}
function number(cell, min, max, integer = false) {
  cell.dataValidation = { type: integer ? 'whole' : 'decimal', operator: 'between', formulae: [min, max], allowBlank: false, showErrorMessage: true, error: `Ingrese un numero entre ${min} y ${max}.` };
}
const guide = sheet('Guia', ['Tema', 'Detalle'], [32, 115]);
[
  ['Lugar y objetivo', 'Zucchini a campo abierto en vereda Santa Lucia, Fusagasuga, Sumapaz. Datos aportados: 17-24 C, 1500-1800 m s. n. m. Plan de 12 meses con siembras escalonadas, no garantia de cosecha.'],
  ['Primer paso', 'Cambie las celdas amarillas de Parametros. Enero-diciembre de 2027 y 20 plantas/lote son ejemplos, no datos confirmados. Fecha inicial = primer mes que desea cosechar, no fecha de siembra.'],
  ['Anticipacion', 'La primera siembra se programa 55 dias antes de la fecha inicial. Si empieza desde cero necesita esperar la primera cosecha; el Excel no supone plantas ya sembradas.'],
  ['Tiempos locales aportados', 'Primera cosecha 50-55 dias; produccion 12-15 semanas. Se usan 55 dias y 13 semanas como escenario central editable. Ciclo completo = dias a primera cosecha + semanas productivas x 7 (146 dias con el ejemplo). No mantener el ciclo anterior de 90-120 dias junto con 12-15 semanas de cosecha.'],
  ['Rendimiento local aportado', 'Escenarios comerciales por planta/ciclo: bajo 6.0 kg, central 7.25 kg (promedio aritmetico elegido para planificar), alto 8.5 kg. Son expectativas del usuario sin verificacion externa; variedad, manejo, sanidad y clima pueden reducirlas.'],
  ['Frutos por semana', 'Referencia aportada: 3-4 frutos/planta/semana durante 12-15 semanas. No se convierten frutos a kilos sin un peso medido. Los kilos comerciales por planta son una entrada separada.'],
  ['Distribucion de cosecha', 'Los escenarios reparten los kg/ciclo uniformemente entre los dias de la ventana productiva. Es una simplificacion: no modela picos, primeras cosechas menores ni interrupciones. Un lote que cruza meses reparte su cosecha entre esos meses.'],
  ['Escalonamiento', '14 lotes, normalmente uno por mes. Revise dias sin cosecha en Cosecha mensual. Continuidad prevista significa ventanas solapadas, no garantia diaria ni garantia de cantidad.'],
  ['Espacio', 'Area teorica = plantas x distancia entre plantas x distancia entre surcos. Se suma desde siembra hasta retiro, conservador para semillero. No incluye caminos, bordes ni infraestructura. Area disponible 0 = sin informar. No dimensiona macetas.'],
  ['Trabajo y seguimiento', 'Filtre fechas no vacias en Plan trabajo y ordene por fecha. Complete Estado, Responsable y Observaciones/fecha real. Las fechas se recalculan al editar parametros: revise labores realizadas antes de replanificar.'],
  ['Registro real', 'Complete Registro cosechas: fecha, lote, kg comerciales, kg descartados y responsable. Los totales mensuales reales se suman aparte de la proyeccion. Hay 300 registros; no ingrese cosechas fuera de los lotes existentes.'],
  ['Limites', 'Plan fijo de 12 meses, 14 lotes y 366 filas diarias. Agenda: 30 revisiones semanales, 20 nutricionales y 80 revisiones de cosecha cada 2 dias por lote. Eventos fuera del ciclo quedan sin fecha. Al exceder estos limites se requiere ampliar el archivo.'],
  ['Sol, suelo y preparacion', 'Referencia del texto: 6-8 h de sol, suelo suelto y drenante, pH aprox. 6.0-6.8. Preparar 25-30 cm, camas de 20-30 cm donde se necesite drenaje y compost maduro 15 dias antes. 3-5 kg/m2 es referencia, no receta sin analisis.'],
  ['Siembra y germinacion', 'Directa: 2-3 semillas/sitio a 2-3 cm, germinacion orientativa 7-12 dias; ralear con hojas verdaderas dejando la mas vigorosa. Distancias de referencia: plantas 0.70-1.00 m, surcos 1.20-1.50 m.'],
  ['Trasplante: discrepancia', 'La guia dice 18-22 dias y tambien 20 dias despues de germinar. Se propone 27 dias desde siembra como ejemplo (7 + 20), confirmar con 2-4 hojas verdaderas y cepellon intacto. En Directa no se agenda trasplante.'],
  ['Riego diario', 'Revisar humedad y lluvia, regar en la base sin encharcar. Referencias aportadas: 1-1.5 L/planta/dia establecimiento, 2-2.5 crecimiento y 3-4.5 floracion/cosecha; ajustar a suelo, clima y medicion, no aplicar automaticamente.'],
  ['Nutricion', 'Revision cada 18 dias desde floracion (referencia 15-20). Referencias por ciclo: N 140-180, P2O5 80-100, K2O 220-280, CaO 60 y MgO 40 kg/ha. No son dosis de producto: validar analisis de suelo/agua y asistencia tecnica.'],
  ['Polinizacion', 'Revisar cuaje desde floracion; valorar polinizacion manual 7:00-10:00 si faltan polinizadores. Aborto/amarilleo puede tener otras causas. No se programan reguladores de cuaje.'],
  ['Humedad y sanidad local', 'La humedad y lluvia indicadas requieren vigilancia de hongos, drenaje y aireacion, no fumigacion por calendario. Inspeccionar semanalmente oidio, mildiu, cuello/raices, pulgones, mosca blanca, trips y barrenador.'],
  ['Productos', 'Diagnosticar primero. Solo productos autorizados localmente, siguiendo etiqueta, proteccion personal, periodo de carencia/reingreso y cuidado de polinizadores. No se proponen mezclas, dosis ni aplicaciones automaticas.'],
  ['Poda', 'Evaluar hojas basales viejas, amarillas o enfermas; retirar cuando proceda. No retirar hojas jovenes sobre frutos. Registrar herramientas limpias y manejo sanitario.'],
  ['Cosecha y poscosecha', 'Revisar cada 48 h, diariamente si hace falta. El texto cita 15-20 y 16-22 cm: usar 15-20 como referencia conservadora y ajustar al mercado. Tijera limpia, 1-2 cm de pedunculo, no halar. Almacenar orientativamente 7-10 C, HR 90-95%, 10-14 dias; evitar menos de 5 C.'],
  ['Fuente y verificacion', 'Basado en los dos textos proporcionados por el usuario. Referencias originales no disponibles; datos locales no verificados externamente. Confirmar variedad, rendimientos y tiempos con registros de campo. Archivo sin macros; formulas con recalculo automatico en Excel 2016+.']
].forEach(row => guide.addRow(row));
const params = sheet('Parametros', ['Parametro', 'Valor editable', 'Unidad / criterio'], [40, 27, 95]);
[
  ['Primer mes deseado de cosecha', dateOf(p.start), 'Primer dia del mes. Ejemplo editable: 01/01/2027.'],
  ['Plantas por lote', p.plants, 'Ejemplo; ajustar al espacio y objetivo real.'],
  ['Intervalo entre lotes', p.interval, 'Meses enteros; 1 busca cosecha mensual continua.'],
  ['Dias a primera cosecha', p.first, '50-55 segun dato local; fecha estimada, no exacta garantizada.'],
  ['Semanas de produccion por lote', p.weeks, '12-15 segun dato local, ajustar con registro real.'],
  ['Kg/planta/ciclo - bajo', p.low, 'Rendimiento comercial esperado aportado por usuario.'],
  ['Kg/planta/ciclo - central', p.base, '7.25 = promedio de 6.0 y 8.5; supuesto editable.'],
  ['Kg/planta/ciclo - alto', p.high, 'Rendimiento comercial esperado aportado por usuario.'],
  ['Area disponible', p.area, 'm2 utiles; 0 = sin informar.'],
  ['Distancia entre plantas', p.spacing, 'm; referencia 0.70-1.00.'],
  ['Distancia entre surcos', p.rows, 'm; referencia 1.20-1.50.'],
  ['Metodo', 'Directa', 'Directa o Semillero.'],
  ['Dias al trasplante', p.transplant, 'Desde siembra; solo Semillero, confirmar hojas verdaderas.'],
  ['Dias a floracion', p.flower, 'Desde siembra; supuesto del texto inicial.'],
  ['Revision nutricional cada', p.nutrition, 'Dias desde floracion; revision, no aplicacion obligatoria.'],
  ['Preparacion anticipada', p.prep, 'Dias antes de siembra.'],
  ['Frutos/planta/semana - bajo', 3, 'Referencia local; no equivale a kg.'],
  ['Frutos/planta/semana - alto', 4, 'Referencia local; no equivale a kg.']
].forEach(row => params.addRow(row));
for (let row = 2; row <= 19; row++) input(params.getCell(row, 2));
params.getCell('B2').numFmt = 'dd/mm/yyyy';
params.getCell('B2').dataValidation = { type: 'custom', formulae: ['AND(ISNUMBER(B2),DAY(B2)=1,B2>=DATE(2020,1,1),B2<=DATE(2090,12,1))'], showErrorMessage: true, error: 'Ingrese el primer dia de un mes entre 2020 y 2090.' };
for (const row of [3, 4, 5, 6, 14, 15, 16, 17, 18, 19]) number(params.getCell(row, 2), 1, row === 3 ? 100000 : 200, true);
for (const row of [7, 8, 9, 10]) number(params.getCell(row, 2), 0, 100000);
for (const row of [11, 12]) number(params.getCell(row, 2), 0.1, 10);
params.getCell('B13').dataValidation = { type: 'list', formulae: ['"Directa,Semillero"'], showErrorMessage: true, error: 'Seleccione Directa o Semillero.' };
params.addRow(['Duracion total del lote', null, 'Dias = espera a cosecha + semanas productivas x 7.']);
formula(params, 20, 2, 'B5+B6*7', p.first + duration, '0');
params.addRow(['Comprobacion de parametros', null, 'Corregir antes de usar las proyecciones.']);
formula(params, 21, 2, 'IF(AND(B7<=B8,B8<=B9,B15<B5,OR(B13="Directa",B14<B5),B18<=B19,B20<=210,B6*7<=160),"OK","REVISAR")', 'OK');
params.addRow(['Area maxima simultanea', null, 'm2 teoricos durante los 12 meses, sin caminos ni preparacion previa.']);
const peak = Math.max(...days.map(day => day.active)) * p.plants * p.spacing * p.rows;
formula(params, 22, 2, "MAX('Calendario diario'!E2:E367)", peak, '0.00');
params.addRow(['Capacidad del terreno', null, 'Si excede, reducir plantas/lote o ampliar terreno.']);
formula(params, 23, 2, 'IF(B10=0,"SIN INFORMAR",IF(B22>B10,"EXCEDE AREA","OK"))', 'SIN INFORMAR');

const lotSheet = sheet('Lotes', ['Lote', 'Preparacion', 'Siembra', 'Germina desde', 'Germina hasta', 'Trasplante', 'Floracion', 'Primera cosecha', 'Ultima cosecha', 'Retiro', 'Plantas', 'Area m2', 'Kg ciclo bajo', 'Kg ciclo central', 'Kg ciclo alto'], [14, 16, 16, 16, 16, 16, 16, 18, 18, 16, 12, 14, 18, 19, 18]);
lots.forEach((lot, index) => {
  const row = index + 2;
  lotSheet.getCell(row, 1).value = `ZUC-${String(index + 1).padStart(2, '0')}`;
  formula(lotSheet, row, 3, `EDATE(Parametros!$B$2-Parametros!$B$5,${index}*Parametros!$B$4)`, lot.sow, 'dd/mm/yyyy');
  [[2, '-Parametros!$B$17', lot.sow - p.prep], [4, '+7', lot.sow + 7], [5, '+12', lot.sow + 12], [7, '+Parametros!$B$15', lot.sow + p.flower], [8, '+Parametros!$B$5', lot.first], [9, '+Parametros!$B$20-1', lot.last], [10, '+Parametros!$B$20', lot.last + 1]].forEach(([column, suffix, result]) => formula(lotSheet, row, column, `C${row}${suffix}`, result, 'dd/mm/yyyy'));
  formula(lotSheet, row, 6, `IF(Parametros!$B$13="Semillero",C${row}+Parametros!$B$14,"")`, '', 'dd/mm/yyyy');
  formula(lotSheet, row, 11, 'Parametros!$B$3', p.plants, '0');
  formula(lotSheet, row, 12, `K${row}*Parametros!$B$11*Parametros!$B$12`, p.plants * p.spacing * p.rows, '0.00');
  [[13, 7, p.low], [14, 8, p.base], [15, 9, p.high]].forEach(([column, source, yieldValue]) => formula(lotSheet, row, column, `K${row}*Parametros!$B$${source}`, p.plants * yieldValue, '0.00'));
});
wb.definedNames.add('Lotes!$A$2:$A$15', 'ListaLotes');
const calendar = sheet('Calendario diario', ['Fecha', 'Lotes activos', 'Lotes en cosecha', 'Plantas en cosecha', 'Area ocupada m2', 'Kg estimados bajo', 'Kg estimados central', 'Kg estimados alto', 'Revision diaria'], [17, 18, 21, 23, 23, 23, 25, 23, 96]);
for (let index = 0; index < 366; index++) {
  const row = index + 2;
  const day = days[index];
  const growing = `(Lotes!$C$2:$C$15<=A${row})*(Lotes!$I$2:$I$15>=A${row})`;
  const producing = `(Lotes!$H$2:$H$15<=A${row})*(Lotes!$I$2:$I$15>=A${row})`;
  formula(calendar, row, 1, `IF(Parametros!$B$2+${index}<EDATE(Parametros!$B$2,12),Parametros!$B$2+${index},"")`, day?.date ?? '', 'dd/mm/yyyy');
  formula(calendar, row, 2, `IF(A${row}="","",SUMPRODUCT(${growing}))`, day?.active ?? '');
  formula(calendar, row, 3, `IF(A${row}="","",SUMPRODUCT(${producing}))`, day?.producing ?? '');
  formula(calendar, row, 4, `IF(A${row}="","",C${row}*Parametros!$B$3)`, day ? day.producing * p.plants : '');
  formula(calendar, row, 5, `IF(A${row}="","",SUMPRODUCT(${growing}*Lotes!$L$2:$L$15))`, day ? day.active * p.plants * p.spacing * p.rows : '', '0.00');
  [[6, 7, p.low], [7, 8, p.base], [8, 9, p.high]].forEach(([column, source, yieldValue]) => formula(calendar, row, column, `IF(OR(A${row}="",Parametros!$B$21<>"OK"),"",D${row}*Parametros!$B$${source}/(Parametros!$B$6*7))`, day ? day.producing * p.plants * yieldValue / duration : '', '0.00'));
  formula(calendar, row, 9, `IF(A${row}="","",IF(B${row}=0,"Sin lote activo","Revisar humedad/lluvia, riego, sanidad y cuaje; comprobar madurez de frutos si hay cosecha"))`, day ? 'Revisar humedad/lluvia, riego, sanidad y cuaje; comprobar madurez de frutos si hay cosecha' : '');
}
const monthly = sheet('Cosecha mensual', ['Mes', 'Fin mes', 'Lotes con cosecha', 'Dias con cosecha', 'Dias sin cosecha', 'Continuidad prevista', 'Kg estimados bajo', 'Kg estimados central', 'Kg estimados alto', 'Kg comerciales reales', 'Kg descartados reales', 'Labores programadas'], [21, 17, 22, 22, 22, 30, 23, 25, 23, 25, 25, 25]);
for (let index = 0; index < 12; index++) {
  const row = index + 2;
  const first = month(p.start, index);
  const last = month(p.start, index + 1) - 1;
  const slice = days.filter(day => day.date >= first && day.date <= last);
  const covered = slice.filter(day => day.producing > 0).length;
  formula(monthly, row, 1, `EDATE(Parametros!$B$2,${index})`, first, 'mmmm yyyy');
  formula(monthly, row, 2, `EDATE(A${row},1)-1`, last, 'dd/mm/yyyy');
  formula(monthly, row, 3, `SUMPRODUCT((Lotes!$H$2:$H$15<=B${row})*(Lotes!$I$2:$I$15>=A${row}))`, lots.filter(lot => lot.first <= last && lot.last >= first).length);
  formula(monthly, row, 4, `COUNTIFS('Calendario diario'!$A$2:$A$367,">="&A${row},'Calendario diario'!$A$2:$A$367,"<="&B${row},'Calendario diario'!$C$2:$C$367,">0")`, covered);
  formula(monthly, row, 5, `DAY(B${row})-D${row}`, slice.length - covered);
  formula(monthly, row, 6, `IF(Parametros!$B$21<>"OK","REVISAR PARAMETROS",IF(E${row}=0,"VENTANA CONTINUA ESTIMADA","HAY HUECOS ESTIMADOS"))`, 'VENTANA CONTINUA ESTIMADA');
  [[7, 'F', p.low], [8, 'G', p.base], [9, 'H', p.high]].forEach(([column, source, yieldValue]) => formula(monthly, row, column, `IF(Parametros!$B$21<>"OK","",SUMIFS('Calendario diario'!$${source}$2:$${source}$367,'Calendario diario'!$A$2:$A$367,">="&A${row},'Calendario diario'!$A$2:$A$367,"<="&B${row}))`, slice.reduce((sum, day) => sum + day.producing * p.plants * yieldValue / duration, 0), '0.00'));
  [[10, 'C'], [11, 'D']].forEach(([column, source]) => formula(monthly, row, column, `SUMIFS('Registro cosechas'!$${source}$2:$${source}$301,'Registro cosechas'!$A$2:$A$301,">="&A${row},'Registro cosechas'!$A$2:$A$301,"<"&B${row}+1)`, 0, '0.00'));
}
const work = sheet('Plan trabajo', ['Fecha prevista', 'Lote', 'Etapa', 'Labor / criterio', 'Estado', 'Responsable', 'Observaciones / fecha real'], [18, 15, 26, 98, 22, 28, 58]);
function task(index, expression, result, stage, detail) {
  const row = work.rowCount + 1;
  work.addRow([null, `ZUC-${String(index + 1).padStart(2, '0')}`, stage, detail, 'Pendiente', '', '']);
  formula(work, row, 1, expression, result, 'dd/mm/yyyy');
  [5, 6, 7].forEach(column => input(work.getCell(row, column)));
  work.getCell(row, 5).dataValidation = { type: 'list', formulae: ['"Pendiente,En curso,Hecho,Reprogramado,No aplica"'], showErrorMessage: true, error: 'Seleccione un estado.' };
}
lots.forEach((lot, index) => {
  const row = index + 2;
  task(index, `Lotes!B${row}`, lot.sow - p.prep, 'Preparacion', 'Analisis de suelo, preparar drenaje/camas y compost maduro segun necesidad; revisar semillas, espacio, riego y proteccion climatica.');
  task(index, `Lotes!C${row}`, lot.sow, 'Siembra', 'Sembrar, etiquetar lote y registrar variedad, fecha y plantas reales. Directa: 2-3 semillas/sitio a 2-3 cm; ajustar a condiciones.');
  task(index, `Lotes!D${row}`, lot.sow + 7, 'Inicio germinacion', 'Revisar emergencia y humedad sin encharcar.');
  task(index, `Lotes!E${row}`, lot.sow + 12, 'Germinacion / raleo', 'Revisar emergencia/faltantes; ralear cuando haya hojas verdaderas, conservando la planta vigorosa.');
  task(index, `Lotes!F${row}`, '', 'Trasplante condicional', 'Solo Semillero: confirmar hojas verdaderas y cepellon intacto. En Directa marcar No aplica.');
  task(index, `Lotes!G${row}`, lot.sow + p.flower, 'Floracion', 'Confirmar inicio real, flores y cuaje; observar polinizadores y valorar polinizacion manual si procede.');
  for (let step = 0; step < 30; step++) task(index, `IF(${step * 7}<Parametros!$B$20,Lotes!C${row}+${step * 7},"")`, step * 7 < p.first + duration ? lot.sow + step * 7 : '', 'Revision semanal', 'Inspeccionar hongos/plagas, malezas, drenaje y hojas basales. Decidir intervencion con diagnostico; no fumigar por calendario.');
  for (let step = 0; step < 20; step++) task(index, `IF(Parametros!$B$15+${step}*Parametros!$B$16<Parametros!$B$20,Lotes!G${row}+${step}*Parametros!$B$16,"")`, p.flower + step * p.nutrition < p.first + duration ? lot.sow + p.flower + step * p.nutrition : '', 'Revision nutricional', 'Evaluar nutricion, suelo/agua y humedad; definir fertilizacion con asistencia tecnica. No se prescribe dosis ni producto.');
  for (let step = 0; step < 80; step++) task(index, `IF(${step * 2}<Parametros!$B$6*7,Lotes!H${row}+${step * 2},"")`, step * 2 < duration ? lot.first + step * 2 : '', 'Revision / cosecha', 'Revisar madurez; cortar con tijera limpia frutos tiernos (referencia 15-20 cm), dejando pedunculo. Registrar kg comerciales/descartes. Aumentar frecuencia si hace falta.');
  task(index, `IF(14<Parametros!$B$6*7,Lotes!H${row}+14,"")`, lot.first + 14, 'Poda sanitaria', 'Desde tercera semana de cosecha evaluar hojas basales viejas/enfermas. Retirar solo cuando corresponda; conservar hojas jovenes sobre frutos.');
  task(index, `Lotes!J${row}`, lot.last + 1, 'Cierre de lote', 'Confirmar fin productivo real, registrar rendimiento/descartes y retirar residuos con manejo sanitario. Evaluar rotacion; no resembrar automaticamente en suelo enfermo.');
});
for (let index = 0; index < 12; index++) {
  const row = index + 2;
  const first = month(p.start, index);
  const last = month(p.start, index + 1) - 1;
  const count = work.getColumn(1).values.slice(2).filter(value => value && typeof value.result === 'number' && value.result >= first && value.result <= last).length;
  formula(monthly, row, 12, `COUNTIFS('Plan trabajo'!$A$2:$A$${work.rowCount},">="&A${row},'Plan trabajo'!$A$2:$A$${work.rowCount},"<="&B${row})`, count);
}
const records = sheet('Registro cosechas', ['Fecha real', 'Lote', 'Kg comerciales', 'Kg descartados', 'Responsable', 'Observaciones'], [19, 17, 23, 23, 28, 86]);
for (let row = 2; row <= 301; row++) {
  records.addRow([null, null, null, null, null, null]);
  for (let column = 1; column <= 6; column++) input(records.getCell(row, column));
  records.getCell(row, 1).numFmt = 'dd/mm/yyyy';
  records.getCell(row, 1).dataValidation = { type: 'date', operator: 'between', formulae: [new Date(2020, 0, 1), new Date(2099, 11, 31)], allowBlank: true, showErrorMessage: true, error: 'Ingrese una fecha valida.' };
  records.getCell(row, 2).dataValidation = { type: 'list', formulae: ['ListaLotes'], allowBlank: true, showErrorMessage: true, error: 'Seleccione un lote existente.' };
  for (const column of [3, 4]) { number(records.getCell(row, column), 0, 100000); records.getCell(row, column).dataValidation.allowBlank = true; records.getCell(row, column).numFmt = '0.00'; }
}
const summary = sheet('Resumen', ['Indicador', 'Valor', 'Criterio'], [43, 27, 96]);
summary.addRow(['Lugar', 'Santa Lucia, Fusagasuga', 'Campo abierto; condiciones y rendimientos proporcionados por el usuario.']);
summary.addRow(['Primera siembra prevista', null, 'Debe realizarse antes del primer mes de cosecha.']);
formula(summary, 3, 2, 'Lotes!C2', lots[0].sow, 'dd/mm/yyyy');
summary.addRow(['Primera cosecha prevista', null, 'No es fecha garantizada.']);
formula(summary, 4, 2, 'Lotes!H2', p.start, 'dd/mm/yyyy');
summary.addRow(['Dias sin ventana de cosecha', null, '0 indica continuidad temporal prevista, no produccion garantizada.']);
formula(summary, 5, 2, "SUM('Cosecha mensual'!E2:E13)", 0, '0');
for (const [column, label] of [['G', 'Bajo'], ['H', 'Central'], ['I', 'Alto']]) {
  const row = summary.rowCount + 1;
  summary.addRow([`Kg estimados en 12 meses - ${label}`, null, 'Solo produccion que cae dentro del horizonte; distribucion uniforme por dia.']);
  const source = monthly.getColumn(column).values.slice(2).reduce((sum, value) => sum + value.result, 0);
  formula(summary, row, 2, `SUM('Cosecha mensual'!${column}2:${column}13)`, source, '0.00');
}
summary.addRow(['Area maxima simultanea m2', null, 'Sin caminos/bordes. Con 20 plantas/lote: hasta 5 lotes simultaneos, 100 plantas.']);
formula(summary, 9, 2, 'Parametros!B22', peak, '0.00');
summary.addRow(['Kg comerciales reales registrados', null, 'No hay registros reales precargados.']);
formula(summary, 10, 2, "SUM('Cosecha mensual'!J2:J13)", 0, '0.00');
for (const ws of wb.worksheets) {
  if (ws.name !== 'Parametros' && ws.name !== 'Resumen' && ws.name !== 'Guia') ws.autoFilter = { from: 'A1', to: { row: ws.rowCount, column: ws.columnCount } };
  ws.getRow(1).height = 38;
  ws.getRow(1).eachCell(cell => { cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: '176B50' } }; cell.font = { name: 'Calibri', bold: true, size: 11, color: { argb: 'FFFFFF' } }; cell.alignment = { vertical: 'middle', wrapText: true }; });
  ws.eachRow((row, index) => {
    if (index === 1) return;
    row.height = ws.name === 'Guia' ? 68 : ws.name === 'Plan trabajo' ? 47 : ws.name === 'Parametros' || ws.name === 'Resumen' ? 40 : 34;
    row.eachCell({ includeEmpty: true }, cell => { cell.alignment = { vertical: 'middle', wrapText: true }; if (!cell.font) cell.font = { name: 'Calibri', size: 11 }; if (!cell.fill?.fgColor) cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: index % 2 === 0 ? 'F0F6F3' : 'FFFFFF' } }; });
  });
  ws.pageSetup.printTitlesRow = '1:1';
  ws.headerFooter.oddFooter = '&LZucchini - Santa Lucia - estimaciones&RPagina &P de &N';
}
monthly.addConditionalFormatting({ ref: 'E2:E13', rules: [{ type: 'cellIs', operator: 'greaterThan', formulae: [0], style: { fill: { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FADBD8' } } } }] });
async function main() {
  assert.equal(days.length, 365);
  assert(days.every(day => day.producing > 0));
  assert.equal(lots[0].first, p.start);
  assert.equal(lots[0].last - lots[0].first + 1, 91);
  assert.equal(Math.max(...days.map(day => day.active)), 5);
  assert(Math.abs(peak - 104) < 0.00001);
  const leap = serial(new Date(Date.UTC(2028, 0, 1)));
  assert.equal(month(leap, 12) - leap, 366);
  const gaps = lots.map((lot, index) => { const first = month(p.start - p.first, index * 4) + p.first; return { first, last: first + duration - 1 }; });
  assert(days.some(day => !gaps.some(lot => lot.first <= day.date && lot.last >= day.date)));
  for (const yieldValue of [p.low, p.base, p.high]) assert(Math.abs(Array.from({ length: duration }, () => p.plants * yieldValue / duration).reduce((sum, value) => sum + value, 0) - p.plants * yieldValue) < 0.00001);
  await wb.xlsx.writeFile(output);
  const read = new ExcelJS.Workbook();
  await read.xlsx.readFile(output);
  assert.equal(read.worksheets.length, 8);
  assert.equal(read.getWorksheet('Registro cosechas').rowCount, 301);
  assert.equal(read.getWorksheet('Parametros').getCell('B21').result, 'OK');
  assert.equal(read.getWorksheet('Cosecha mensual').getCell('D2').result, 31);
  let formulas = 0;
  read.eachSheet(ws => ws.eachRow(row => row.eachCell(cell => { if (cell.formula) { formulas++; assert(!cell.formula.includes('#REF!')); assert(!cell.result?.error); } })));
  assert(formulas > 4000);
  const { HyperFormula } = require(path.join(process.env.TEMP, 'cultivos-excel-tools/node_modules/hyperformula'));
  const normalize = value => value instanceof Date ? serial(value) : value ?? '';
  const sheets = {};
  read.eachSheet(ws => {
    sheets[ws.name] = Array.from({ length: ws.rowCount }, (_, row) => Array.from({ length: ws.columnCount }, (_, column) => {
      const cell = ws.getCell(row + 1, column + 1);
      return cell.formula ? `=${cell.formula}` : normalize(cell.value);
    }));
  });
  const engine = HyperFormula.buildFromSheets(sheets, { licenseKey: 'gpl-v3', useArrayArithmetic: true, leapYear1900: false });
  const address = (name, row, column) => ({ sheet: engine.getSheetId(name), row: row - 1, col: column - 1 });
  const get = (name, row, column) => engine.getCellValue(address(name, row, column));
  const set = (name, row, column, value) => engine.setCellContents(address(name, row, column), [[value]]);
  read.eachSheet(ws => ws.eachRow(row => row.eachCell(cell => {
    if (!cell.formula) return;
    const actual = get(ws.name, cell.row, cell.col);
    const expected = normalize(cell.result);
    assert(typeof expected === 'number' ? typeof actual === 'number' && Math.abs(actual - expected) < 0.000001 : actual === expected, `${ws.name}!${cell.address}: ${JSON.stringify(actual)} != ${JSON.stringify(expected)}`);
  })));
  set('Parametros', 4, 2, 4);
  assert(get('Resumen', 5, 2) > 0, 'Debe alertar huecos al espaciar lotes.');
  set('Parametros', 4, 2, 1);
  set('Parametros', 2, 2, leap);
  assert.equal(get('Resumen', 5, 2), 0);
  assert.equal(get('Cosecha mensual', 3, 4), 29);
  set('Parametros', 10, 2, 50);
  assert.equal(get('Parametros', 23, 2), 'EXCEDE AREA');
  set('Parametros', 8, 2, 99);
  assert.equal(get('Parametros', 21, 2), 'REVISAR');
  assert.equal(get('Cosecha mensual', 2, 8), '');
  set('Parametros', 8, 2, p.base);
  set('Parametros', 13, 2, 'Semillero');
  assert.equal(get('Lotes', 2, 6), get('Lotes', 2, 3) + p.transplant);
  engine.setCellContents(address('Registro cosechas', 2, 1), [[leap, 'ZUC-01', 5, 1]]);
  assert.equal(get('Cosecha mensual', 2, 10), 5);
  assert.equal(get('Cosecha mensual', 2, 11), 1);
  assert.equal(get('Resumen', 10, 2), 5);
  console.log(JSON.stringify({ output, sheets: read.worksheets.map(ws => ws.name), formulas, peakAreaM2: peak, coveredDays: days.length, firstSowing: dateOf(lots[0].sow).toISOString().slice(0, 10), annualBaseKg: summary.getCell('B7').result, checks: 'PASS: 5578 formulas recalculadas con HyperFormula; continuidad, huecos, bisiesto, capacidad, rendimientos, trasplante y registro real. Excel visual no verificado.' }, null, 2));
}
main().catch(error => { console.error(error); process.exitCode = 1; });