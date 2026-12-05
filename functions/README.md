# Cloud Functions de Bistrio

TypeScript, Node 20, funciones de segunda generación. Región `us-central1`.

| Función | Tipo | HU | Qué hace |
|---|---|---|---|
| `onOrderCreated` | Firestore | 23 | Recalcula el total con los precios del servidor (`serverTotalCents`, `totalMatches`) |
| `onOrderUpdated` | Firestore | 23 | `CONFIRMED` avisa al tema `staff`; `READY` avisa al cliente |
| `createQrCharge` | Callable | 38 | Crea el QR del pedido en el banco, o devuelve el que sigue vigente |
| `cancelQrCharge` | Callable | 38 | Anula el QR y cancela el pedido; si el banco dice que ya se pagó, confirma el pedido |
| `verifyQrPayment` | Callable | 38 | «Ya pagué, verificar»: consulta al banco y confirma el pedido si está pagado |
| `notifyQrPayment` | HTTP público | 72 | El banco la llama al pagarse un QR; verifica con el banco, confirma el pedido y descuenta el stock |
| `uploadProductImage` | Callable | 28 | Solo el administrador: guarda la miniatura y la imagen mediana de un producto en Storage y deja sus direcciones en el producto |

## Probar el código

```
npm ci
npm test
```

## Secretos y configuración del banco

Los cuatro secretos van a Secret Manager (nunca al repositorio). Cada comando pide el valor por consola:

```
firebase functions:secrets:set BANK_USER
firebase functions:secrets:set BANK_PASSWORD
firebase functions:secrets:set BANK_AES_KEY
firebase functions:secrets:set BANK_ACCOUNT
```

- `BANK_USER` y `BANK_PASSWORD`: usuario y contraseña **en texto plano**; la función cifra la contraseña con la llave AES antes de enviarla.
- `BANK_AES_KEY`: la llave de 32 caracteres que entrega el banco (distinta en certificación y en producción).
- `BANK_ACCOUNT`: cuenta del café a acreditar, en texto plano (la función la cifra en cada QR).

`BANK_BASE_URL` no es secreta y **no tiene valor por defecto**: la app queda preparada para el servicio real del banco.
Se crea `functions/.env.<id-del-proyecto>` (no se versiona; hay un ejemplo en `functions/.env.example`):

```
BANK_BASE_URL=https://<url-de-produccion-que-da-el-banco>/
```

Certificación es la misma variable con `https://apimktdesa.baneco.com.bo/ApiGateway/` y las llaves de certificación.
Pasar de una a otra es cambiar esa línea y volver a cargar los cuatro secretos; no hay que tocar código.

## Imágenes de producto (Storage)

1. En la consola de Firebase, Storage, crear el bucket por defecto. Para usar la cuota gratuita, elegir una región `us-central1`, `us-west1` o `us-east1`.
2. Las reglas de Storage (`storage.rules`) niegan todo acceso directo: las imágenes se escriben solo con `uploadProductImage` y se leen con direcciones que llevan un token de descarga. Se publican con `firebase deploy --only storage`.

## Desplegar

```
firebase deploy --only functions,storage
```

Si pide habilitar APIs (Secret Manager, Cloud Build, Artifact Registry), aceptar.

## Registrar la notificación de pago en el banco

Después de desplegar, `notifyQrPayment` tiene una dirección pública del tipo
`https://us-central1-<id-del-proyecto>.cloudfunctions.net/notifyQrPayment` (la consola de Firebase la muestra en Functions).
Esa dirección se entrega al banco para que la registre como el servicio `notifyPaymentQR`. Mientras no esté registrada,
el pedido igual se confirma con el botón «Ya pagué, verificar» de la app.

La función nunca confía en el cuerpo que recibe: solo actúa si el QR es de un pedido nuestro y el banco confirma que está pagado.
Siempre responde 200 con `responseCode: 0` para que el banco no reintente sin fin; lo que no pudo procesar queda en los registros.

## Probar con el banco real

Los pagos de producción son reales. Crear un producto de prueba de Bs 1 (o el mínimo que acepte el banco) con control de
cantidad, pedirlo desde la app y pagar el QR con una app bancaria. El pedido debe pasar a «Confirmado» solo (o con «Ya pagué,
verificar»). En Firestore, el pedido debe tener `paymentId`, `paidAt` y `paidAmountCents`, y el producto debe tener una unidad menos.

## Simular un pago (solo certificación)

Con la app mostrando el QR, tocar «Guardar QR» y ejecutar (PowerShell):

```
cd scripts/bank-sim
npm ci
$env:BANK_BASE_URL="https://apimktdesa.baneco.com.bo/ApiGateway/"
$env:BANK_USER="..."; $env:BANK_PASSWORD="..."; $env:BANK_AES_KEY="..."; $env:BANK_PAYER_ACCOUNT="..."
node pay-qr.mjs ruta\al\qr.png
```

`BANK_PAYER_ACCOUNT` es una cuenta de prueba que paga (la entrega el banco). El script se niega a correr contra producción.
