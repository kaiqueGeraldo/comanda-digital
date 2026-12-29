import type { Resource } from "../../store-contracts";

export type Row = { version:number; id?:string; active?:boolean; name?:string; label?:string;
  role?:string; email?:string; capacity?:number; categoryId?:string; categoryName?:string; categoryActive?:boolean;
  type?:string;available?:boolean;kind?:string;maxFlavors?:number;prices?:{sizeId:string;price:string}[];
  price?:string; destination?:string; displayName?:string; timezone?:string; serviceFeePercentage?:string;
  allowWaiterCloseOrder?:boolean; businessDayStart?:string; pizzaPricingRule?:string };
export type Page = { items:Row[]; totalElements:number; page:number; size:number };
export type Action = { resource:Resource; row?:Row; status?:boolean };

export const names = { team:"integrante", categories:"categoria", products:"produto", tables:"mesa", settings:"configurações" };
export const roles: Record<string,string> = { OWNER:"Proprietário",MANAGER:"Gerente",WAITER:"Garçom",KITCHEN:"Cozinha",CASHIER:"Caixa" };
export const rules: Record<string,string> = { HIGHEST_PRICE:"Maior preço", AVERAGE_PRICE:"Preço médio" };
export const destinations: Record<string,string> = { KITCHEN:"Cozinha", BAR:"Bar" };

export function decimal(input: string) {
  if (!/^(?:[0-9]+|[0-9]{1,3}(?:\.[0-9]{3})+)(?:,[0-9]{1,2})?$/.test(input)) return null;
  const [whole,fraction=""] = input.split(",");
  return whole.replaceAll(".","").replace(/^0+(?=\d)/,"")+"."+fraction.padEnd(2,"0");
}

export function localized(value?: string) {
  if (!value) return "";
  const [whole,fraction] = value.split(".");
  return whole.replace(/\B(?=(\d{3})+(?!\d))/g,".")+","+fraction;
}
