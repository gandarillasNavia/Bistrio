import { readFileSync } from 'node:fs';
import { test, before, after, beforeEach } from 'node:test';
import { initializeTestEnvironment, assertSucceeds, assertFails } from '@firebase/rules-unit-testing';
import { doc, getDoc, setDoc, updateDoc, deleteDoc } from 'firebase/firestore';
/**firebase emulators:exec --only firestore --project demo-bistrio "npm test --prefix rules-tests"
 */
let env;
const audit = (uid, t = 1000) => ({ createdAt: t, createdBy: uid, lastModifiedAt: t, lastModifiedBy: uid });
const touch = (uid, t = 2000) => ({ lastModifiedAt: t, lastModifiedBy: uid });

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-bistrio',
    firestore: { rules: readFileSync('../firestore.rules', 'utf8') },
  });
});
after(async () => { await env.cleanup(); });

beforeEach(async () => {
  await env.clearFirestore();
  await env.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await setDoc(doc(db, 'users/cust1'), { name: 'Ana', role: 'CUSTOMER', active: true, phone: '+59171234567', ...audit('cust1') });
    await setDoc(doc(db, 'users/staff1'), { name: 'Luis', role: 'STAFF', active: true, ...audit('admin1') });
    await setDoc(doc(db, 'users/staff2'), { name: 'Off', role: 'STAFF', active: false, ...audit('admin1') });
    await setDoc(doc(db, 'users/admin1'), { name: 'Jefa', role: 'ADMIN', active: true, ...audit('admin1') });
    await setDoc(doc(db, 'products/p1'), { name: 'Café', priceCents: 1000, available: true, stock: 5, ...audit('admin1') });
    await setDoc(doc(db, 'orders/o1'), { customerId: 'cust1', status: 'PENDING_PAYMENT', totalCents: 1000, items: [{ productId: 'p1' }], ...audit('cust1') });
    await setDoc(doc(db, 'orders/o2'), { customerId: 'other', status: 'PENDING_PAYMENT', totalCents: 500, items: [{ productId: 'p1' }], ...audit('other') });
    await setDoc(doc(db, 'shifts/s1'), { openedBy: 'staff1', ...audit('staff1') });
    await setDoc(doc(db, 'sales/v1'), { amountCents: 100, ...audit('staff1') });
  });
});

const as = (uid) => env.authenticatedContext(uid).firestore();
const guest = () => env.unauthenticatedContext().firestore();

test('invitado: lee el menú, no lo escribe ni lee otras colecciones', async () => {
  await assertSucceeds(getDoc(doc(guest(), 'products/p1')));
  await assertFails(setDoc(doc(guest(), 'products/p2'), { name: 'X', ...audit('x') }));
  await assertFails(getDoc(doc(guest(), 'users/cust1')));
  await assertFails(getDoc(doc(guest(), 'orders/o1')));
});

test('cliente: crea su propio perfil solo como CUSTOMER y con auditoría', async () => {
  const base = { name: 'Nuevo', active: true, phone: '+59171111111' };
  await assertSucceeds(setDoc(doc(as('new1'), 'users/new1'), { ...base, role: 'CUSTOMER', ...audit('new1') }));
  await assertFails(setDoc(doc(as('new2'), 'users/new2'), { ...base, role: 'STAFF', ...audit('new2') }));
  await assertFails(setDoc(doc(as('new3'), 'users/new3'), { ...base, role: 'ADMIN', ...audit('new3') }));
  await assertFails(setDoc(doc(as('new4'), 'users/otro'), { ...base, role: 'CUSTOMER', ...audit('new4') }));
  await assertFails(setDoc(doc(as('new5'), 'users/new5'), { ...base, role: 'CUSTOMER' }));
  await assertFails(setDoc(doc(as('new6'), 'users/new6'), { ...base, role: 'CUSTOMER', ...audit('alguien') }));
});

test('cliente: no se cambia el rol, sí lee lo propio y nada ajeno', async () => {
  await assertFails(updateDoc(doc(as('cust1'), 'users/cust1'), { role: 'ADMIN', ...touch('cust1') }));
  await assertSucceeds(updateDoc(doc(as('cust1'), 'users/cust1'), { name: 'Ana M', ...touch('cust1') }));
  await assertSucceeds(getDoc(doc(as('cust1'), 'orders/o1')));
  await assertFails(getDoc(doc(as('cust1'), 'orders/o2')));
  await assertFails(getDoc(doc(as('cust1'), 'shifts/s1')));
  await assertFails(getDoc(doc(as('cust1'), 'sales/v1')));
});

