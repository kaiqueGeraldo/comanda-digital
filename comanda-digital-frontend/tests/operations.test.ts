import { afterEach,beforeEach,it,vi,expect } from "vitest";
import { NextRequest } from "next/server";
import { POST } from "../src/app/api/[...path]/route";
import { operationResult } from "../src/operation-contracts";
import { estimate } from "../src/operations/model";
import { proxy } from "../src/proxy";

const api=vi.fn(), origin="http://localhost:3100", id="550e8400-e29b-41d4-a716-446655440000";
const root="/orders/"+id;
const payment={method:"CASH",receivedAmount:"12.00",version:0};
const batch={version:0,items:[{productId:id,quantity:1,expectedUnitPrice:"12.00"}]};
beforeEach(()=>{
  vi.stubEnv("API_URL","http://api");
  vi.stubEnv("APP_ORIGIN",origin);
  vi.stubGlobal("fetch",api.mockReset());
});
afterEach(()=>{vi.unstubAllGlobals();vi.unstubAllEnvs();});
function request(path:string,body?:string,key=id,source=origin,type="application/json",method=body?"POST":"GET") {
  return POST(new NextRequest(origin+"/api"+path,{method,body,headers:{origin:source,cookie:"cd_session=test",
    Authorization:"Bearer forged","X-Tenant-Id":id,"Content-Type":type,...(key?{"Idempotency-Key":key}:{})}}));
}

it("protege os cinco caminhos de turno antes de encaminhar ao Spring",async()=>{
  const shifts="/cash-register/shifts",shift=shifts+"/"+id;
  const zero="0.00",amounts={CASH:zero,PIX:zero,CREDIT_CARD:zero,DEBIT_CARD:zero};
  const expectedTotals={paymentCount:0,movementCount:0,depositAmount:zero,withdrawalAmount:zero,
    cashAppliedAmount:zero,expectedAmounts:amounts};
  const posts:[string,object][]=[[shifts,{openingFloat:zero}],
    [shift+"/movements",{type:"DEPOSIT",amount:"1.00",reason:"Reserva"}],
    [shift+"/close",{version:0,expectedTotals,countedAmounts:amounts}]];
  for(const [path,input] of posts) {
    const body=JSON.stringify(input);
    expect((await request(path)).status).toBe(405);
    expect((await request(path,body,id,"https://outra.example")).status).toBe(403);
    for(const key of ["",id+","+id,"inválida"]) expect((await request(path,body,key)).status).toBe(400);
    expect((await request(path,body,id,origin,"text/plain")).status).toBe(415);
    expect((await request(path,body.padEnd(131073))).status).toBe(413);
  }
  for(const path of [shift,shifts+"/current"]) {
    expect((await request(path,"{}")).status).toBe(405);
    expect((await request(path+"?tenantId="+id)).status).toBe(400);
  }
  for(const path of [shifts+"/invalid",shifts+"/current/close",shift+"/extra"])
    expect((await request(path)).status).toBe(404);
  expect(api).not.toHaveBeenCalled();
  api.mockImplementation(async()=>Response.json({code:"NOT_FOUND",message:"privado"},{status:404}));
  for(const [path,input] of posts) {
    const body=JSON.stringify(input);
    const response=await request(path,body);
    expect(response.status).toBe(404);
    expect(await response.text()).not.toContain("privado");
    expect(api).toHaveBeenLastCalledWith("http://api"+path,expect.objectContaining({body,method:"POST",
      headers:expect.objectContaining({"Idempotency-Key":id})}));
  }
  expect((await request(shift)).status).toBe(404);
  api.mockResolvedValueOnce(Response.json({shift:null,lastClosedShiftId:null}));
  expect((await request(shifts+"/current")).status).toBe(200);
});

it("preserva o conflito definitivo de mesa ocupada na transferência",async()=>{
  api.mockResolvedValueOnce(Response.json({code:"TABLE_IN_USE",message:"interno"},{status:409}));
  const response=await request(root+"/transfers",JSON.stringify({
    version:1,fromTableId:id,toTableId:crypto.randomUUID(),expectedFromLabel:"01",expectedToLabel:"12",
  }));
  expect(response.status).toBe(409);
  expect(await response.json()).toEqual({code:"TABLE_IN_USE",message:"Esta mesa já possui uma comanda aberta."});
});

it("distingue a abertura da desativação de uma mesa ocupada",async()=>{
  api.mockImplementation(async()=>Response.json({code:"TABLE_IN_USE",message:"interno"},{status:409}));
  const open=await request("/orders",JSON.stringify({serviceType:"TABLE",tableId:id}));
  const disable=await request("/store/tables/"+id+"/status",JSON.stringify({active:false,version:0}),id,origin,"application/json","PATCH");
  expect(open.status).toBe(409);
  expect(disable.status).toBe(409);
  expect(await open.json()).toEqual({code:"TABLE_IN_USE",message:"Esta mesa já possui uma comanda aberta."});
  expect(await disable.json()).toEqual({code:"TABLE_IN_USE",message:"Encerre a comanda antes de desativar a mesa."});
});

