import "./print.css";
import { createRoot } from "react-dom/client";
import { flushSync } from "react-dom";
import type { Detail } from "./model";
import { useRef,useState,type ReactNode } from "react";
import { Button,Select } from "../components/ui";

export function Print({title,store,fresh,children,verify,denied}:{denied?:()=>void;verify?:Detail;title:string;store:string;fresh:boolean;children:ReactNode}) {
  const [error,warn]=useState("");
  const printing=useRef(false);
  const [format,setFormat]=useState("thermal-80mm");
  async function print(trigger:HTMLButtonElement) {
    if(printing.current) return;
    printing.current=true;
    warn("");
    try {
      await document.fonts?.ready;
      if(verify) {
        const res=await fetch("/api/orders/"+verify.orderId,{cache:"no-store",signal:AbortSignal.timeout(12000)});
        if(denied&&(res.status===401||res.status===403)){
          denied();
          window.location.replace("/inicio");
          return;
        }
        const terminal=["CLOSED","CANCELLED"].includes(verify.status);
        const snapshot=(value:Detail)=>JSON.stringify(terminal?{...value,activeShiftId:undefined,canReceive:undefined}:value);
        if(!res.ok||snapshot(await res.json())!==snapshot(verify)) throw new Error();
      }
      if(!trigger.isConnected || trigger.disabled) return;
      const copy=document.createElement("div");
      copy.className="paper "+format;
      document.body.append(copy);
      const root=createRoot(copy);
      flushSync(()=>root.render(<><h1>{store}</h1><h2>{title}{title==="Pré-conta"?" · Não fiscal":""}</h2>
        <time>Emissão · {new Date().toLocaleString("pt-BR")}</time>{children}</>));
      try { window.print(); }
      finally { root.unmount(); copy.remove(); trigger.focus({preventScroll:true}); }
    } catch { warn("Atualize e confira a comanda antes de imprimir."); }
    finally { printing.current=false; }
  }
  return <>
    {error&&<p role="alert">{error}</p>}
    <div className="row">
      <Select aria-label="Formato de impressão" value={format} onChange={e=>setFormat(e.target.value)}>
        <option value="thermal-80mm">Bobina 80 mm</option><option value="a4-doc">A4</option>
      </Select>
      <Button disabled={!fresh} onClick={e=>print(e.currentTarget)}>Imprimir {title.toLowerCase()}</Button>
    </div>
    <small>Confira papel e margens no diálogo e desative os cabeçalhos do navegador.</small>
  </>;
}
