// @vitest-environment jsdom
import { render, screen, fireEvent, cleanup, waitFor, act } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { it, expect, vi, afterEach } from "vitest";
import { Logout, SessionForm } from "../src/components";

afterEach(() => { cleanup(); vi.unstubAllGlobals(); });

it("impede envio duplicado e associa o erro ao campo", async () => {
  const pending = Promise.withResolvers<Response>();
  const send = vi.fn(() => pending.promise);
  vi.stubGlobal("fetch", send);
  render(<SessionForm change />);
  const submit = screen.getByText("Salvar nova senha") as HTMLButtonElement;
  expect(submit.form?.method).toBe("post");
  fireEvent.click(submit);
  fireEvent.submit(submit.form!);
  expect(submit.disabled).toBe(true);
  expect(send).toHaveBeenCalledTimes(1);
  pending.resolve(Response.json({ code:"VALIDATION_ERROR", message:"Confira", fields:{ newPassword:"Senha curta" } }, {status:400}));
  expect((await screen.findByRole("alert")).textContent).toBe("Confira");
  expect(screen.getByLabelText("Nova senha").getAttribute("aria-describedby")).toBe(screen.getByText("Senha curta").id);
});

it("alterna visibilidade pelo teclado", async () => {
  const user = userEvent.setup();
  render(<SessionForm />);
  await user.tab();
  expect(document.activeElement).toBe(screen.getByLabelText("E-mail"));
  await user.tab();
  await user.tab();
  await user.keyboard("{Enter}");
  expect(screen.getByLabelText("Senha").getAttribute("type")).toBe("text");
  expect(document.activeElement).toBe(screen.getByRole("button",{name:"Ocultar senha"}));
  await user.keyboard("{Enter}");
  expect(screen.getByLabelText("Senha").getAttribute("type")).toBe("password");
});

it("foca o primeiro campo inválido na ordem da tela", async () => {
  vi.stubGlobal("fetch", vi.fn().mockResolvedValue(Response.json({
    code: "VALIDATION_ERROR", message: "Confira", fields: { password: "Informe a senha", email: "Informe o e-mail" },
  }, { status: 400 })));
  render(<SessionForm />);
  fireEvent.click(screen.getByRole("button", { name: "Entrar" }));
  await screen.findByRole("alert");
  await waitFor(() => expect(document.activeElement).toBe(screen.getByLabelText("E-mail")));
});

it("bloqueia duas confirmações de saída e libera nova tentativa após falha", async () => {
  const pending = Promise.withResolvers<Response>();
  const send = vi.fn(() => pending.promise);
  vi.stubGlobal("fetch", send);
  const { container } = render(<Logout />);
  // O jsdom não implementa showModal. O Playwright cobre o diálogo nativo.
  const dialog = container.querySelector("dialog")!;
  dialog.showModal = () => { dialog.open = true; };
  fireEvent.click(screen.getByText("Sair"));
  expect(screen.getByRole("dialog", { name: "Sair de todos os dispositivos?" })).toBe(dialog);
  const confirm = screen.getByRole("button", { name: "Confirmar saída" });
  act(() => { confirm.click(); confirm.click(); });
  expect(send).toHaveBeenCalledTimes(1);
  expect(confirm.getAttribute("aria-busy")).toBe("true");
  expect(confirm.textContent).toBe("Aguarde…");
  pending.reject(new Error("offline"));
  await screen.findByRole("alert");
  expect(confirm.getAttribute("aria-busy")).toBe("false");
  expect(confirm.hasAttribute("disabled")).toBe(false);
});
