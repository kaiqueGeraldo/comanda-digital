import { createRoot } from "react-dom/client";
import { flushSync } from "react-dom";
import { useState,type ReactNode } from "react";
import { Button,Select } from "../components/ui";

export function Print({title,store,fresh,children}:{title:string;store:string;fresh:boolean;children:ReactNode}) {
  const [format,setFormat]=useState("thermal-80mm");
  async function print(trigger:HTMLButtonElement) {
    await document.fonts?.ready;
    if(!trigger.isConnected || trigger.disabled) return;
    const copy=document.createElement("div");
    copy.className="paper "+format;
    document.body.append(copy);
    const root=createRoot(copy);
    flushSync(()=>root.render(<><h1>{store}</h1><h2>{title}{title==="Pré-conta"?" · Não fiscal":""}</h2>
      <time>Emissão · {new Date().toLocaleString("pt-BR")}</time>{children}</>));
    try { window.print(); }
    finally { root.unmount(); copy.remove(); trigger.focus({preventScroll:true}); }
  }
  return <>
    <div className="row">
      <Select aria-label="Formato de impressão" value={format} onChange={e=>setFormat(e.target.value)}>
        <option value="thermal-80mm">Bobina 80 mm</option><option value="a4-doc">A4</option>
      </Select>
      <Button disabled={!fresh} onClick={e=>print(e.currentTarget)}>Imprimir {title.toLowerCase()}</Button>
    </div>
    <small>Confira papel e margens no diálogo e desative os cabeçalhos do navegador.</small>
  </>;
}
