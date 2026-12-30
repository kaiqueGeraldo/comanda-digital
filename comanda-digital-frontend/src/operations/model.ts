import { localized } from "../app/gestao/model";

export type Area="salao"|"cozinha"|"caixa"|"cancelamentos";
export type Page<T>={items:T[];page:number;size:number;totalElements:number};
export type Ticket={orderId:string;number:string;tableLabel:string|null;customerLabel:string|null;serviceType:string};
export type Cancellation={requestId:string;itemId:string;quantity:number;reason:string;status:string;deliveredException:boolean;
  requestedByName:string;requestedAt:string;decidedByName:string|null;decidedAt:string|null;decisionReason:string|null;version:number};
type Transfer={transferId:string;fromLabel:string;toLabel:string;transferredByName:string;transferredAt:string;reason:string|null};
type Quantities={validQuantity:number;cancelledQuantity:number;quantity:number};
export type PanelRow=Ticket & Quantities & {request:Cancellation;itemVersion:number;orderVersion:number;productName:string;
  productionStatus:string;notes:string|null;pizza?:import("./pizza").Composition};
type Item=Quantities & {pendingCancellation:{quantity:number}|null;itemType:string;pizza?:import("./pizza").Composition;itemId:string;productName:string;quantity:number;notes:string|null;sentAt:string;
  destination:string;productionStatus:string;version:number};
export type Card=Ticket & Item;
export type Summary=Ticket & {hasPendingCancellation:boolean;subtotal:string;status:string;version:number};
export type Detail=Summary & {tableId:string|null;transfers:Transfer[];cancellations:Cancellation[];serviceFeeApplied:boolean|null;serviceFeePercentage:string|null;serviceFeeAmount:string;total:string;paidAmount:string;remainingBalance:string;canReceive:boolean;activeShiftId:string|null;payments:Payment[];items:(Item & {unitPrice:string;validTotalPrice:string;totalPrice:string})[]};
export type Table={tableId:string;label:string;capacity:number;state:string;orderId:string|null;number:string|null};
export type Product={id:string;categoryId:string;name:string;type:"SIMPLE"|"PIZZA";price?:string;destination:string};
export type Line={pizza?:import("./pizza").Choice;composition?:import("./pizza").Composition;productId:string;name:string;expectedUnitPrice:string;quantity:number;notes?:string};
export type Intent={key:string;path:string;body:string};
export type Receipt=Payment & {number:string};
export type Payment={paymentId:string;shiftId:string|null;changeAmount:string;appliedAmount:string;receivedAmount:string;method:string;confirmedAt:string};
export const methods:Record<string,string>={CASH:"Dinheiro",PIX:"Pix",CREDIT_CARD:"Cartão de crédito",DEBIT_CARD:"Cartão de débito"};
export const labels:Record<string,string>={REQUESTED:"Solicitado",APPROVED:"Aprovado",REJECTED:"Rejeitado",OPEN:"Aberta",CLOSING:"Fechando",CLOSED:"Paga",CANCELLED:"Encerrada",
  PENDING:"Na fila",IN_PROGRESS:"Em preparo",READY:"Pronto",DELIVERED:"Entregue",FREE:"Livre",OCCUPIED:"Ocupada"};
export const identify=(order:Ticket)=>(order.tableLabel?"Mesa "+order.tableLabel:"Balcão · "+order.customerLabel)+" · Nº "+order.number;
export const money=(value:string)=>"R$ "+localized(value);
export function estimate(lines:Line[]) {
  const cents=lines.reduce((sum,line)=>sum+(line.quantity>0
    ? BigInt(line.expectedUnitPrice.replace(".",""))*BigInt(line.quantity)
    : BigInt(0)),BigInt(0));
  const value=String(cents).padStart(3,"0");
  return money(value.slice(0,-2)+"."+value.slice(-2));
}

export function save(key:string,value?:unknown) {
  try {
    if (value===undefined) sessionStorage.removeItem(key);
    else sessionStorage.setItem(key,JSON.stringify(value));
    return true;
  } catch { return false; }
}

export function restore<T>(key:string):T|undefined {
  try { return JSON.parse(sessionStorage.getItem(key)??"null")??undefined; }
  catch { return undefined; }
}

export function localKeys(prefix:string) {
  try { return Object.keys(sessionStorage).filter(key=>key.startsWith(prefix)); }
  catch { return []; }
}
