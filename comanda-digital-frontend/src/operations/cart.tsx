import { useState } from "react";
import { useView } from "./live";
import { estimate, money, restore, save, type Line, type Page, type Product } from "./model";
import { Minus, Plus, ShoppingBag, Trash2 } from "lucide-react";
import { Modal } from "../components/ui/modal";
import { Menu } from "./menu";
import type { Act } from "./workstation";

import { Ingredients, PizzaSheet } from "./pizza-sheet";
import { assemble, type PizzaMenu } from "./pizza";
import { operationBody } from "../operation-contracts";

function payload({productId,quantity,expectedUnitPrice,notes,pizza}:Line){
  return {productId,quantity,expectedUnitPrice,...(notes?.trim()?{notes:notes.trim()}:{}),...(pizza?{pizza}:{})};
}
function recover(key:string) {
  try {
    const draft=restore<Draft>(key);
    if(!draft||!Array.isArray(draft.lines)||!operationBody("batches",{version:draft.version,items:draft.lines.map(line=>payload(line.quantity===0?{...line,quantity:1}:line))})) return;
    for(const line of draft.lines){
      if(typeof line.name!=="string"||line.notes!==undefined&&typeof line.notes!=="string") return;
      if(!line.pizza){if(line.composition||Object.hasOwn(line,"pizza")) return;continue;}
      const c=line.composition;
      if(!c||typeof c.sizeName!=="string"||c.pricingRule!==line.pizza.expectedPricingRule||
         !Array.isArray(c.flavors)||!Array.isArray(c.options)||c.flavors.length!==line.pizza.flavorIds.length||
         !c.flavors.every(f=>f.fractionDenominator===c.flavors.length)||
         c.options.length!==line.pizza.addonIds.length+Number(!!line.pizza.crustId)||
         !c.options.every((o,i)=>o.kind===(i===0&&line.pizza!.crustId?"CRUST":"ADDON"))||
         ![...c.flavors,...c.options].every(p=>typeof p.name==="string"&&typeof p.price==="string"&&/^(0|[1-9]\d{0,11})\.\d{2}$/.test(p.price))) return;
    }
    return draft;
  } catch { return; }
}

type Draft = { lines: Line[]; version: number };