it("valida chave, mídia, tamanho, origem, rota e filtros antes do upstream",async()=>{
  const body=JSON.stringify(batch), path=root+"/batches";
  for(const key of ["",id+","+id,"1-1-1-1-1",id+"a"]) expect((await request(path,body,key)).status).toBe(400);
  expect((await request(path,body,id,"")).status).toBe(403);
  expect((await request(path,body,id,origin,"text/plain")).status).toBe(415);
  expect((await request(path,body+" ".repeat(131072))).status).toBe(413);
  expect((await request(path)).status).toBe(405);
  expect((await request(path+"%2f",body)).status).toBe(404);
  for(const query of ["ids=","ids="+id+","+id.toUpperCase(),"ids=invalid","page=0&page=1","tenantId="+id,
    "ids="+Array.from({length:51},()=>crypto.randomUUID()).join(",")])
    expect((await request("/orders/products?"+query)).status).toBe(400);
  for(const extra of [{overrideReason:"x"},{overridePendingProduction:true},{overridePendingProduction:false},
    {overrideReason:"x",overridePendingProduction:false},{overrideReason:" ",overridePendingProduction:true},
    {overrideReason:null,overridePendingProduction:true},{tenantId:id},{version:0.1},{receivedAmount:12},{receivedAmount:"12.000"}])
    expect((await request(root+"/payments",JSON.stringify({...payment,...extra}))).status).toBe(400);
  expect(api).not.toHaveBeenCalled();
});

it("preserva texto, inclusive duplicatas decididas pelo Spring, e encaminha somente a chave e os cabeçalhos do servidor",async()=>{
  const body=JSON.stringify(batch).replace('"quantity":1','"quantity":1,"quantity":2').padEnd(131072);
  api.mockResolvedValueOnce(Response.json({code:"VALIDATION_ERROR",message:"private",fields:{secret:"private"}},{status:400}));
  const result=await request(root+"/batches",body);
  expect(result.status).toBe(400);
  expect(result.headers.get("Cache-Control")).toContain("no-store");
  expect(result.headers.has("set-cookie")).toBe(false);
  expect(await result.text()).not.toMatch(/private|secret/);
  expect(api.mock.calls[0][1].body).toBe(body);
  expect(api.mock.calls[0][1].headers).toEqual({"Idempotency-Key":id,Authorization:"Bearer test","Content-Type":"application/json"});
});

it("rejeita cartão com campos financeiros e soma centavos acima do limite seguro de number",()=>{
  const row={orderId:id,serviceType:"TABLE",tableLabel:"1",customerLabel:null,number:"123456789",batchId:id,itemId:id,
    itemType:"SIMPLE",productName:"Pão",quantity:1,notes:null,sentAt:"2026",startedAt:null,readyAt:null,destination:"BAR",productionStatus:"PENDING",
    version:0,price:"6.00",subtotal:"6.00",payment:"PIX",status:"OPEN"};
  expect(()=>operationResult("kitchen",{items:[row],page:0,size:1,totalElements:1},200)).toThrow();
  expect(estimate([{productId:id,quantity:999,name:"A",expectedUnitPrice:"999999999999.99"}])).toBe("R$ 998.999.999.999.990,01");
});

it.each(["ADMIN","OWNER","MANAGER","WAITER","KITCHEN","CASHIER"])("proxy verifica %s antes do streaming",async role=>{
  for(const [page,who] of Object.entries({gestao:"",salao:"WAITER",cozinha:"KITCHEN",caixa:"CASHIER"})) {
    api.mockResolvedValueOnce(Response.json({role,mustChangePassword:false}));
    const result=await proxy(new NextRequest(origin+"/"+page+"/sub",{headers:{cookie:"cd_session=test"}}));
    expect(result.status).toBe(["OWNER","MANAGER",who].includes(role)?200:403);
    if(result.status===403){
      expect(result.headers.get("cache-control")).toBe("private, no-store");
      expect(await result.text()).toContain("Acesso negado");
    }
  }
});

it("CD-008 valida UUID v4 RFC, motivos, tamanho e projeções fechadas",async()=>{
  const target=crypto.randomUUID();
  const paths:[string,object][]=[
    [root+"/transfers",{version:1,fromTableId:id,toTableId:target,expectedFromLabel:"01",expectedToLabel:"12",reason:"Erro"}],
    ["/orders/items/"+id+"/cancellations",{orderId:id,orderVersion:1,itemVersion:0,quantity:1,reason:"Erro",deliveredException:false}],
    ["/cancellations/"+id+"/decision",{orderId:id,itemId:target,orderVersion:2,itemVersion:1,version:0,decision:"REJECT",decisionReason:"Erro"}],
  ];
  for(const [path,input] of paths){
    const body=JSON.stringify(input);
    for(const key of [id.replace("-41","-11"),id.replace("-a7","-07")]) expect((await request(path,body,key)).status).toBe(400);
    for(const bad of [" Erro","Erro ","x\\ny"]) expect((await request(path,body.replace("Erro",bad))).status).toBe(400);
    expect((await request(path,body.padEnd(131073))).status).toBe(413);
    expect((await request(path,body,id,"https://externo.test")).status).toBe(403);
    api.mockResolvedValueOnce(Response.json({code:"CANCELLATION_PENDING"},{status:409}));
    expect((await request(path,body.padEnd(131072))).status).toBe(409);
  }
  for(const query of ["bucket=X","bucket=PENDING&bucket=HISTORY","tenantId="+id])
    expect((await request("/cancellations?"+query)).status).toBe(400);
  api.mockResolvedValueOnce(Response.json({page:0,size:20,totalElements:1,items:[{reason:"privado"}]}));
  expect((await request("/cancellations")).status).toBe(503);
});
