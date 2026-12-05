import { encrypt } from "./crypto";

export interface BankConfig {
  baseUrl: string;
  user: string;
  password: string;
  aesKey: string;
  account: string;
}

export interface GenerateQrRequest {
  transactionId: string;
  amount: number;
  description: string;
  dueDate: string;
}

export interface BankPayment {
  qrId: string;
  transactionId?: string;
  amount: number;
  currency?: string;
  paymentDate?: string;
  paymentTime?: string;
}

export interface QrStatus {
  statusCode: number;
  payment?: BankPayment;
}

export class BankError extends Error {
  constructor(message: string, readonly code?: number) {
    super(message);
  }
}

const TOKEN_LIFETIME_MS = 25 * 60_000;

type Json = Record<string, unknown>;

export class BankClient {
  private token: { value: string; expiresAt: number } | null = null;

  constructor(
    private readonly config: BankConfig,
    private readonly fetchFn: typeof fetch = fetch,
    private readonly now: () => number = Date.now,
  ) {}

  async generateQr(request: GenerateQrRequest): Promise<{ qrId: string; qrImage: string }> {
    const response = await this.call("POST", "api/qrsimple/generateQR", {
      transactionId: request.transactionId,
      accountCredit: encrypt(this.config.account, this.config.aesKey),
      currency: "BOB",
      amount: request.amount,
      description: request.description,
      dueDate: request.dueDate,
      singleUse: true,
      modifyAmount: false,
    });
    const qrId = String(response.qrId ?? "");
    const qrImage = String(response.qrImage ?? "");
    if (!qrId || !qrImage) throw new BankError("The bank did not return a QR");
    return { qrId, qrImage };
  }

  async cancelQr(qrId: string): Promise<void> {
    await this.call("DELETE", "api/qrsimple/cancelQR", { qrId });
  }

  async statusQr(qrId: string): Promise<QrStatus> {
    const response = await this.call("GET", `api/qrsimple/v2/statusQR/${encodeURIComponent(qrId)}`);
    // The specification spells the field both `statusQrCode` and `statusQRCode`; `payment` is an object or a list.
    const code = Number(response.statusQrCode ?? response.statusQRCode ?? 0);
    const payment = Array.isArray(response.payment) ? response.payment[0] : response.payment;
    return { statusCode: code, payment: payment as BankPayment | undefined };
  }

  private async authenticate(): Promise<string> {
    if (this.token && this.now() < this.token.expiresAt) return this.token.value;
    const response = await this.send("POST", "api/authentication/authenticate", undefined, {
      userName: this.config.user,
      password: encrypt(this.config.password, this.config.aesKey),
    });
    const value = String(response.token ?? "");
    if (!value) throw new BankError("The bank did not return a token");
    this.token = { value, expiresAt: this.now() + TOKEN_LIFETIME_MS };
    return value;
  }

  private async call(method: string, path: string, body?: Json, retried = false): Promise<Json> {
    const token = await this.authenticate();
    try {
      return await this.send(method, path, token, body);
    } catch (e) {
      if (e instanceof BankError && e.code === 401 && !retried) {
        this.token = null;
        return this.call(method, path, body, true);
      }
      throw e;
    }
  }

  private async send(method: string, path: string, token: string | undefined, body?: Json): Promise<Json> {
    let res: Response;
    try {
      res = await this.fetchFn(new URL(path, this.config.baseUrl.replace(/\/?$/, "/")).toString(), {
        method,
        headers: {
          "Content-Type": "application/json",
          ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
        body: body ? JSON.stringify(body) : undefined,
      });
    } catch {
      throw new BankError("The bank could not be reached");
    }
    if (res.status === 401) throw new BankError("The bank rejected the token", 401);
    let json: Json;
    try {
      json = (await res.json()) as Json;
    } catch {
      throw new BankError(`The bank answered with an unreadable response (HTTP ${res.status})`);
    }
    const code = Number(json.responseCode ?? 0);
    if (!res.ok || code !== 0) throw new BankError(String(json.message ?? `HTTP ${res.status}`), code || res.status);
    return json;
  }
}