export function Cart({
  storage,
  version,
  epoch,
  act,
  disabled,
  changed,
  showMenu = true,
  blocked = false,
  closed = false,
}: {
  showMenu?: boolean;
  blocked?: boolean;
  closed?: boolean;
  storage: string;
  version: number;
  epoch: number;
  act: Act;
  disabled: boolean;
  changed: (ok: boolean) => void;
}) {
  const [draft, setDraft] = useState<Draft>(() => recover(storage) ?? { lines: [], version });
  const [query,search]=useState("");
  const [expanded, expand] = useState(false);
  const { lines } = draft;
  const [builder,build]=useState<{id:string;name:string;index?:number}>();
  const ids = [...new Set(lines.filter(l=>!l.pizza).map(l=>l.productId))].join(",");
  const pizzaIds=[...new Set(lines.filter(l=>l.pizza).map(l=>l.productId))].join(",");
  const current = useView<Page<Product>>(ids&&!disabled ? "/orders/products?size=50&ids=" + ids : "", epoch, false);
  const pizzas=useView<PizzaMenu>(pizzaIds&&!disabled?"/orders/pizzas?ids="+pizzaIds:"",epoch,false);
  const fresh=(!ids||current.fresh)&&(!pizzaIds||pizzas.fresh);
  const products = new Map(current.data?.items.map((p) => [p.id, p]));
  const configs=new Map(pizzas.data?.items.map(p=>[p.productId,p]));
  const resolved=lines.map(line=>{
    if(!line.pizza){
      const p=products.get(line.productId);
      return p?.price?{...line,name:p.name,expectedUnitPrice:p.price}:undefined;
    }
    const p=configs.get(line.productId);
    return p&&assemble(p,{...line.pizza,expectedPricingRule:pizzas.data!.pizzaPricingRule},line.quantity,line.notes);
  });
  const unavailable=resolved.some(l=>!l);
  const review=resolved.map((l,i)=>l??lines[i]);
  const different=review.map((line,i)=>line.expectedUnitPrice!==lines[i].expectedUnitPrice||line.name!==lines[i].name||
    JSON.stringify(line.composition)!==JSON.stringify(lines[i].composition));
  const priceChange=different.some(Boolean);
  const update = (next: Line[], revision = draft.version) => {
    const value = { version: revision, lines: next };
    setDraft(value);
    changed(save(storage, next.length ? value : undefined));
  };
  const edit = (index: number, patch: Partial<Line>) =>
    update(lines.map((line, i) => (i === index ? { ...line, ...patch } : line)));
  const count = lines.reduce((sum, line) => sum + line.quantity, 0);
  const remove = (i: number) => update(lines.filter((_, j) => i !== j));
  const warning = closed ? "Comanda sem novos lançamentos" : current.error || pizzas.error
    ? "Verifique a conexão"
    : fresh && unavailable
      ? "Item indisponível"
      : fresh && priceChange
        ? "Preço alterado"
        : draft.version !== version
          ? "Revise a comanda"
          : "";
  return (
    <>
      {builder&&<PizzaSheet {...builder} initial={builder.index===undefined?undefined:lines[builder.index]}
        close={()=>build(undefined)} save={line=>{
          if(disabled) return;
          if(builder.index===undefined) update([...lines,line],lines.length?draft.version:version);
          else update(lines.map((old,i)=>i===builder.index?line:old));
          build(undefined);
        }}/>}
      {showMenu && (
        <Menu query={query} search={search}
          epoch={epoch}
          disabled={disabled}
          lines={lines}
          mount={p=>build(p)}
          adjust={(i, quantity) => (quantity < 1 ? remove(i) : edit(i, { quantity }))}
          add={(p, note) => {
            update(
              [...lines, { productId: p.id, name: p.name, expectedUnitPrice: p.price!, quantity: 1 }],
              lines.length ? draft.version : version,
            );
            if (note) expand(true);
          }}
        />
      )}
      {!!lines.length && (
        <>
          <button className="primary bag" onClick={() => expand(true)}>
            <ShoppingBag />
            <span>
              Ver carrinho · {count} {count === 1 ? "item" : "itens"}
              {warning && <small>{warning}</small>}
            </span>
            <strong>{estimate(lines)}</strong>
          </button>
          {expanded && (
            <Modal
              title={"Carrinho · " + lines.length + "/50"}
              variant="sheet"
              closeButton
              dismiss={() => expand(false)}
            >
              {current.notice}{pizzas.notice}
              <form
                onSubmit={(event) => {
                  event.preventDefault();
                  if (blocked || draft.version !== version || priceChange || unavailable || !fresh) return;
                  const items = lines.map(payload);
                  expand(false);
                  act("batches", { version, items }, "Enviar " + items.length + " linha(s) · " + estimate(lines));
                }}
              >
                <fieldset disabled={disabled} className="stack">
                  {lines.map((line, i) => (
                    <div className="card" key={i}>
                      <strong>
                        {line.name} · {money(line.expectedUnitPrice)}
                      </strong>
                      {line.composition&&<>
                        <Ingredients pizza={line.composition} financial/>
                        <strong>Total {estimate([line])}</strong>
                        <button type="button" onClick={()=>build({id:line.productId,name:line.name,index:i})}>Remontar pizza</button>
                      </>}
                      {fresh &&
                        (!resolved[i] ? (
                          <p className="error">Indisponível. Remova ou substitua.</p>
                        ) : (
                          different[i] && (
                            <div className="error">→ Preço atual {money(review[i].expectedUnitPrice)} · {review[i].name}
                              {review[i].composition&&<><Ingredients pizza={review[i].composition} financial/>Total {estimate([review[i]])}</>}
                            </div>
                          )
                        ))}
                      <div className="step">
                        <button
                          type="button"
                          aria-label="Diminuir quantidade"
                          disabled={line.quantity <= 1}
                          onClick={() => edit(i, { quantity: line.quantity - 1 })}
                        >
                          <Minus />
                        </button>
                        <input
                          aria-label="Quantidade"
                          type="number"
                          required
                          min={1}
                          max={999}
                          step={1}
                          value={line.quantity || ""}
                          onChange={(e) =>
                            edit(i, {
                              quantity: Math.max(0, Math.min(999, Math.trunc(Number(e.target.value)) || 0)),
                            })
                          }
                        />
                        <button
                          type="button"
                          aria-label="Aumentar quantidade"
                          disabled={line.quantity >= 999}
                          onClick={() => edit(i, { quantity: line.quantity + 1 })}
                        >
                          <Plus />
                        </button>
                      </div>
                      <label>
                        Observação
                        <input
                          maxLength={250}
                          value={line.notes ?? ""}
                          onChange={(e) => edit(i, { notes: e.target.value })}
                        />
                      </label>
                      <button
                        type="button"
                        onClick={() => {
                          remove(i);
                          if (lines.length === 1) expand(false);
                        }}
                      >
                        <Trash2 />
                        Remover
                      </button>
                    </div>
                  ))}
                  <strong>Total estimado {estimate(lines)}</strong>
                  {fresh && !unavailable && priceChange && (
                    <div>
                      <p>Novo total {estimate(review)}</p>
                      <button type="button" onClick={() => update(review, version)}>
                        Confirmar novos preços
                      </button>
                    </div>
                  )}
                  {closed ? <p>Rascunho preservado. Esta comanda não aceita novos lançamentos.</p> :
                    draft.version !== version && <>
                      <p>A comanda mudou. Revise o rascunho antes do envio.</p>
                      <button type="button" disabled={blocked} onClick={()=>update(lines,version)}>Revisei a comanda</button>
                    </>}
                  <button className="primary" disabled={blocked || draft.version !== version || !fresh || priceChange || unavailable}>
                    Enviar pedido
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      expand(false);
                      update([]);
                    }}
                  >
                    Descartar rascunho
                  </button>
                </fieldset>
              </form>
            </Modal>
          )}
        </>
      )}
    </>
  );
}
