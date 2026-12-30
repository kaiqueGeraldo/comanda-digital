import { readFileSync } from "node:fs";
import { expect,it } from "vitest";
import { assemble,quote } from "../src/operations/pizza";
import { operationBody,operationQuery,operationResult } from "../src/operation-contracts";
import { validatedBody,validStoreBody,storeRoute } from "../src/store-contracts";

const cases=readFileSync("../comanda-digital-backend/src/test/resources/pizza.csv","utf8").trim().split(/\r?\n/);
it.each(cases)("centavos exatos %s",row=>{
  const [rule,flavors,extras,count,unit,total]=row.split(",");
  const value=quote(rule,flavors.split(" "),extras?extras.split(" "):[]);
  expect(value).toBe(unit);
  expect(BigInt(value.replace(".",""))*BigInt(count)).toBe(BigInt(total.replace(".","")));
});
const id=crypto.randomUUID(),other=crypto.randomUUID();
const choice={sizeId:id,flavorIds:[id,other],addonIds:[],expectedPricingRule:"AVERAGE_PRICE"};
it("revisa a regra mesmo em empate e bloqueia o novo limite",()=>{
  const product={productId:id,name:"Pizza",destination:"KITCHEN",sizes:[{sizeId:id,name:"M",maxFlavors:2}],
    flavors:[id,other].map(flavorId=>({flavorId,name:"A",prices:[{sizeId:id,price:"1.00"}]})),options:[]};
  expect(assemble(product,choice,1)?.pizza?.expectedPricingRule).toBe("AVERAGE_PRICE");
  product.sizes[0].maxFlavors=1;
  expect(assemble(product,choice,1)).toBeUndefined();
});
it("fecha a consulta de configuração e a seleção",async()=>{
  for(const query of ["","page=1","ids="+id+"&size=1","ids="+id+"&ids="+other])
    expect(operationQuery("pizzas",new URLSearchParams(query))).toBeNull();
  const batch=(pizza:object)=>operationBody("batches",{version:0,items:[{productId:id,quantity:999,expectedUnitPrice:"21999999999999.78",pizza}]});
  expect(batch(choice)).toBe(true);
  for(const extra of [{addonIds:["1-2-3-4-5"]},{flavorIds:[id,id.toUpperCase()]},{addonIds:[other],crustId:other},{fractions:[]}])
    expect(await validatedBody(new Request("http://localhost",{method:"POST",body:JSON.stringify({...choice,...extra})}),
      data=>batch(data as object))).toBeNull();
});
it("permite preço opcional no PUT e grade parcial tipada",()=>{
  const edit={version:0,categoryId:id,name:"Pizza",destination:"BAR"};
  expect(validStoreBody("products","PUT",edit)).toBe(true);
  expect(validStoreBody("products","PUT",{...edit,type:"SIMPLE",price:"1.00"})).toBe(false);
  expect(storeRoute("/store/products/"+id+"/flavors/"+other+"/status")?.methods).toEqual(["PATCH"]);
  expect(validStoreBody("flavors","PUT",{version:1,name:"A",prices:[{sizeId:id,unavailable:true}]})).toBe(true);
  expect(()=>validStoreBody("flavors","POST",{name:"A",prices:[{sizeId:id,price:"0.00"}]})).toThrow();
});
it("rejeita valores aninhados no KDS e em Prontos",()=>{
  const flavor={name:"A",fractionNumerator:1,fractionDenominator:1};
  const row={orderId:id,serviceType:"TABLE",tableLabel:"1",customerLabel:null,number:"123456789",batchId:id,itemId:id,
    validQuantity:1,cancelledQuantity:0,pendingCancellation:null,itemType:"PIZZA",productName:"Pizza",quantity:1,notes:null,sentAt:"2026",startedAt:null,readyAt:null,
    destination:"BAR",productionStatus:"PENDING",version:0,pizza:{sizeName:"G",flavors:[flavor],options:[]}};
  const data={items:[row],page:0,size:1,totalElements:1};
  for(const name of ["kitchen","ready-items"]) {
    expect(operationResult(name,data,200)).toEqual(data);
    expect(()=>operationResult(name,{...data,items:[{...row,pizza:{...row.pizza,flavors:[{...flavor,price:"1.00"}]}}]},200)).toThrow();
  }
});
