const path = require('node:path');
const assert = require('node:assert/strict');
const root = path.join(process.env.TEMP, 'cultivos-excel-tools/node_modules');
const ExcelJS = require(path.join(root, 'exceljs'));
const { HyperFormula } = require(path.join(root, 'hyperformula'));
const wb = new ExcelJS.Workbook();
wb.calcProperties.fullCalcOnLoad = true;
const output = path.join(__dirname, 'Plan_simple_zucchini_2000_semillas.xlsx');
const epoch = Date.UTC(1899, 11, 30);
const serial = date => Math.round((date.getTime() - epoch) / 86400000);
const normalize = value => value instanceof Date ? serial(value) : value ?? '';
const start = serial(new Date(Date.UTC(2026, 10, 20)));
const plants = 1800;
const duration = 91;
const central = plants * 7.25;
const count = Math.ceil(duration / 2);
function sheet(name, headers, widths) {
  const ws = wb.addWorksheet(name, { views: [{ state: 'frozen', ySplit: 1 }], pageSetup: { paperSize: 9, orientation: 'landscape', fitToPage: true, fitToWidth: 1, fitToHeight: 0 } });
  ws.addRow(headers);
  widths.forEach((width, index) => ws.getColumn(index + 1).width = width);
  return ws;
}
function formula(ws, row, column, expression, result, format = '0.00') {
  const cell = ws.getCell(row, column);
  cell.value = { formula: expression, result };
  cell.numFmt = format;
}
function editable(cell) {
  cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFF2CC' } };
  cell.font = { name: 'Calibri', size: 12, color: { argb: '005E9E' } };
}
function numeric(cell, min, max, integer = true, blank = false) {
  cell.dataValidation = { type: integer ? 'whole' : 'decimal', operator: 'between', formulae: [min, max], allowBlank: blank, showErrorMessage: true, error: `Ingrese un numero entre ${min} y ${max}.` };
}
const main = sheet('Mi cultivo', ['Mi cultivo de zucchini', 'Valor', 'Detalle'], [41, 24, 95]);
[
  ['Fecha de siembra', new Date(Date.UTC(2026, 10, 20)), 'CAMBIE ESTA FECHA. Ejemplo: 20/11/2026. Todas las fechas se calculan desde aqui.'],
  ['Semillas disponibles', 2000, 'Un solo cultivo, sin lotes ni siembras mensuales.'],
  ['Plantas que espera cosechar', plants, 'EJEMPLO, NO GARANTIA: 1800 (90% de 2000). Ajustar por germinacion, raleo, varias semillas por sitio y perdidas, o ingresar plantas reales.'],
  ['Dias hasta primera cosecha', 55, 'Referencia local aportada: 50-55 dias. Fecha estimada, no exacta garantizada.'],
  ['Semanas produciendo', 13, 'Referencia local aportada: 12-15 semanas.'],
  ['Kg comerciales por planta/ciclo', 7.25, 'Escenario central editable: promedio de 6.0 y 8.5 kg aportados por usted.'],
  ['Recoger cada cuantos dias', 2, 'Revision/cosecha cada 48 h; aumentar frecuencia si los frutos lo requieren.'],
  ['Primer abono de seguimiento: dia', 36, 'Desde siembra, ejemplo al inicio de floracion. Confirmar con analisis y asistencia tecnica.'],
  ['Abono de seguimiento cada', 18, 'Dias, referencia 15-20. Son fechas tentativas, no dosis ni aplicacion obligatoria.'],
  ['Revision para fumigacion cada', 7, 'Dias (7-30); agenda de inspeccion, no fumigacion automatica. Revisar tambien a diario; aplicar solo segun diagnostico y etiqueta.']
].forEach(row => main.addRow(row));
for (let row = 2; row <= 11; row++) editable(main.getCell(row, 2));
main.getCell('B2').numFmt = 'dd/mm/yyyy';
main.getCell('B2').dataValidation = { type: 'date', operator: 'between', formulae: [new Date(2020, 0, 1), new Date(2099, 11, 31)], allowBlank: false, showErrorMessage: true, error: 'Ingrese una fecha valida.' };
numeric(main.getCell('B3'), 1, 100000);
numeric(main.getCell('B4'), 0, 100000);
numeric(main.getCell('B5'), 50, 55);
numeric(main.getCell('B6'), 12, 15);
numeric(main.getCell('B7'), 0, 100, false);
numeric(main.getCell('B8'), 1, 7);
numeric(main.getCell('B9'), 1, 50);
numeric(main.getCell('B10'), 15, 20);
numeric(main.getCell('B11'), 7, 30);
[
  ['Primera cosecha estimada', null, 'La fecha real depende de variedad, clima y manejo.'],
  ['Ultima cosecha estimada', null, 'Ultimo dia de la ventana productiva.'],
  ['Numero de recogidas previstas', null, 'Incluye la ultima recogida parcial cuando sea necesario.'],
  ['Total kg estimados - central', null, 'Plantas productivas x kg por planta/ciclo.'],
  ['Total kg estimados - bajo', null, 'Referencia aportada: 6.0 kg/planta/ciclo.'],
  ['Total kg estimados - alto', null, 'Referencia aportada: 8.5 kg/planta/ciclo.'],
  ['Kg por recogida de 2 dias', null, 'Promedio central para el intervalo elegido; la ultima recogida puede ser menor. No es una curva real de produccion.'],
  ['Total kg reales registrados', null, 'Suma de lo ingresado en Cosechas, columna Kg reales.'],
  ['Comprobacion', null, 'Plantas productivas no pueden superar semillas; corregir antes de usar proyecciones.'],
  ['Lugar', 'Santa Lucia, Fusagasuga', 'Campo abierto; clima y rendimientos aportados por usted, sin verificacion externa.'],
  ['Importante: kilos por recogida', 'ESTIMACION UNIFORME', 'Se reparte el total por dias de produccion. Al inicio/fin puede haber menos kilos y en el pico mas. Registre kilos reales para ajustar.'],
  ['Importante: abono y fumigacion', 'CONDICIONAL', 'Abono: confirmar necesidad/dosis con analisis. Fumigacion: diagnostico y producto autorizado; respetar etiqueta, carencia, reingreso y polinizadores. La cosecha prevista no autoriza cosechar durante la carencia.'],
  ['Riego y cuidado diario', 'Revisar cada dia', 'Humedad/lluvia, drenaje, sanidad y cuaje. Regar en la base sin encharcar; no se calculan litros ni productos sin condiciones de campo.'],
  ['Registro del trabajo', 'Celdas amarillas', 'En Calendario filtre fechas no vacias y ordene por fecha; anote fecha real, producto/dosis definidos por tecnico, estado y carencia/reingreso. En Cosechas anote kg reales.'],
  ['Cambios posteriores', 'Revisar historial', 'Al cambiar la fecha se mueve todo el plan. No replanifique registros ya realizados sin revisar; conserve una copia por ciclo. Todas las cantidades estan en kg comerciales.']
].forEach(row => main.addRow(row));
formula(main, 12, 2, 'B2+B5', start + 55, 'dd/mm/yyyy');
formula(main, 13, 2, 'B12+B6*7-1', start + 145, 'dd/mm/yyyy');
formula(main, 14, 2, 'ROUNDUP(B6*7/B8,0)', count, '0');
formula(main, 15, 2, 'IF(B20<>"OK","",B4*B7)', central);
formula(main, 16, 2, 'IF(B20<>"OK","",B4*6)', plants * 6);
formula(main, 17, 2, 'IF(B20<>"OK","",B4*8.5)', plants * 8.5);
main.getCell('A18').value = 'Kg por recogida - promedio';
formula(main, 18, 2, 'IF(B20<>"OK","",B15/(B6*7)*MIN(B8,B6*7))', central / duration * 2);
formula(main, 19, 2, 'SUM(Cosechas!H2:H106)', 0);
formula(main, 20, 2, 'IF(AND(ISNUMBER(B2),B3>=1,B4>=0,B4<=B3,B5>=50,B5<=55,B6>=12,B6<=15,B7>=0,B8>=1,B8<=7,B9>=1,B9<B5,B10>=15,B10<=20,B11>=7,B11<=30),"OK","REVISAR DATOS")', 'OK', 'General');
const calendar = sheet('Calendario', ['Fecha prevista', 'Trabajo', 'Que revisar / hacer', 'Estado', 'Fecha real', 'Producto / dosis definida', 'Carencia / reingreso / observaciones'], [19, 34, 80, 21, 19, 34, 63]);
function task(expression, result, title, detail) {
  const row = calendar.rowCount + 1;
  calendar.addRow([null, title, detail, 'Pendiente', null, null, null]);
  formula(calendar, row, 1, expression, result, 'dd/mm/yyyy');
  for (let column = 4; column <= 7; column++) editable(calendar.getCell(row, column));
  calendar.getCell(row, 4).dataValidation = { type: 'list', formulae: ['"Pendiente,Hecho,No aplica,Reprogramado"'], showErrorMessage: true, error: 'Seleccione un estado.' };
  calendar.getCell(row, 5).numFmt = 'dd/mm/yyyy';
}
task("'Mi cultivo'!B2-15", start - 15, 'Preparacion / abono de fondo', 'Preparar suelo y drenaje. Incorporar compost maduro solo segun analisis/necesidad; no se fija dosis.');
task("'Mi cultivo'!B2", start, 'Siembra: 2000 semillas', 'Sembrar, etiquetar y registrar numero de sitios y semillas por sitio; 2000 semillas no equivalen automaticamente a 2000 plantas productivas.');
task("'Mi cultivo'!B2+7", start + 7, 'Inicio de germinacion', 'Revisar emergencia, humedad y faltantes.');
task("'Mi cultivo'!B2+12", start + 12, 'Germinacion / raleo', 'Revisar hojas verdaderas y ralear si corresponde. Actualizar plantas que espera cosechar.');
task("'Mi cultivo'!B2+27", start + 27, 'Trasplante solo si semillero', 'Si fue siembra directa: No aplica. Si hubo semillero, confirmar hojas verdaderas y cepellon intacto; fecha orientativa.');
task("'Mi cultivo'!B2+36", start + 36, 'Floracion / polinizacion', 'Confirmar floracion real y cuaje; observar polinizadores, valorar polinizacion manual si procede.');
for (let index = 0; index < 11; index++) {
  const offset = 36 + index * 18;
  task(`IF('Mi cultivo'!B2+'Mi cultivo'!B9+${index}*'Mi cultivo'!B10<='Mi cultivo'!B13,'Mi cultivo'!B2+'Mi cultivo'!B9+${index}*'Mi cultivo'!B10,"")`, offset <= 145 ? start + offset : '', 'Abono de seguimiento (tentativo)', 'Evaluar nutricion/humedad; aplicar solo si analisis y asistencia tecnica lo indican. Registrar producto y dosis definidos, no hay receta automatica.');
}
for (let index = 1; index <= 23; index++) {
  const offset = index * 7;
  task(`IF(${index}*'Mi cultivo'!B11<='Mi cultivo'!B13-'Mi cultivo'!B2,'Mi cultivo'!B2+${index}*'Mi cultivo'!B11,"")`, offset <= 145 ? start + offset : '', 'Revision para fumigacion', 'Inspeccionar plagas/hongos. NO fumigar automaticamente: diagnostico, producto autorizado y etiqueta. Si se aplica, registrar fecha, dosis, carencia y reingreso; revisar antes de recoger.');
}
task("'Mi cultivo'!B12", start + 55, 'Inicio de cosecha', 'Consultar Cosechas: fecha y kilos estimados por cada recogida. Confirmar madurez y carencia si hubo aplicaciones.');
task("'Mi cultivo'!B12+14", start + 69, 'Poda sanitaria', 'Evaluar hojas viejas/enfermas; retirar solo cuando proceda, conservando hojas jovenes.');
task("'Mi cultivo'!B13+1", start + 146, 'Cierre del cultivo', 'Registrar rendimiento real, retirar residuos con manejo sanitario y evaluar rotacion.');
const harvest = sheet('Cosechas', ['Recogida', 'Fecha prevista', 'Dias representados', 'Kg bajo', 'Kg central', 'Kg alto', 'Acumulado central kg', 'Kg reales', 'Fecha real / observaciones'], [13, 19, 22, 19, 19, 19, 25, 19, 75]);
for (let index = 0; index < 105; index++) {
  const row = index + 2;
  const active = index < count;
  const represented = active ? Math.min(2, duration - index * 2) : '';
  const condition = `${index}<'Mi cultivo'!$B$14`;
  formula(harvest, row, 1, `IF(${condition},${index + 1},"")`, active ? index + 1 : '', '0');
  formula(harvest, row, 2, `IF(${condition},'Mi cultivo'!$B$12+${index}*'Mi cultivo'!$B$8,"")`, active ? start + 55 + index * 2 : '', 'dd/mm/yyyy');
  formula(harvest, row, 3, `IF(${condition},MIN('Mi cultivo'!$B$8,'Mi cultivo'!$B$6*7-${index}*'Mi cultivo'!$B$8),"")`, represented, '0');
  [[4, 16, plants * 6], [5, 15, central], [6, 17, plants * 8.5]].forEach(([column, source, total]) => formula(harvest, row, column, `IF(OR(A${row}="",'Mi cultivo'!$B$20<>"OK"),"",'Mi cultivo'!$B$${source}/('Mi cultivo'!$B$6*7)*C${row})`, active ? total / duration * represented : ''));
  formula(harvest, row, 7, `IF(OR(A${row}="",'Mi cultivo'!$B$20<>"OK"),"",SUM(E$2:E${row}))`, active ? central / duration * Math.min(duration, (index + 1) * 2) : '');
  editable(harvest.getCell(row, 8));
  numeric(harvest.getCell(row, 8), 0, 1000000, false, true);
  harvest.getCell(row, 8).numFmt = '0.00';
  editable(harvest.getCell(row, 9));
}
for (const ws of wb.worksheets) {
  if (ws !== main) ws.autoFilter = { from: 'A1', to: { row: ws.rowCount, column: ws.columnCount } };
  ws.getRow(1).height = 38;
  ws.getRow(1).eachCell(cell => { cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: '176B50' } }; cell.font = { name: 'Calibri', size: 12, bold: true, color: { argb: 'FFFFFF' } }; cell.alignment = { wrapText: true, vertical: 'middle' }; });
  ws.eachRow((row, index) => {
    if (index === 1) return;
    row.height = ws === main ? 52 : ws === calendar ? 58 : 31;
    row.eachCell({ includeEmpty: true }, cell => { cell.alignment = { wrapText: true, vertical: 'middle' }; if (!cell.font) cell.font = { name: 'Calibri', size: 12 }; if (!cell.fill?.fgColor) cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: index % 2 === 0 ? 'F0F6F3' : 'FFFFFF' } }; });
  });
  ws.pageSetup.printTitlesRow = '1:1';
  ws.headerFooter.oddFooter = '&LUn solo cultivo - estimaciones&RPagina &P de &N';
}
calendar.addConditionalFormatting({ ref: `A2:G${calendar.rowCount}`, rules: [{ type: 'expression', formulae: ['$A2=""'], style: { font: { color: { argb: 'AAAAAA' } } } }] });
async function run() {
  await wb.xlsx.writeFile(output);
  const read = new ExcelJS.Workbook();
  await read.xlsx.readFile(output);
  assert.equal(read.worksheets.length, 3);
  const data = {};
  read.eachSheet(ws => { data[ws.name] = Array.from({ length: ws.rowCount }, (_, row) => Array.from({ length: ws.columnCount }, (_, column) => { const cell = ws.getCell(row + 1, column + 1); return cell.formula ? `=${cell.formula}` : normalize(cell.value); })); });
  const engine = HyperFormula.buildFromSheets(data, { licenseKey: 'gpl-v3', useArrayArithmetic: true, leapYear1900: false });
  const address = (name, row, column) => ({ sheet: engine.getSheetId(name), row: row - 1, col: column - 1 });
  const get = (name, row, column) => engine.getCellValue(address(name, row, column));
  const set = (name, row, column, value) => engine.setCellContents(address(name, row, column), [[value]]);
  let checked = 0;
  read.eachSheet(ws => ws.eachRow(row => row.eachCell(cell => {
    if (!cell.formula) return;
    const actual = get(ws.name, cell.row, cell.col);
    const expected = normalize(cell.result);
    assert(typeof expected === 'number' ? typeof actual === 'number' && Math.abs(actual - expected) < 0.000001 : actual === expected, `${ws.name}!${cell.address}: ${JSON.stringify(actual)} != ${JSON.stringify(expected)}`);
    checked++;
  })));
  const total = () => Array.from({ length: 105 }, (_, index) => get('Cosechas', index + 2, 5)).reduce((sum, value) => sum + (typeof value === 'number' ? value : 0), 0);
  assert(Math.abs(total() - central) < 0.000001);
  assert.equal(get('Mi cultivo', 14, 2), 46);
  assert.equal(get('Cosechas', 47, 3), 1);
  assert.equal(get('Cosechas', 47, 2), get('Mi cultivo', 13, 2));
  set('Mi cultivo', 2, 2, serial(new Date(Date.UTC(2028, 1, 1))));
  assert.equal(get('Mi cultivo', 12, 2), serial(new Date(Date.UTC(2028, 2, 27))));
  set('Mi cultivo', 6, 2, 15);
  set('Mi cultivo', 8, 2, 1);
  assert.equal(get('Mi cultivo', 14, 2), 105);
  assert(Math.abs(total() - central) < 0.000001);
  set('Mi cultivo', 8, 2, 7);
  assert.equal(get('Mi cultivo', 14, 2), 15);
  assert(Math.abs(total() - central) < 0.000001);
  set('Mi cultivo', 4, 2, 2001);
  assert.equal(get('Mi cultivo', 20, 2), 'REVISAR DATOS');
  assert.equal(get('Cosechas', 2, 5), '');
  set('Mi cultivo', 4, 2, 2000);
  assert.equal(get('Mi cultivo', 15, 2), 14500);
  set('Cosechas', 2, 8, 250);
  assert.equal(get('Mi cultivo', 19, 2), 250);
  console.log(JSON.stringify({ output, sheets: read.worksheets.map(ws => ws.name), formulasChecked: checked, seeds: 2000, exampleProductivePlants: plants, exampleTotalKg: central, exampleCollections: count, exampleKgPerFullCollection: central / duration * 2, checks: 'PASS: formulas, suma de recogidas sin duplicacion, ultima parcial, fecha bisiesta, frecuencias, plantas vs semillas y registro real. Excel visual no verificado.' }, null, 2));
}
run().catch(error => { console.error(error); process.exitCode = 1; });