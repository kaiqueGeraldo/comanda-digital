import { useState } from "react";
import { Collection, useView } from "./live";
import { estimate, money, restore, save, type Line, type Page, type Product } from "./model";
import { destinations } from "../app/gestao/model";
import type { Act } from "./workstation";

type Draft={lines:Line[];version:number};

export function Cart({storage,version,epoch,act,disabled,changed}:{
  storage:string;version:number;epoch:number;act:Act;disabled:boolean;changed:(ok:boolean)=>void;
}) {
  const [draft,setDraft]=useState<Draft>(()=>restore<Draft>(storage)??{lines:[],version});
  const [category,setCategory]=useState("");
  const {lines}=draft;
  const ids=[...new Set(lines.map(line=>line.productId))].join(",");
  const current=useView<Page<Product>>(ids?"/orders/products?size=50&ids="+ids:"",epoch,false);
  const products=new Map(current.data?.items.map(p=>[p.id,p]));
  const unavailable=lines.some(line=>!products.has(line.productId));
  const review=lines.map(line=>({...line,expectedUnitPrice:products.get(line.productId)?.price??line.expectedUnitPrice}));
  const priceChange=review.some((line,i)=>line.expectedUnitPrice!==lines[i].expectedUnitPrice);
  const update=(next:Line[],revision=draft.version)=>{
    const value={version:revision,lines:next};
    setDraft(value);
    changed(save(storage,next.length?value:undefined));
  };
  const edit=(index:number,patch:Partial<Line>)=>update(lines.map((line,i)=>i===index?{...line,...patch}:line));
  const menu="/orders/products"+(category?"?categoryId="+category:"");
  return <div className="cart">
    <Collection<{name:string;id:string}> title="Categorias" url="/orders/categories" live={false} grid epoch={epoch}
      render={row=><button key={row.id} aria-pressed={category===row.id} onClick={()=>setCategory(category===row.id?"":row.id)}>{row.name}</button>}/>
    {category && <button onClick={()=>setCategory("")}>Todas as categorias</button>}
    <Collection<Product> title="Produtos" key={menu} url={menu} live={false} epoch={epoch} grid
      render={p=><button key={p.id} disabled={disabled||lines.length>=50}
        onClick={()=>update([...lines,{productId:p.id,name:p.name,expectedUnitPrice:p.price,quantity:1}],lines.length?draft.version:version)}>
        {p.name} · {money(p.price)}<br/>{destinations[p.destination]}</button>}/>
    <h2>Carrinho · {lines.length}/50</h2>
    {!lines.length?<p>Selecione um produto para começar.</p>:<>
      <p>Rascunho</p>{current.notice}
      <form onSubmit={event=>{
        event.preventDefault();
        const items=lines.map(({productId,quantity,expectedUnitPrice,notes})=>
          ({productId,quantity,expectedUnitPrice,...(notes?.trim()?{notes:notes.trim()}:{})}));
        act("batches",{version,items},"Enviar "+items.length+" linha(s) · "+estimate(lines));
      }}>
        <fieldset disabled={disabled} className="stack">
          {lines.map((line,i)=><div className="tile" key={i}>
            <strong>{line.name} · {money(line.expectedUnitPrice)}</strong>
            {current.fresh && (!products.has(line.productId)?<p className="error">Indisponível. Remova ou substitua.</p>:
              review[i].expectedUnitPrice!==line.expectedUnitPrice && <p>Preço atual {money(review[i].expectedUnitPrice)}</p>)}
            <label>Quantidade<input type="number" required min={1} max={999} step={1} value={line.quantity||""}
              onChange={e=>edit(i,{quantity:Math.max(0,Math.min(999,Math.trunc(Number(e.target.value))||0))})}/></label>
            <label>Observação<input maxLength={250} value={line.notes??""} onChange={e=>edit(i,{notes:e.target.value})}/></label>
            <button type="button" onClick={()=>update(lines.filter((_,j)=>i!==j))}>Remover</button>
          </div>)}
          <strong>Total estimado {estimate(lines)}</strong>
          {current.fresh && !unavailable && priceChange && <div>
            <p>Novo total {estimate(review)}</p>
            <button type="button" onClick={()=>update(review,version)}>Confirmar novos preços</button>
          </div>}
          {draft.version!==version && <p>A comanda mudou. Revise o rascunho antes do envio.</p>}
          <button className="primary" disabled={!current.fresh||priceChange||unavailable}>Enviar pedido</button>
          <button type="button" onClick={()=>update([])}>Descartar rascunho</button>
        </fieldset>
      </form>
    </>}
  </div>;
}
