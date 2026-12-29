import { useState } from "react";
import { Modal } from "../components/ui/modal";
import { Button, Input } from "../components/ui";
import { rules } from "../app/gestao/model";
import { useView } from "./live";
import { assemble, atSize, fraction, type Composition, type PizzaMenu } from "./pizza";
import { estimate, money, type Line } from "./model";

export function Ingredients({pizza,financial=false}:{pizza:Composition;financial?:boolean}) {
  const crust=pizza.options.find(o=>o.kind==="CRUST");
  const extras=pizza.options.filter(o=>o.kind==="ADDON");
  const label=(part:{name:string;price?:string})=>part.name+(financial&&part.price?" · "+money(part.price):"");
  return <div className="ingredients">
    {financial&&<strong>{pizza.sizeName} · {rules[pizza.pricingRule!]}</strong>}
    {pizza.flavors.map((part,i)=><div key={i}>{fraction[part.fractionDenominator]} {label(part)}</div>)}
    {crust&&<strong>+ Borda {label(crust)}</strong>}
    {!!extras.length&&<small>{extras.map(o=>"+ "+label(o)).join(" · ")}</small>}
    {financial&&pizza.basePrice&&<small>Base {money(pizza.basePrice)} · Extras {money(pizza.addonsPrice!)}</small>}
  </div>;
}

function toggle(ids:string[],id:string) {
  return ids.includes(id)?ids.filter(value=>value!==id):[...ids,id];
}
export function PizzaSheet({id,name,close,save,initial}:{id:string;name:string;close:()=>void;save:(line:Line)=>void;initial?:Line}) {
  const view=useView<PizzaMenu>("/orders/pizzas?ids="+id,0,false);
  const product=view.data?.items[0];
  const [sizeId,size]=useState("");
  const [flavorIds,flavors]=useState<string[]>([]);
  const [addonIds,addons]=useState<string[]>([]);
  const [crustId,crust]=useState("");
  const [term,search]=useState("");
  const [quantity,count]=useState(initial?.quantity??1);
  const [notes,note]=useState(initial?.notes??"");
  const expectedPricingRule=view.data?.pizzaPricingRule??"";
  const line=product&&assemble(product,{sizeId,flavorIds,addonIds,...(crustId?{crustId}:{}),expectedPricingRule},quantity,notes);
  const current=product&&atSize(product,sizeId);
  const n=flavorIds.length;
  const full=n===current?.size?.maxFlavors;
  return <Modal title={name} variant="sheet" closeButton dismiss={close}>
    {view.notice}
    {view.fresh&&!product&&<p>Pizza indisponível. <button onClick={view.refresh}>Atualizar</button></p>}
    {product&&<form className="pizza-builder" onSubmit={e=>{
      e.preventDefault();
      if(line&&view.fresh) save(line);
    }}>
      <div className="pizza-scroll stack">
        <fieldset><legend>Tamanho</legend>
          {product.sizes.map(s=><label key={s.sizeId}>
            <input type="radio" name="size" checked={sizeId===s.sizeId} onChange={()=>{
              if((n||crustId||addonIds.length)&&!window.confirm("Trocar o tamanho e limpar sabores, borda e adicionais?")) return;
              size(s.sizeId); flavors([]); crust(""); addons([]); search("");
            }}/>{s.name} · até {s.maxFlavors} {s.maxFlavors===1?"sabor":"sabores"}
          </label>)}
        </fieldset>
        {current?.size&&<>
          <fieldset><legend aria-live="polite">{n} de {current.size.maxFlavors} sabores</legend>
            <Input type="search" aria-label="Buscar sabores" placeholder="Buscar sabores" value={term} onChange={e=>search(e.target.value)}/>
            {full&&<p>Limite atingido. Desmarque um sabor para trocar.</p>}
            {current.flavors.map(f=>{
              const checked=flavorIds.includes(f.flavorId);
              if(!checked&&!f.name.toLowerCase().includes(term.trim().toLowerCase())) return null;
              return <label key={f.flavorId}>
                <input type="checkbox" checked={checked} disabled={!checked&&full} onChange={()=>flavors(toggle(flavorIds,f.flavorId))}/>
                <span>{checked&&<><b aria-hidden="true">{fraction[n]} </b><span className="sr-only">{n===1?"Inteira":"1 de "+n+" partes"} </span></>}{f.name}</span>
                <small>{money(f.price)}</small>
              </label>;
            })}
          </fieldset>
          <fieldset><legend>Borda e adicionais para a pizza inteira</legend>
            <label><input type="radio" name="crust" checked={!crustId} onChange={()=>crust("")}/>Sem borda</label>
            {["CRUST","ADDON"].map(kind=>current.options.filter(o=>o.kind===kind).map(o=>{
              const border=kind==="CRUST",checked=border?crustId===o.optionId:addonIds.includes(o.optionId);
              return <label key={o.optionId}>
                <input type={border?"radio":"checkbox"} name={border?"crust":undefined} checked={checked}
                  disabled={!border&&!checked&&addonIds.length>=20}
                  onChange={()=>border?crust(o.optionId):addons(toggle(addonIds,o.optionId))}/>
                <span>{border?"Borda ":""}{o.name}</span><small>{o.price==="0.00"?"Grátis":money(o.price)}</small>
              </label>;
            }))}
          </fieldset>
          <label>Quantidade<Input type="number" required min={1} max={999} value={quantity||""} onChange={e=>count(Math.max(0, Math.min(999, Math.trunc(Number(e.target.value)) || 0)))}/></label>
          <label>Observação<Input maxLength={250} value={notes} onChange={e=>note(e.target.value)}/></label>
        </>}
      </div>
      <footer className="stack">
        <strong aria-live="polite">{rules[expectedPricingRule]}{line&&Number.isInteger(quantity)&&quantity>0&&quantity<=999&&
          " · "+money(line.expectedUnitPrice)+" cada · "+estimate([line])}</strong>
        <Button type="submit" disabled={!view.fresh||!line||!Number.isInteger(quantity)||quantity<1||quantity>999}>
          {initial?"Substituir pizza":"Adicionar ao carrinho"}
        </Button>
      </footer>
    </form>}
  </Modal>;
}
