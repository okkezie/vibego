import { VibeGoError } from './http';

export function ensureString(value: unknown, field: string): void {
  if (typeof value !== 'string' || value.trim().length === 0) {
    throw new VibeGoError({
      status: 400,
      statusText: 'Bad Request',
      url: field,
      body: { message: `${field} is required.` },
    });
  }
}

export function ensureNumber(value: unknown, field: string): void {
  if (typeof value !== 'number' || Number.isNaN(value)) {
    throw new VibeGoError({
      status: 400,
      statusText: 'Bad Request',
      url: field,
      body: { message: `${field} must be a valid number.` },
    });
  }
}

export function ensurePositive(value: unknown, field: string): void {
  ensureNumber(value, field);
  if ((value as number) <= 0) {
    throw new VibeGoError({
      status: 400,
      statusText: 'Bad Request',
      url: field,
      body: { message: `${field} must be greater than zero.` },
    });
  }
}

export function ensureLatitude(value: unknown, field = 'latitude'): void {
  ensureNumber(value, field);
  if ((value as number) < -90 || (value as number) > 90) {
    throw new VibeGoError({
      status: 400,
      statusText: 'Bad Request',
      url: field,
      body: { message: `${field} must be between -90 and 90.` },
    });
  }
}

export function ensureLongitude(value: unknown, field = 'longitude'): void {
  ensureNumber(value, field);
  if ((value as number) < -180 || (value as number) > 180) {
    throw new VibeGoError({
      status: 400,
      statusText: 'Bad Request',
      url: field,
      body: { message: `${field} must be between -180 and 180.` },
    });
  }
}
