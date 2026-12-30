import { useEffect, useMemo, useRef, useState } from "react";
import { Minus, Plus, Search } from "lucide-react";
import { EmptyState, Input } from "../components/ui";
import { destinations } from "../app/gestao/model";
import { useView } from "./live";
import { money, type Page, type Product, type Line } from "./model";

type Category = { id: string; name: string };

export function Menu({
  query,search,
  epoch,
  disabled,
  lines,
  add,
  mount,
  adjust,
}: {
  query:string;
  search:(value:string)=>void;
  epoch: number;
  disabled: boolean;
  lines: Line[];
  add: (product: Product, note: boolean) => void;
  mount: (p:Product)=>void;
  adjust: (index: number, quantity: number) => void;
}) {
  const [active, highlight] = useState("");
  const categories = useView<Page<Category>>("/orders/categories", epoch, false, true);
  const products = useView<Page<Product>>("/orders/products", epoch, false, true);
  const indices = new Map<string, number>();
  lines.forEach((line, index) => {
    if (!indices.has(line.productId)) indices.set(line.productId, index);
  });
  const term = query.trim().toLocaleLowerCase("pt-BR");
  const groups = useMemo(() => {
    const result = new Map<string, Product[]>();
    for (const product of products.data?.items ?? []) {
      if (!product.name.toLocaleLowerCase("pt-BR").includes(term)) continue;
      if (!result.has(product.categoryId)) result.set(product.categoryId, []);
      result.get(product.categoryId)!.push(product);
    }
    return result;
  }, [products.data, term]);
  const visible = categories.data?.items.filter((c) => groups.has(c.id)) ?? [];
  const list = useRef<HTMLDivElement>(null);
  const bar = useRef<HTMLDivElement>(null);
  useEffect(() => {
    const root = list.current!;
    function track() {
      const top = root.getBoundingClientRect().top + 6;
      const sections = root.children;
      let low = 0,
        high = sections.length;
      while (low < high) {
        const mid = Math.floor((low + high) / 2);
        if (sections[mid].getBoundingClientRect().top <= top) low = mid + 1;
        else high = mid;
      }
      let current = sections[Math.max(0, low - 1)];
      if (root.scrollTop > 0 && root.scrollTop + root.clientHeight >= root.scrollHeight - 1)
        current = sections[sections.length - 1];
      highlight(current?.id ?? "");
    }
    track();
    root.addEventListener("scroll", track);
    return () => root.removeEventListener("scroll", track);
  }, [query, categories.data, products.data]);
  useEffect(() => {
    bar.current?.querySelector('[aria-pressed="true"]')?.scrollIntoView?.({ block: "nearest", inline: "nearest" });
  }, [active]);
  return (
    <>
      <div className="field">
        <Search />
        <Input
          type="search"
          aria-label="Buscar no cardápio"
          placeholder="Buscar no cardápio..."
          value={query}
          onChange={(e) => {
            search(e.target.value);
            list.current!.scrollTop = 0;
          }}
        />
      </div>
      <div className="tabs categories" ref={bar}>
        {visible.map((c) => (
          <button
            key={c.id}
            aria-pressed={active === c.id}
            onClick={() =>
              document
                .getElementById(c.id)
                ?.scrollIntoView({
                  behavior: matchMedia("(prefers-reduced-motion: reduce)").matches ? "instant" : "smooth",
                  block: "start",
                })
            }
          >
            {c.name}
          </button>
        ))}
      </div>
      <div className="scroll" ref={list}>
        {categories.notice}
        {products.notice}
        {categories.fresh && products.fresh && !visible.length && <EmptyState />}
        {visible.map((c) => (
          <section key={c.id} id={c.id}>
            <h3>{c.name}</h3>
            {groups.get(c.id)!.map((p) => {
              const i = indices.get(p.id);
              const quantity = i === undefined ? 0 : lines[i].quantity;
              return (
                <div className="product row" key={p.id}>
                  <div>
                    <strong>{p.name}</strong>
                    <p>
                      <small>{destinations[p.destination]}</small> {p.price&&money(p.price)}
                    </p>
                  </div>
                  {p.type==="PIZZA"?<button disabled={disabled||lines.length>=50} onClick={()=>mount(p)}>Montar pizza</button>:
                  <div className="quick">
                    <div className="step">
                      {i !== undefined && (
                        <>
                          <button
                            disabled={disabled}
                            aria-label={"Diminuir " + p.name}
                            onClick={() => adjust(i, quantity - 1)}
                          >
                            <Minus />
                          </button>
                          {quantity}
                        </>
                      )}
                      <button
                        aria-label={"Adicionar " + p.name}
                        disabled={disabled || quantity >= 999 || (i === undefined && lines.length >= 50)}
                        onClick={() => (i === undefined ? add(p, false) : adjust(i, quantity + 1))}
                      >
                        <Plus />
                      </button>
                    </div>
                    {i !== undefined && (
                      <button disabled={disabled || lines.length >= 50} onClick={() => add(p, true)}>
                        + obs
                      </button>
                    )}
                  </div>}
                </div>
              );
            })}
          </section>
        ))}
      </div>
    </>
  );
}