test('cliente: no confirma su pedido ni escribe datos de pago; sí cancela', async () => {
  await assertFails(updateDoc(doc(as('cust1'), 'orders/o1'), { status: 'CONFIRMED', ...touch('cust1') }));
  await assertFails(updateDoc(doc(as('cust1'), 'orders/o1'), { status: 'CONFIRMED', ...touch('cust1') }));
  await assertFails(updateDoc(doc(as('cust1'), 'orders/o1'), { paymentId: 'x', ...touch('cust1') }));
  await assertFails(updateDoc(doc(as('cust1'), 'orders/o1'), { totalCents: 1, ...touch('cust1') }));
  await assertSucceeds(updateDoc(doc(as('cust1'), 'orders/o1'), { status: 'CANCELLED', cancelledAt: 2000, ...touch('cust1') }));
});

test('pedidos: el personal solo avanza un paso un pedido pagado y no toca nada más', async () => {
  await env.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await setDoc(doc(db, 'orders/c1'), { customerId: 'cust1', status: 'CONFIRMED', totalCents: 1000, items: [{ productId: 'p1' }], ...audit('cust1') });
  });
  const order = (uid) => doc(as(uid), 'orders/c1');
  await assertFails(updateDoc(order('staff1'), { status: 'READY', ...touch('staff1') })); // salta un paso
  await assertFails(updateDoc(order('staff1'), { status: 'IN_PREPARATION', totalCents: 1, ...touch('staff1') }));
  await assertFails(updateDoc(order('staff1'), { status: 'IN_PREPARATION', ...touch('admin1') }));
  await assertFails(updateDoc(order('staff2'), { status: 'IN_PREPARATION', ...touch('staff2') })); // personal inactivo
  await assertFails(updateDoc(order('cust1'), { status: 'IN_PREPARATION', ...touch('cust1') }));
  await assertSucceeds(updateDoc(order('staff1'), { status: 'IN_PREPARATION', ...touch('staff1') }));
  await assertSucceeds(updateDoc(order('admin1'), { status: 'READY', ...touch('admin1', 2500) }));
  await assertSucceeds(updateDoc(order('staff1'), { status: 'DELIVERED', ...touch('staff1', 3000) }));
  await assertFails(updateDoc(order('staff1'), { status: 'READY', ...touch('staff1', 4000) })); // no retrocede
});

test('pedidos: el personal no confirma un pedido sin pagar', async () => {
  await assertFails(updateDoc(doc(as('staff1'), 'orders/o1'), { status: 'CONFIRMED', ...touch('staff1') }));
  await assertFails(updateDoc(doc(as('admin1'), 'orders/o1'), { status: 'CONFIRMED', ...touch('admin1') }));
});

test('cobros QR: ningún cliente ni el personal los lee o escribe (solo el servidor)', async () => {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await setDoc(doc(ctx.firestore(), 'qrCharges/o1'), { qrId: 'Q1', qrImage: 'IMG', expiresAt: 1, attempt: 1 });
  });
  await assertFails(getDoc(doc(as('cust1'), 'qrCharges/o1')));
  await assertFails(getDoc(doc(as('staff1'), 'qrCharges/o1')));
  await assertFails(setDoc(doc(as('admin1'), 'qrCharges/o1'), { qrId: 'X' }));
});

test('cliente: crea su pedido sin campos de pago', async () => {
  const order = { customerId: 'cust1', status: 'PENDING_PAYMENT', totalCents: 700, items: [{ productId: 'p1' }], ...audit('cust1') };
  await assertSucceeds(setDoc(doc(as('cust1'), 'orders/o9'), order));
  await assertFails(setDoc(doc(as('cust1'), 'orders/o10'), { ...order, paymentId: 'x' }));
  await assertFails(setDoc(doc(as('cust1'), 'orders/o11'), { ...order, status: 'CONFIRMED' }));
  await assertFails(setDoc(doc(as('cust1'), 'orders/o12'), { ...order, customerId: 'other' }));
});

test('personal: cambia disponibilidad, no el precio, y exige auditoría', async () => {
  await assertFails(updateDoc(doc(as('staff1'), 'products/p1'), { priceCents: 1, ...touch('staff1') }));
  await assertFails(updateDoc(doc(as('staff1'), 'products/p1'), { available: false }));
  await assertFails(updateDoc(doc(as('staff1'), 'products/p1'), { available: false, ...touch('admin1') }));
  await assertSucceeds(updateDoc(doc(as('staff1'), 'products/p1'), { available: false, ...touch('staff1') }));
  await assertSucceeds(getDoc(doc(as('staff1'), 'shifts/s1')));
});

test('personal desactivado: sin acceso', async () => {
  await assertFails(getDoc(doc(as('staff2'), 'shifts/s1')));
  await assertFails(updateDoc(doc(as('staff2'), 'products/p1'), { available: false, ...touch('staff2') }));
});

