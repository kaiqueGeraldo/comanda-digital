import {canonical} from "./operation-contracts";

type Reader<T>=(value:unknown)=>T;
function requireValid(ok:unknown):asserts ok { if(!ok) throw new Error("Invalid report"); }
function object<S extends Record<string,Reader<unknown>>>(shape:S) {
  return (value:unknown)=>{
    requireValid(value && typeof value==="object" && !Array.isArray(value));
    return Object.fromEntries(Object.entries(shape).map(([k,parse])=>[k,parse((value as Record<string,unknown>)[k])])) as {[K in keyof S]:ReturnType<S[K]>};
  };
}
function array<T>(read:Reader<T>) {
  return (v:unknown)=>{requireValid(Array.isArray(v));return v.map(read);};
}
const nullable=<T,>(read:Reader<T>)=>(v:unknown)=>v===null?null:read(v);
const string=(v:unknown)=>{requireValid(typeof v==="string"&&v.trim());return v;};
const matches=(pattern:RegExp)=>(v:unknown)=>{const s=string(v);requireValid(pattern.test(s));return s;};
const integer=(v:unknown)=>{requireValid(typeof v==="number"&&Number.isSafeInteger(v)&&v>=0);return v;};
const flag=(v:unknown)=>{requireValid(typeof v==="boolean");return v;};
const amount=matches(/^(0|[1-9]\d*)\.\d{2}$/);
const signed=matches(/^(?!-0\.00$)-?(0|[1-9]\d*)\.\d{2}$/);
const id=matches(canonical), number=matches(/^\d{9}$/);
const day=(v:unknown)=>{
  const s=matches(/^(?!0000)\d{4}-\d\d-\d\d$/)(v);
  requireValid(new Date(s).toISOString().slice(0,10)===s);
  return s;
};
const instant=(v:unknown)=>{
  const s=matches(/^\d{4}-\d\d-\d\dT(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\d(?:\.\d{1,9})?Z$/)(v);
  day(s.slice(0,10));return s;
};
const timezone=(v:unknown)=>{const s=string(v);requireValid(s.includes("/"));new Intl.DateTimeFormat("pt-BR",{timeZone:s});return s;};
const period=matches(/^(DAY|WEEK|MONTH|YEAR)$/);
const status=matches(/^(CLOSED|CANCELLED)$/),serviceType=matches(/^(TABLE|COUNTER)$/);
const readContext=object({period,date:day,today:day,startDate:day,endDateExclusive:day,queriedAt:instant,timezone,
  businessDayStart:matches(/^(?:[01]\d|2[0-3]):[0-5]\d$/)});
const context=(v:unknown)=>{
  const c=readContext(v);
  requireValid(c.startDate<=c.date&&c.date<c.endDateExclusive);
  return c;
};
const names=["CASH","PIX","CREDIT_CARD","DEBIT_CARD"];
function ordered<T extends {method:string}>(read:Reader<T>) {
  return (v:unknown)=>{
    const items=array(read)(v);
    requireValid(items.length===4&&items.every((m,i)=>m.method===names[i]));
    return items;
  };
}
const methods=ordered(object({method:string,paymentCount:integer,appliedAmount:amount}));
const movements=object({depositAmount:amount,withdrawalAmount:amount});
const summary=object({context,
  sales:object({closedCount:integer,tableCount:integer,counterCount:integer,subtotal:amount,serviceFeeAmount:amount,total:amount,averageTicket:amount}),
  receipts:object({paymentCount:integer,appliedAmount:amount,methods}),movements,
  cancellations:object({approvedCount:integer,distinctItemCount:integer,cancelledQuantity:integer,cancelledAmount:amount,
    deliveredExceptionCount:integer,rejectedCount:integer,cancelledOrderCount:integer}),
  undated:object({hasClosedOrders:flag,hasCancelledOrders:flag,hasConfirmedPayments:flag,hasDecisions:flag})});
const product=object({productId:id,productName:string,itemType:matches(/^(SIMPLE|PIZZA)$/),currentCategoryName:string,validQuantity:integer,revenue:amount});
const order=(v:unknown)=>{
  const row=object({orderId:id,number,serviceType,tableLabel:nullable(string),customerLabel:nullable(string),
    closedOperationalDate:day,closedAt:instant,status,subtotal:amount,serviceFeeAmount:amount,total:amount})(v);
  requireValid((row.serviceType==="TABLE")===(row.tableLabel!==null)&&(row.customerLabel===null)===(row.tableLabel!==null));
  return row;
};
const decision=object({requestId:id,orderId:id,number,productName:string,quantity:integer,status:matches(/^(APPROVED|REJECTED)$/),
  deliveredException:flag,cancelledAmount:amount,requestedAt:instant,requestedByName:string,decidedOperationalDate:day,decidedAt:instant,decidedByName:string});
const line=object({method:string,expectedAmount:signed,countedAmount:amount,differenceAmount:signed});
const shift=(v:unknown)=>{
  const row=object({shiftId:id,operationalDate:day,status:matches(/^(OPEN|CLOSED)$/),openedAt:instant,openedByName:string,
    closedAt:nullable(instant),closedByName:nullable(string),openingFloat:amount,methods,movements,reconciliation:array(line)})(v);
  const closed=row.status==="CLOSED";
  requireValid(closed===(row.closedAt!==null)&&closed===(row.closedByName!==null));
  if(closed) ordered(line)(row.reconciliation).slice(1).forEach(l=>amount(l.expectedAmount));
  else requireValid(!row.reconciliation.length);
  return row;
};
function list<T>(read:Reader<T>) {
  return (v:unknown)=>{
    const page=object({context,items:array(read),page:integer,size:integer,totalElements:integer})(v);
    requireValid(page.size>=1&&page.size<=100&&page.page<=21474836&&page.items.length<=page.size);
    return page;
  };
}
export const reports={summary,products:list(product),orders:list(order),cancellations:list(decision),shifts:list(shift)};
export type View=keyof typeof reports;
export type Summary=ReturnType<typeof summary>;
export type Page=ReturnType<(typeof reports)[Exclude<View,"summary">]>;
export type Context=Summary["context"];

export function reportQuery(view:View,search:string) {
  const rules=new Map<string,Reader<unknown>>([["period",period],["date",day]]);
  if(view!=="summary") {
    rules.set("size",v=>requireValid(/^\d+$/.test(string(v))&&Number(v)>=1&&Number(v)<=100));
    rules.set("page",v=>requireValid(/^\d+$/.test(string(v))&&Number(v)<=21474836));
  }
  if(view==="orders"){rules.set("status",status);rules.set("serviceType",serviceType);}
  const params=new URLSearchParams();
  try {
    if(search) for(const pair of search.slice(1).split("&")) {
      const parts=pair.split("=").map(decodeURIComponent);
      requireValid(parts.length===2);
      const [key,value]=parts;
      const rule=rules.get(key);
      requireValid(rule);
      rule(value); rules.delete(key); params.set(key,value);
    }
    const date=params.get("date"),p=params.get("period");
    if(date&&date.startsWith("9999-")){
      requireValid(p!=="YEAR"&&!(p==="MONTH"&&date.startsWith("9999-12"))&&
        (p==="WEEK"?date<"9999-12-27":date!=="9999-12-31"));
    }
    return params.size?"?"+params:"";
  } catch {return null;}
}
