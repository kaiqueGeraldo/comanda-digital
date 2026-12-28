import type { NextConfig } from "next";

// O repositório mantém suas instruções na raiz.
const config: NextConfig = {
  agentRules: false,
  experimental: { agentUpgrade: false },
};

export default config;
