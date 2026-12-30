import { Transfer,CancelItem,History,type Destinations } from "./adjustments";
import { Ingredients } from "./pizza-sheet";
import { useState } from "react";
import { Checkout } from "./checkout";
import { Badge, EmptyState } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { Tabs } from "./live";
import { Cart } from "./cart";
import { identify, labels, money, type Detail } from "./model";
import type { Act } from "./workstation";

export function Consumption({
  order,store,paid,transfer,
  checkout,
  manager,
  management,
  disabled,
  fresh,
  act,
  storage,
  epoch,
  changed,
}: {
  transfer?:Destinations;
  order: Detail;store:string;paid:string;
  checkout: boolean;
  manager: boolean;
  management: boolean;
  disabled: boolean;
  fresh: boolean;
  act: Act;
  storage: string;
  epoch: number;
  changed: (ok: boolean) => void;
}) {
  const [tab, setTab] = useState("menu");
  const [cancel, setCancel] = useState(false);
  const [reason, setReason] = useState("");
  const open = order.status === "OPEN";
  const version = order.version;
  const empty = order.subtotal==="0.00";
  const history=Map.groupBy(order.cancellations??[],r=>r.itemId);
  const active = open || order.status === "CLOSING";
  const menu = !checkout && open && tab === "menu";
  return (
    <>
      <div className="row order-title">
        <h2>{identify(order)}</h2>
        <Badge state={order.status}>{labels[order.status]}</Badge>
      </div>
      <strong>Subtotal {money(order.subtotal)}</strong>
      {!checkout && open && <Tabs value={tab} change={setTab} options={{ menu: "Cardápio", order: "Comanda" }} />}
      {!menu && (
        <div className="scroll">
          {manager&&!management&&<a href="/gestao/cancelamentos" className="review-link">Cancelamentos</a>}
          {transfer&&open&&order.tableId&&<Transfer targets={transfer} order={order} act={act} disabled={disabled||!fresh}/>}
          {order.transfers?.map(t=><p key={t.transferId} className="request-history">
            Mesa {t.fromLabel} → {t.toLabel} · {t.transferredByName} · {new Date(t.transferredAt).toLocaleString("pt-BR")} {t.reason}
          </p>)}
          {order.hasPendingCancellation&&<p className="pause">Recebimento suspenso até a decisão de todos os cancelamentos.</p>}
          {!order.items.length ? (
            <EmptyState>Sem consumo</EmptyState>
          ) : (
            order.items.map((item) => (
              <div key={item.itemId} className="entry">
                <strong>
                  {item.quantity} × {item.productName}
                </strong>{" "}
                · {item.destination === "BAR" ? "Bar" : "Cozinha"}{" "}
                <Badge state={item.productionStatus}>{labels[item.productionStatus]}</Badge>
                {item.pizza&&<Ingredients pizza={item.pizza} financial/>}
                {item.notes && <p>{item.notes}</p>}
                <p>
                  {money(item.unitPrice)} cada · Original {item.quantity} · {money(item.totalPrice)}
                </p>
                <p>Cancelada {item.cancelledQuantity} · Válida {item.validQuantity} · Cobrado {money(item.validTotalPrice??item.totalPrice)}</p>
                {item.pendingCancellation&&<strong className="pause">Cancelamento solicitado · {item.pendingCancellation.quantity} un.</strong>}
                {history.get(item.itemId)?.map(r=><History key={r.requestId} entry={r}/>)}
                {active&&!order.payments?.length&&(!checkout||manager)&&!!item.validQuantity&&!item.pendingCancellation&&
                  (manager||item.productionStatus!=="DELIVERED")&&
                  <CancelItem key={item.version} {...{order,item,act}} disabled={disabled||!fresh}/>}
              </div>
            ))
          )}

          {active && (
            <fieldset disabled={disabled || !fresh} className="stack">
              {(!empty||!open) && !order.payments?.length && (
                <button
                  onClick={() =>
                    act(open ? "closing" : "reopen", { version }, open ? "Solicitar conta" : "Reabrir comanda")
                  }
                >
                  {open ? "Solicitar conta" : "Reabrir comanda"}
                </button>
              )}
              {(!checkout||manager) && empty && (
                <>
                  <button onClick={() => setCancel(true)}>Encerrar sem consumo</button>
                  {cancel && (
                    <Modal title={"Encerrar sem consumo · " + identify(order)} dismiss={() => setCancel(false)}>
                      <form
                        onSubmit={(e) => {
                          e.preventDefault();
                          setCancel(false);
                          act(
                            "cancel",
                            { version, reason: reason.trim() },
                            "Encerrar sem consumo · " + reason.trim(),
                          );
                        }}
                      >
                        <label>
                          Motivo do encerramento
                          <input
                            required
                            pattern=".*\S.*"
                            maxLength={250}
                            value={reason}
                            onChange={(e) => setReason(e.target.value)}
                          />
                        </label>
                        <div className="actions">
                          <button type="button" onClick={() => setCancel(false)}>
                            Voltar
                          </button>
                          <button className="primary">Continuar</button>
                        </div>
                      </form>
                    </Modal>
                  )}
                </>
              )}
            </fieldset>
          )}
          {!!order.items.length && <Checkout key={paid} {...{order,store,manager,checkout,act,fresh,disabled}}/>}
        </div>
      )}
      {!checkout && <Cart showMenu={menu} blocked={!open || !fresh} closed={!open}
        {...{ storage, version, epoch, act, disabled, changed }} />}
    </>
  );
}
