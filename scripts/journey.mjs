import {api,secret,login,change,provision} from './lab.mjs'
import assert from 'node:assert/strict'
export const shifts='/cash-register/shifts'
export let command=(token,path,data,key=secret(),status)=>api(path,token,data,key,'POST',status)
export async function seed(admin,slug){
 const password=secret()
 const owner=await provision(slug,admin,password)
 const store={slug,password,owner}
 const create=(path,data)=>api('/store/'+path,owner,data)
 for(const role of ['MANAGER','WAITER','SECOND','CASHIER','KITCHEN']){
  const email=role.toLowerCase()+slug+'@example.test',temporaryPassword=secret()
  await create('team',{name:role,role:role==='SECOND'?'WAITER':role,email,temporaryPassword})
  store[role]=await change(email,temporaryPassword,password)
 }
 store.tables=[]
 for(const label of ['01','02','03'])store.tables.push((await create('tables',{label,capacity:4})).id)
 const categoryId=(await create('categories',{name:'Menu'})).id
 store.drink=(await create('products',{name:'Suco',price:'6.00',destination:'BAR',categoryId})).id
 const productId=(await create('products',{name:'Pizza',type:'PIZZA',destination:'KITCHEN',categoryId})).id
 const add=(path,body)=>create('products/'+productId+'/'+path,body)
 const sizeId=(await add('sizes',{name:'Grande',maxFlavors:2})).id
 const part=async(name,price,kind)=>(await add(kind?'options':'flavors',{name,kind,prices:[{sizeId,price}]})).id
 const flavorIds=[await part('Queijo','50.00'),await part('Tomate','60.00')]
 const crustId=await part('Borda','8.00','CRUST'),addonIds=[await part('Bacon','4.00','ADDON')]
 store.pizza={productId,quantity:1,expectedUnitPrice:'72.00',pizza:{sizeId,flavorIds,crustId,addonIds,expectedPricingRule:'HIGHEST_PRICE'}}
 return store
}
export async function close(token,id,cash){
 const path=shifts+'/'+id
 const {totals}=await api(path,token)
 return command(token,path+'/close',{version:0,expectedTotals:totals,countedAmounts:{...totals.expectedAmounts,CASH:cash}})
}
export async function begin(s,dr=false,cut){
 const {owner,WAITER:w,SECOND:b,CASHIER:c,MANAGER:m,KITCHEN:k,tables,pizza,drink}=s
 if(cut)await api('/store/settings',owner,{version:0,serviceFeePercentage:'10.00',pizzaPricingRule:'HIGHEST_PRICE',
  allowWaiterCloseOrder:false,businessDayStart:cut.time},null,'PUT')
 const open=async openingFloat=>(await command(c,shifts,{openingFloat})).shiftId
 if(dr)await close(c,await open('0.00'),'0.00')
 const shiftId=s.shiftId=await open('100.00')
 await command(c,shifts,{openingFloat:'100.00'},secret(),409)
 const order=async i=>'/orders/'+(await command(i===1?b:w,'/orders',i<2?{serviceType:'TABLE',tableId:tables[i]}:{serviceType:'COUNTER',customerLabel:s.slug})).orderId
 const root=s.root=await order(0),empty=await order(1),counter=await order(2)
 const line={productId:drink,expectedUnitPrice:'6.00',quantity:3}
 const {itemIds:[item,pie]}=await command(w,root+'/batches',{items:[line,pizza],version:0})
 const settings={serviceFeePercentage:'10.00',businessDayStart:cut?.time??'05:00',allowWaiterCloseOrder:false,pizzaPricingRule:'AVERAGE_PRICE',version:cut?1:0}
 await api('/store/settings',owner,settings,null,'PUT')
 await command(w,counter+'/batches',{items:[pizza],version:0},secret(),409)
 const average={...pizza,expectedUnitPrice:'67.00',pizza:{...pizza.pizza,expectedPricingRule:'AVERAGE_PRICE'}}
 const {itemIds:[takeout]}=await command(w,counter+'/batches',{items:[average],version:0})
 await command(w,root+'/transfers',{version:1,fromTableId:tables[0],toTableId:tables[2],expectedFromLabel:'01',expectedToLabel:'03'})
 await command(b,empty+'/cancel',{version:0,reason:'Duplicada'})
 const request=async(path,itemId,orderVersion,itemVersion,deliveredException=false)=>
  command(deliveredException?m:w,'/orders/items/'+itemId+'/cancellations',{orderId:path.slice(8),quantity:1,reason:'Troca',orderVersion,itemVersion,deliveredException})
 for(const version of [2,4]){
  const {request:r}=await request(root,item,version,version-2)
  await command(m,'/cancellations/'+r.requestId+'/decision',{orderId:root.slice(8),itemId:item,orderVersion:version+1,itemVersion:version-1,version:0,
   ...(version===2?{decision:'REJECT',decisionReason:'Manter'}:{decision:'APPROVE'})})
 }
 async function deliver(id,version){
  for(const productionStatus of ['IN_PROGRESS','READY'])await command(k,'/kitchen/items/'+id+'/advance',{productionStatus,version:version++})
  await command(w,'/orders/items/'+id+'/deliver',{version})
 }
 await deliver(item,4)
 await deliver(pie,0)
 await request(root,item,6,7,true)
 await command(c,counter+'/payments',{shiftId,version:1,method:'CREDIT_CARD',receivedAmount:'67.00',applyServiceFee:false,expectedServiceFeePercentage:'10.00'})
 await deliver(takeout,0)
 await command(c,shifts+'/'+shiftId+'/movements',{type:'DEPOSIT',amount:'20.00',reason:'Fundo'})
 if(dr){
  const pending=await order(1)
  const {itemIds:[id]}=await command(w,pending+'/batches',{items:[{...line,quantity:1}],version:0})
  const {request:r}=await request(pending,id,1,0)
  s.pending={path:'/cancellations/'+r.requestId+'/decision',body:{orderId:pending.slice(8),itemId:id,orderVersion:2,itemVersion:1,version:0,decision:'APPROVE'}}
 }
 const body={shiftId,version:7,method:'PIX',receivedAmount:'30.00',applyServiceFee:true,expectedServiceFeePercentage:'10.00'}
 await command(w,root+'/payments',body,secret(),403)
 await api('/store/settings',owner,{...settings,version:settings.version+1,allowWaiterCloseOrder:true},null,'PUT')
 s.body=body
 s.key=secret()
 s.receipt=await command(w,root+'/payments',body,s.key,201)
 assert.equal(s.receipt.remainingBalance,'55.80')
}
export async function resume(s){
 for(const role of ['MANAGER','WAITER','SECOND','CASHIER','KITCHEN','owner']){
  await api('/auth/me',s[role],null,null,'GET',401)
  s[role]=await login((role==='owner'?'':role.toLowerCase())+s.slug+'@example.test',s.password)
 }
 assert.deepEqual(await command(s.WAITER,s.root+'/payments',s.body,s.key,201),s.receipt)
}
export async function finish(s,filter=""){
 const {CASHIER:c,MANAGER:m,root,shiftId,pending}=s
 if(pending){
  await command(m,pending.path,pending.body)
  await command(m,'/orders/'+pending.body.orderId+'/cancel',{version:3,reason:'Sem consumo'})
 }
 const result=await command(c,root+'/payments',{version:8,shiftId,method:'CASH',receivedAmount:'60.00'})
 assert.equal(result.changeAmount,'4.20')
 await command(c,shifts+'/'+shiftId+'/movements',{type:'WITHDRAWAL',amount:'15.00',reason:'Retirada'})
 const report=await close(c,shiftId,'160.00')
 assert.equal(report.reconciliation.length,4)
 assert.equal(report.reconciliation[0].differenceAmount,'-0.80')
 if(filter===null)return
 const {sales,receipts}=await api('/reports/summary'+filter,m)
 assert.equal(sales.total,'152.80')
 assert.equal(sales.averageTicket,'76.40')
 assert.equal(receipts.appliedAmount,'152.80')
 const list=async name=>(await api('/reports/'+name+filter,m)).items
 const products=await list('products')
 assert.equal(products.reduce((sum,row)=>sum+Math.round(Number(row.revenue)*100),0),14500)
 assert.equal((await list('orders')).filter(o=>o.status==='CLOSED').length,2)
 assert.equal((await list('shifts')).length,pending?2:1)
 assert.equal((await list('cancellations')).length,pending?4:3)
}
export function intercept(next){command=next}
