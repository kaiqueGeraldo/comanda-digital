import { useState } from "react";
import { Banknote, CreditCard, QrCode, Wallet } from "lucide-react";
import { Badge, EmptyState } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { Tabs } from "./live";
import { Cart } from "./cart";
import { identify, labels, methods, money, restore, save, type Detail, type Line } from "./model";
import type { Act } from "./workstation";

export function Consumption({
  order,
  checkout,
  manager,
  disabled,
  act,
  storage,
  epoch,
  changed,
}: {
  order: Detail;
  checkout: boolean;
  manager: boolean;
  disabled: boolean;
  act: Act;
  storage: string;
  epoch: number;
  changed: (ok: boolean) => void;
}) {
  const [tab, setTab] = useState("menu");
  const [cancel, setCancel] = useState(false);
  const [method, setMethod] = useState("");
  const [override, setOverride] = useState(false);
  const [reason, setReason] = useState("");
  const pending =
    order.serviceType === "TABLE" &&
    order.items.some((i) => ["PENDING", "IN_PROGRESS"].includes(i.productionStatus));
  const open = order.status === "OPEN";
  const version = order.version;
  const empty = !order.items.length;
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
          {empty ? (
            <EmptyState>Sem consumo</EmptyState>
          ) : (
            order.items.map((item) => (
              <div key={item.itemId} className="entry">
                <strong>
                  {item.quantity} × {item.productName}
                </strong>{" "}
                · {item.destination === "BAR" ? "Bar" : "Cozinha"}{" "}
                <Badge state={item.productionStatus}>{labels[item.productionStatus]}</Badge>
                {item.notes && <p>{item.notes}</p>}
                <p>
                  {money(item.unitPrice)} cada · {money(item.totalPrice)}
                </p>
              </div>
            ))
          )}

          {active && (
            <fieldset disabled={disabled} className="stack">
              {!empty && (
                <button
                  onClick={() =>
                    act(open ? "closing" : "reopen", { version }, open ? "Solicitar conta" : "Reabrir comanda")
                  }
                >
                  {open ? "Solicitar conta" : "Reabrir comanda"}
                </button>
              )}
              {!checkout && empty && (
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
              {checkout && !empty && (
                <form
                  className="stack"
                  onSubmit={(e) => {
                    e.preventDefault();
                    act(
                      "payments",
                      {
                        version,
                        method,
                        receivedAmount: order.subtotal,
                        ...(pending && override
                          ? { overridePendingProduction: true, overrideReason: reason.trim() }
                          : {}),
                      },
                      "Confirmar recebimento manual de " +
                        money(order.subtotal) +
                        " · " +
                        methods[method] +
                        (pending ? " · " + reason.trim() : ""),
                    );
                  }}
                >
                  <label>
                    Valor exato
                    <input readOnly value={money(order.subtotal)} />
                  </label>
                  <fieldset>
                    <legend>Forma de pagamento</legend>
                    <div className="methods">
                      {Object.entries(methods).map(([key, name], i) => {
                        const Icon = [Banknote, QrCode, CreditCard, Wallet][i];
                        return (
                          <label key={key}>
                            <input
                              type="radio"
                              name="method"
                              required
                              checked={method === key}
                              onChange={() => setMethod(key)}
                            />
                            <Icon />
                            {name}
                          </label>
                        );
                      })}
                    </div>
                  </fieldset>
                  {pending && <p>Há itens com preparo pendente.</p>}
                  {pending && manager && (
                    <>
                      <label className="check">
                        <input
                          type="checkbox"
                          checked={override}
                          onChange={(e) => setOverride(e.target.checked)}
                        />
                        Fechar com preparo pendente
                      </label>
                      {override && (
                        <label>
                          Motivo da exceção
                          <input
                            required
                            pattern=".*\S.*"
                            maxLength={250}
                            value={reason}
                            onChange={(e) => setReason(e.target.value)}
                          />
                        </label>
                      )}
                    </>
                  )}
                  <button className="primary" disabled={pending && (!manager || !override)}>
                    Receber pagamento
                  </button>
                </form>
              )}
            </fieldset>
          )}
        </div>
      )}
      {!checkout && open && <Cart showMenu={menu} {...{ storage, version, epoch, act, disabled, changed }} />}
      {!checkout && !open && <SavedDraft storage={storage} changed={changed} />}
    </>
  );
}

function SavedDraft({ storage, changed }: { storage: string; changed: (ok: boolean) => void }) {
  const draft = restore<{ lines: Line[] }>(storage);
  return draft ? (
    <div>
      <p>Rascunho não enviado · {draft.lines.map((l) => l.name).join(", ")}</p>
      <button onClick={() => changed(save(storage))}>Descartar rascunho</button>
    </div>
  ) : null;
}
