import type { Line } from "./model";

export type Choice={sizeId:string;flavorIds:string[];crustId?:string;addonIds:string[];expectedPricingRule:string};
type Prices={name:string;prices:{sizeId:string;price:string}[]};
export type Configuration={productId:string;name:string;destination:string;
  sizes:{sizeId:string;name:string;maxFlavors:number}[];
  flavors:(Prices & {flavorId:string})[];
  options:(Prices & {optionId:string;kind:string})[]};
export type PizzaMenu={pizzaPricingRule:string;items:Configuration[]};
export type Composition={sizeName:string;pricingRule?:string;basePrice?:string;addonsPrice?:string;
  flavors:{name:string;fractionDenominator:number;price?:string}[];
  options:{name:string;kind:string;price?:string}[]};

export const fraction=["","Inteira","½","⅓","¼"];
const cents=(price:string)=>BigInt(price.replace(".",""));
export function quote(rule:string,flavors:string[],extras:string[]) {
  const n=BigInt(flavors.length), two=BigInt(2), values=flavors.map(cents);
  const sum=values.reduce((a,b)=>a+b);
  const base=rule==="HIGHEST_PRICE"?values.reduce((a,b)=>a>b?a:b):(two*sum+n)/(two*n);
  const unit=extras.reduce((a,b)=>a+cents(b),base).toString().padStart(3,"0");
  return unit.slice(0,-2)+"."+unit.slice(-2);
}

export function atSize(product:Configuration,sizeId:string) {
  const priced=<T extends Prices>(parts:T[])=>parts.flatMap(part=>{
    const cell=part.prices.find(p=>p.sizeId===sizeId);
    return cell?[{...part,price:cell.price}]:[];
  });
  return {size:product.sizes.find(s=>s.sizeId===sizeId),
    flavors:priced(product.flavors),options:priced(product.options)};
}
export function assemble(product:Configuration,choice:Choice,quantity:number,notes?:string):Line|undefined {
  const {size,flavors,options}=atSize(product,choice.sizeId);
  const n=choice.flavorIds.length;
  if (!size||!n||n>size.maxFlavors||choice.addonIds.length>20) return;
  const selected=choice.flavorIds.flatMap(id=>flavors.filter(f=>f.flavorId===id));
  const extras=[...(choice.crustId?[choice.crustId]:[]),...choice.addonIds];
  const toppings=extras.flatMap(id=>options.filter(o=>o.optionId===id&&o.kind===(id===choice.crustId?"CRUST":"ADDON")));
  if(selected.length!==n||extras.length!==toppings.length) return;
  return {name:product.name,productId:product.productId,quantity,notes,pizza:choice,
    expectedUnitPrice:quote(choice.expectedPricingRule,selected.map(f=>f.price),toppings.map(o=>o.price)),
    composition:{sizeName:size.name,pricingRule:choice.expectedPricingRule,
      flavors:selected.map(({name,price})=>({name,price,fractionDenominator:n})),
      options:toppings.map(({name,price,kind})=>({name,price,kind}))}};
}
