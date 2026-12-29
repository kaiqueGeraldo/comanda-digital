import { expect,it } from "vitest";
import { cents,decimal,divide,fee,inputAmount } from "../src/operations/settlement";
import { operationBody,operationResult } from "../src/operation-contracts";

it("divide em até dois intervalos e conserva centavos",()=>{
  expect(divide(10000n,"3")).toEqual([{from:1n,to:1n,value:3334n},{from:2n,to:3n,value:3333n}]);
  for(const n of ["1","3","999999999999999999999999999"]) for(const base of [2n,10000n,199999999999999999998n]){
    const groups=divide(base,n);
    expect(groups.length).toBeLessThanOrEqual(2);
    expect(groups[0].value-groups.at(-1)!.value).toBeLessThanOrEqual(1n);
    expect(groups.reduce((sum,g)=>sum+g.value*(g.to-g.from+1n),0n)).toBe(base);
  }
  for(const n of ["0","1.5","-1"]) expect(divide(2n,n)).toEqual([]);
});
it("converte reais e calcula serviço em centavos",()=>{
  expect(["12","12,5","1.234,50","01.12","1,000"].map(v=>inputAmount(v))).toEqual(["12.00","12.50","1234.50",undefined,undefined]);
  const max=cents("999999999999999999.99");
  expect(fee(max,"0.00")).toBe(0n);
  expect(fee(5n,"10.00")).toBe(1n);
  expect(decimal(max+fee(max,"100.00"))).toBe("1999999999999999999.98");
});
it("separa esperado de contagem e restringe o replay legado",()=>{
  const zero="0.00";
  const all={CASH:zero,PIX:zero,CREDIT_CARD:zero,DEBIT_CARD:zero};
  const close=(expected:object,counted:object)=>operationBody("close",{version:0,countedAmounts:{...all,...counted},
    expectedTotals:{paymentCount:0,movementCount:1,depositAmount:zero,withdrawalAmount:"1.00",cashAppliedAmount:zero,
      expectedAmounts:{...all,...expected}}});
  expect(close({CASH:"-1.00"},{})).toBe(true);
  for(const bad of [{CASH:"-0.00"},{PIX:"-1.00"},{CASH:"9".repeat(30)+".00"}]) expect(()=>close(bad,{})).toThrow();
  for(const bad of [{CASH:"-1.00"},{PIX:"9".repeat(29)+".00"}]) expect(()=>close({},bad)).toThrow();
  const id=crypto.randomUUID();
  const receipt={orderId:id,number:"123456789",status:"CLOSED",version:1,paymentId:id,paymentStatus:"CONFIRMED",
    method:"PIX",receivedAmount:"1.00",appliedAmount:"1.00",changeAmount:zero,confirmedAt:new Date().toISOString()};
  expect(operationResult("payments",receipt,201,true)).toEqual(receipt);
  expect(()=>operationResult("payments",receipt,201,false)).toThrow();
});
