import type { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Session } from './session';

/** Coloca o crachá em cada pedido. */
export const badgeInterceptor: HttpInterceptorFn = (request, next) => {
  const badge = inject(Session).badge();
  return next(badge ? request.clone({ setHeaders: { Authorization: `Bearer ${badge.token}` } }) : request);
};
