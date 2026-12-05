import jsQR from 'jsqr';
import { PNG } from 'pngjs';

export function readQrText(png) {
  const { data, width, height } = PNG.sync.read(png);
  const result = jsQR(new Uint8ClampedArray(data), width, height);
  if (!result) throw new Error('No se pudo leer el QR de la imagen');
  return result.data;
}
