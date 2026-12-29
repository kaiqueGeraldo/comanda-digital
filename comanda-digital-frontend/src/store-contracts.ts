import { pagination, uuid } from "./contracts";

export type Resource = "team" | "tables" | "categories" | "products" | "settings";
type CatalogResource=Resource|"sizes"|"flavors"|"options";
const child=new RegExp("^/store/products/"+uuid+"/(sizes|flavors|options)(?:/("+uuid+")(/status)?)?$");
const pattern = new RegExp("^/store/(team|tables|categories|products)(?:/("+uuid+")(/status)?)?$");
const identifier = new RegExp("^"+uuid+"$");
export function storeRoute(path: string) {
  if (path === "/store/settings") return { resource:"settings" as const, collection:false, methods:["GET","PUT"] };
  const match = child.exec(path) ?? pattern.exec(path);
  if (!match) return;
  return { resource:match[1] as CatalogResource, collection:!match[2],
    methods:match[3] ? ["PATCH"] : match[2] ? ["GET","PUT"] : ["GET","POST"] };
}

export function storeQuery(resource: CatalogResource, params: URLSearchParams) {
  const query = new URLSearchParams(params);
  for (const field of ["active","categoryId"]) {
    const values = query.getAll(field);
    if (!values.length) continue;
    if (values.length !== 1 || (field === "active" ? !/^(true|false)$/.test(values[0])
      : resource !== "products" || !identifier.test(values[0]))) return null;
    query.delete(field);
  }
  return pagination(query) === null ? null : params.size ? "?"+params.toString() : "";
}

type Rule = (value: unknown) => boolean;
type Rules = Record<string, Rule>;
const string: Rule = v => typeof v === "string";
const bool: Rule = v => typeof v === "boolean";
const integer: Rule = v => typeof v === "number" && Number.isSafeInteger(v) && v >= 0;
const id: Rule = v => typeof v === "string" && identifier.test(v);
const matches = (regex: RegExp): Rule => v => typeof v === "string" && regex.test(v);
const status = { active:bool, version:integer };
const fields: Record<CatalogResource,Rules> = {
  sizes:{ name:string,maxFlavors:v=>integer(v)&&Number(v)>=1&&Number(v)<=4 },
  flavors:{ name:string,prices:Array.isArray },
  options:{ name:string,prices:Array.isArray,kind:matches(/^(CRUST|ADDON)$/) },
  team:{ name:string, email:string, role:matches(/^(ADMIN|OWNER|MANAGER|WAITER|CASHIER|KITCHEN)$/) },
  tables:{ label:string, capacity:v => integer(v) && Number(v)>0 && Number(v)<=2147483647 },
  categories:{ name:string },
  products:{ name:string, categoryId:id, destination:matches(/^(BAR|KITCHEN)$/),
    price:matches(/^(?!0\.00$)(0|[1-9]\d{0,11})\.\d{2}$/) },
  settings:{ serviceFeePercentage:matches(/^(100\.00|(0|[1-9]\d?)\.\d{2})$/),
    pizzaPricingRule:matches(/^(HIGHEST_PRICE|AVERAGE_PRICE)$/), allowWaiterCloseOrder:bool,
    businessDayStart:matches(/^([01]\d|2[0-3]):[0-5]\d$/) },
};

export function project(data: unknown, rules: Rules) {
  if (!data || typeof data !== "object" || Array.isArray(data)) throw new Error();
  const row = data as Record<string, unknown>;
  return Object.fromEntries(Object.entries(rules).map(([key,test]) => {
    if (!Object.hasOwn(row,key) || !test(row[key])) throw new Error();
    return [key,row[key]];
  }));
}

function grid(resource:CatalogResource,method:string):Rule {
  return values=>{
    const sizes=new Set<string>();
    return Array.isArray(values)&&(method==="GET"||values.length<=100)&&values.every(cell=>{
      if(!cell||typeof cell!=="object"||Object.keys(cell).length!==2||!id(cell.sizeId)) return false;
      const key=cell.sizeId.toLowerCase();
      if(sizes.has(key)) return false;
      sizes.add(key);
      return method==="PUT"&&cell.unavailable===true ||
        fields.products.price(cell.price) || resource==="options"&&cell.price==="0.00";
    });
  };
}

export function validStoreBody(resource: CatalogResource, method: string, data: unknown) {
  const rules: Rules = method === "PATCH" ? status : { ...fields[resource],
    ...(method === "PUT" ? { version:integer } : resource === "team" ? { temporaryPassword:string } : {}) };
  const row=data as Record<string,unknown>;
  if(method!=="PATCH"){
    if(resource==="products"){
      if(method==="POST" && Object.hasOwn(row,"type")) rules.type=matches(/^(SIMPLE|PIZZA)$/);
      if(method==="PUT"?!Object.hasOwn(row,"price"):row.type==="PIZZA") delete rules.price;
    }
    if(resource==="options"&&method==="PUT") delete rules.kind;
    if("prices" in rules) rules.prices=grid(resource,method);
  }
  const projected = project(data,rules);
  return Object.keys(data as object).length === Object.keys(projected).length;
}

export async function validatedBody(request: Request, validate: (data:unknown) => boolean, limit=16384, excess=()=>{}) {
  if (Number(request.headers.get("content-length")) > limit) excess();
  if (Number(request.headers.get("content-length")) > limit || !request.body) return null;
  const reader = request.body.getReader();
  const decoder = new TextDecoder("utf-8",{fatal:true});
  let bytes = 0, raw = "";
  try {
    for (;;) {
      const {value,done} = await reader.read();
      if (done) break;
      bytes += value.byteLength;
      if (bytes > limit) { excess(); await reader.cancel(); return null; }
      raw += decoder.decode(value,{stream:true});
    }
    raw += decoder.decode();
    // Jackson decide duplicatas e forma lexical dos inteiros sem reserialização.
    return validate(JSON.parse(raw)) ? raw : null;
  } catch { return null; }
  finally { reader.releaseLock(); }
}

export function storeResult(resource: CatalogResource, list: boolean, data: unknown) {
  if (resource === "settings") return project(data,{...fields.settings,displayName:string,timezone:string,version:integer});
  const rules: Rules = { id,...status,...fields[resource] };
  if (resource !== "team") Object.assign(rules,{createdAt:string,updatedAt:string});
  if (resource === "products") Object.assign(rules,{categoryName:string,categoryActive:bool,available:bool,type:matches(/^(SIMPLE|PIZZA)$/)});
  if (["sizes","flavors","options"].includes(resource)) rules.productId=id;
  if ("prices" in rules) rules.prices=grid(resource,"GET");
  function result(row:unknown){
    const shape={...rules};
    if(resource==="products"&&(row as {type:string}).type==="PIZZA"){
      if(Object.hasOwn(row as object,"price")) throw new Error();
      delete shape.price;
    }
    return project(row,shape);
  }
  if (!list) return result(data);
  const {items,page,size,totalElements} = project(data,{items:Array.isArray,page:integer,size:integer,totalElements:integer});
  if (!Array.isArray(items) || Number(size)<1 || Number(size)>100 || items.length>Number(size)) throw new Error();
  return {items:items.map(result),page,size,totalElements};
}
