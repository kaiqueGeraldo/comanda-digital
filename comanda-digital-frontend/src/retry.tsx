"use client";

export function Retry() {
  return <>
    <p role="alert">Serviço indisponível. Não foi possível carregar os dados.</p>
    <button onClick={() => location.reload()}>Tentar novamente</button>
  </>;
}