test('administrador: edita precios y crea personal; nadie borra pedidos', async () => {
  await assertSucceeds(updateDoc(doc(as('admin1'), 'products/p1'), { priceCents: 1200, ...touch('admin1') }));
  await assertSucceeds(setDoc(doc(as('admin1'), 'users/staff9'), { name: 'Nuevo', role: 'STAFF', active: true, ...audit('admin1') }));
  await assertFails(setDoc(doc(as('admin1'), 'users/admin9'), { name: 'X', role: 'ADMIN', active: true, ...audit('admin1') }));
  await assertFails(deleteDoc(doc(as('admin1'), 'orders/o1')));
});
test('productos: el administrador crea, edita y da de baja; cliente y personal no crean', async () => {
  const product = {
    name: 'Té', description: '', categoryId: '', priceCents: 800, available: true, stock: 0,
    thumbnailUrl: '', imageUrl: '', active: true,
  };
  await assertSucceeds(setDoc(doc(as('admin1'), 'products/p2'), { ...product, ...audit('admin1') }));
  await assertFails(setDoc(doc(as('cust1'), 'products/p3'), { ...product, ...audit('cust1') }));
  await assertFails(setDoc(doc(as('staff1'), 'products/p3'), { ...product, ...audit('staff1') }));
  await assertSucceeds(setDoc(doc(as('admin1'), 'products/p2'), { ...product, active: false, ...audit('admin1'), lastModifiedAt: 3000 }));
  await assertFails(updateDoc(doc(as('staff1'), 'products/p1'), { active: false, ...touch('staff1') }));
});

test('categorías: lectura pública; solo el administrador crea, ordena y elimina', async () => {
  const category = { name: 'Café', sortOrder: 0 };
  await assertSucceeds(setDoc(doc(as('admin1'), 'categories/c1'), { ...category, ...audit('admin1') }));
  await assertSucceeds(getDoc(doc(guest(), 'categories/c1')));
  await assertSucceeds(setDoc(doc(as('admin1'), 'categories/c1'), { name: 'Café', sortOrder: 1, ...audit('admin1'), lastModifiedAt: 3000 }));
  await assertFails(setDoc(doc(as('staff1'), 'categories/c2'), { ...category, ...audit('staff1') }));
  await assertFails(setDoc(doc(as('cust1'), 'categories/c2'), { ...category, ...audit('cust1') }));
  await assertFails(deleteDoc(doc(as('staff1'), 'categories/c1')));
  await assertSucceeds(deleteDoc(doc(as('admin1'), 'categories/c1')));
});

test('disponibilidad: el personal cambia solo available con auditoría; el cliente no', async () => {
  const change = { available: false, ...touch('staff1') };
  await assertSucceeds(updateDoc(doc(as('staff1'), 'products/p1'), change));
  await assertFails(updateDoc(doc(as('staff1'), 'products/p1'), { available: true, name: 'Otro', ...touch('staff1') }));
  await assertFails(updateDoc(doc(as('cust1'), 'products/p1'), { available: false, ...touch('cust1') }));
  await assertSucceeds(updateDoc(doc(as('admin1'), 'products/p1'), { available: true, ...touch('admin1', 3000) }));
});

test('promociones: solo el administrador define la promoción del producto', async () => {
  const promotion = { discountPct: 20, from: 1000, to: 5000, active: true };
  await assertFails(updateDoc(doc(as('staff1'), 'products/p1'), { promotion, ...touch('staff1') }));
  await assertFails(updateDoc(doc(as('cust1'), 'products/p1'), { promotion, ...touch('cust1') }));
  await assertSucceeds(updateDoc(doc(as('admin1'), 'products/p1'), { promotion, ...touch('admin1', 3000) }));
  await assertSucceeds(updateDoc(doc(as('admin1'), 'products/p1'), { promotion: null, ...touch('admin1', 4000) }));
});

test('cantidad: el personal controla stock y trackStock; el cliente no; nunca negativa', async () => {
  const tracking = { trackStock: true, stock: 8 };
  await assertSucceeds(updateDoc(doc(as('staff1'), 'products/p1'), { ...tracking, ...touch('staff1') }));
  await assertSucceeds(updateDoc(doc(as('staff1'), 'products/p1'), { stock: 7, ...touch('staff1', 3000) }));
  await assertFails(updateDoc(doc(as('staff1'), 'products/p1'), { stock: -1, ...touch('staff1', 4000) }));
  await assertFails(updateDoc(doc(as('staff1'), 'products/p1'), { stock: 5, priceCents: 1, ...touch('staff1', 4000) }));
  await assertFails(updateDoc(doc(as('cust1'), 'products/p1'), { stock: 0, ...touch('cust1', 4000) }));
  await assertSucceeds(updateDoc(doc(as('admin1'), 'products/p1'), { stock: 20, ...touch('admin1', 5000) }));
});
